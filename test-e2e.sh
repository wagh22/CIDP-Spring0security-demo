#!/bin/bash

echo "Starting End-to-End Test..."

# 1. Register Client
echo "Step 1: Registering Client..."
REG_RESPONSE=$(curl -s -X POST http://localhost:9000/clients/register \
  -H "Content-Type: application/json" \
  -d '{"clientName": "test-client"}')

echo "Registration Response: $REG_RESPONSE"

CLIENT_ID=$(echo $REG_RESPONSE | grep -oE '"clientId":"[^"]+"' | cut -d'"' -f4)
CLIENT_SECRET=$(echo $REG_RESPONSE | grep -oE '"clientSecret":"[^"]+"' | cut -d'"' -f4)

if [ -z "$CLIENT_ID" ] || [ -z "$CLIENT_SECRET" ]; then
  echo "Failed to register client."
  exit 1
fi

echo "Client ID: $CLIENT_ID"
echo "Client Secret: $CLIENT_SECRET"

# 2. Get Token
echo "Step 2: Obtaining Token..."
TOKEN_RESPONSE=$(curl -s -X POST "http://localhost:9000/oauth/token?client_id=$CLIENT_ID&client_secret=$CLIENT_SECRET")

echo "Token Response: $TOKEN_RESPONSE"

ACCESS_TOKEN=$(echo $TOKEN_RESPONSE | grep -oE '"access_token":"[^"]+"' | cut -d'"' -f4)

if [ -z "$ACCESS_TOKEN" ]; then
  echo "Failed to obtain token."
  exit 1
fi

echo "Access Token: $ACCESS_TOKEN"

# 3. Access Protected API
echo "Step 3: Accessing Protected API..."
PROTECTED_RESPONSE=$(curl -s -H "Authorization: Bearer $ACCESS_TOKEN" http://localhost:8080/api/secure-data)

echo "Protected API Response: $PROTECTED_RESPONSE"

if [[ "$PROTECTED_RESPONSE" == *"Access granted"* ]]; then
  echo "SUCCESS: End-to-end flow verified!"
else
  echo "FAILURE: Could not access protected API."
  exit 1
fi

# 4. Test Invalid Token
echo "Step 4: Testing Invalid Token..."
INVALID_RESPONSE=$(curl -s -o /dev/null -w "%{http_code}" -H "Authorization: Bearer invalid-token" http://localhost:8080/api/secure-data)

if [ "$INVALID_RESPONSE" == "401" ]; then
  echo "SUCCESS: Invalid token rejected with 401."
else
  echo "FAILURE: Invalid token was not rejected correctly (Status: $INVALID_RESPONSE)."
  exit 1
fi
