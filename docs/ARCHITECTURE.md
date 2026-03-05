# CIDP Demo System: Architecture & Implementation Guide

This document provides a deep dive into the architecture, flow, and implementation of the Client Identity Provider (CIDP) and Resource Server system.

---

## 1. High-Level Architecture

The system follows a decoupled architecture where the Identity Provider (CIDP) and the Resource Server communicate via standard protocols (OAuth2/JWT).

### Component Diagram

```mermaid
graph TD
    subgraph "CIDP Auth Server (Port 9000)"
        A[Client Controller] --> B[Client Repository]
        C[Auth Controller] --> B
        C --> D[Token Service]
        C --> E[Key Service]
        D --> E
        B --> DB[(H2 Database)]
    end

    subgraph "Resource Server (Port 8080)"
        F[Security Config] --> G[JWT Decoder]
        H[Secure Data Controller]
    end

    ClientApp((Client App / Curl)) --> A
    ClientApp --> C
    ClientApp --> H
    F -- "Fetch JWKS" --> C
```

---

## 2. Sequence Diagram: End-to-End Flow

This diagram illustrates how a client registers, obtains a token, and accesses a protected resource.

```mermaid
sequenceDiagram
    autonumber
    participant Client
    participant CIDP as CIDP Auth Server (9000)
    participant RS as Resource Server (8080)

    Note over Client, CIDP: Step 1: Registration
    Client->>CIDP: POST /clients/register { "clientName": "demo-app" }
    CIDP->>CIDP: Generate clientId & clientSecret
    CIDP->>CIDP: Save to H2 Database
    CIDP-->>Client: 201 Created { clientId, clientSecret }

    Note over Client, CIDP: Step 2: Authentication
    Client->>CIDP: POST /oauth/token?client_id=...&client_secret=...
    CIDP->>CIDP: Validate credentials against DB
    CIDP->>CIDP: Generate JWT (Signed with RSA Private Key)
    CIDP-->>Client: 200 OK { access_token }

    Note over Client, RS: Step 3: Resource Access
    Client->>RS: GET /api/secure-data (Header: Bearer <token>)
    RS->>RS: Check if Public Key is cached
    alt Key not cached or rotated
        RS->>CIDP: GET /oauth/public-key
        CIDP-->>RS: Return JWKS (RSA Public Key)
    end
    RS->>RS: Verify JWT Signature & Expiration
    RS-->>Client: 200 OK { "message": "Access granted", "client": "..." }
```

---

## 3. Code Explanation

### Module 1: `cidp-auth-server`

#### A. Key Management (`KeyService.java`)
- **Responsibility:** Generates a 2048-bit RSA key pair on startup using `@PostConstruct`.
- **Private Key:** Used by `TokenService` to sign outgoing JWTs.
- **Public Key:** Exposed as a JSON Web Key (JWK) via `/oauth/public-key`.

#### B. Token Generation (`TokenService.java`)
- **Library:** Uses `nimbus-jose-jwt`.
- **Process:** 
    1. Creates a `JWTClaimsSet` containing `iss` (issuer), `sub` (subject), `iat` (issued at), and `exp` (expiry).
    2. Signs the claims using the RSA Private Key and the **RS256** algorithm.
    3. Returns a serialized String (Header.Payload.Signature).

#### C. Controllers
- **`ClientController`**: Uses `UUID` to generate random credentials and stores them in H2.
- **`AuthController`**: Handles the `/oauth/token` exchange. It performs a basic check: `if (storedSecret.equals(providedSecret))`.

---

### Module 2: `resource-server`

#### A. Security Configuration (`SecurityConfig.java`)
- **Responsibility:** Configures Spring Security as an OIDC Resource Server.
- **`jwk-set-uri`**: This is the "magic" property. It tells Spring Security where to find the public key. When a request arrives, Spring:
    1. Extracts the "kid" (Key ID) from the JWT header.
    2. Downloads the JWK set from the CIDP.
    3. Matches the "kid" and uses the corresponding public key to verify the signature.

#### B. Controller (`SecureDataController.java`)
- **`@AuthenticationPrincipal Jwt jwt`**: Inject the validated JWT directly into the controller method.
- Accesses `jwt.getSubject()` to identify which client is calling.

---

## 4. Security Highlights

1.  **RS256 Algorithm:** We use asymmetric signing. Only the CIDP can *create* tokens, but anyone can *verify* them using the public key.
2.  **JWKS Endpoint:** Instead of sharing public keys manually, the Resource Server fetches them dynamically. This supports horizontal scaling and key rotation.
3.  **Ephemeral H2:** For this demo, data is stored in memory. In a production system, you would use a persistent DB (PostgreSQL, MySQL) and secure the `clientSecret` using a hashing algorithm like BCrypt.
