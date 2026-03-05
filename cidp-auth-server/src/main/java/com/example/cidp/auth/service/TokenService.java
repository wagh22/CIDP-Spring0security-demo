package com.example.cidp.auth.service;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class TokenService {

    private final KeyService keyService;

    public TokenService(KeyService keyService) {
        this.keyService = keyService;
    }

    public String generateToken(String clientId) {
        try {
            JWSSigner signer = new RSASSASigner(keyService.getPrivateKey());

            JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                    .subject(clientId)
                    .issuer("http://localhost:9000")
                    .issueTime(new Date())
                    .expirationTime(new Date(new Date().getTime() + 3600 * 1000))
                    .claim("client_id", clientId)
                    .build();

            SignedJWT signedJWT = new SignedJWT(
                    new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(keyService.getRsaKey().getKeyID()).build(),
                    claimsSet);

            signedJWT.sign(signer);

            return signedJWT.serialize();
        } catch (Exception e) {
            throw new RuntimeException("Error generating token", e);
        }
    }
}
