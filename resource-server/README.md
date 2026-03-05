# Resource Server

The **Resource Server** is a Spring Security protected API that validates incoming JWT tokens.

## Features

1.  **JWT Validation:** Automatically fetches the public key from the CIDP server and validates the incoming Bearer token.
2.  **Protected Endpoint:** Exposes `/api/secure-data` which requires a valid token.

## Running Independently

**Note:** This server requires the CIDP Auth Server to be running on port 9000 to fetch the public key during the first request validation.

From the root directory:
```bash
mvn spring-boot:run -pl resource-server
```

Or from within this directory:
```bash
mvn spring-boot:run
```

The server will start on **port 8080**.

## Protected Endpoint

- **GET `/api/secure-data`**
  - **Header:** `Authorization: Bearer <access_token>`
  - **Success Response:** `{"message": "Access granted", "client": "<clientId>"}`
  - **Failure Response:** `401 Unauthorized`
