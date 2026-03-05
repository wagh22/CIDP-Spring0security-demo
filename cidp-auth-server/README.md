# CIDP Auth Server

The **CIDP Auth Server** acts as a simplified OAuth2 Client Registration and Token issuing service.

## Responsibilities

1.  **Client Registration:** Allows clients to register and receive a `clientId` and `clientSecret`.
2.  **Token Issuance:** Authenticates clients and issues signed JWT tokens.
3.  **Public Key Exposure:** Exposes JWKS (JSON Web Key Set) for resource servers to validate tokens.

## Running Independently

From the root directory:
```bash
mvn spring-boot:run -pl cidp-auth-server
```

Or from within this directory:
```bash
mvn spring-boot:run
```

The server will start on **port 9000**.

## Key Endpoints

- **POST `/clients/register`**: Register a client.
  - Body: `{"clientName": "my-app"}`
- **POST `/oauth/token`**: Obtain a JWT.
  - Params: `client_id`, `client_secret`
- **GET `/oauth/public-key`**: Get the public key (JWKS).

## Persistence

Uses an in-memory **H2 database**.
- Console: `http://localhost:9000/h2-console`
- JDBC URL: `jdbc:h2:mem:cidpdb`
- Username: `sa`
- Password: (empty)
