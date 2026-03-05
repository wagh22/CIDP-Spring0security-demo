package com.example.cidp.auth.controller;

import com.example.cidp.auth.entity.Client;
import com.example.cidp.auth.repository.ClientRepository;
import com.example.cidp.auth.service.KeyService;
import com.example.cidp.auth.service.TokenService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/oauth")
public class AuthController {

    private final ClientRepository clientRepository;
    private final TokenService tokenService;
    private final KeyService keyService;

    public AuthController(ClientRepository clientRepository, TokenService tokenService, KeyService keyService) {
        this.clientRepository = clientRepository;
        this.tokenService = tokenService;
        this.keyService = keyService;
    }

    @PostMapping("/token")
    public ResponseEntity<?> getToken(@RequestParam("client_id") String clientId,
            @RequestParam("client_secret") String clientSecret) {
        Optional<Client> clientOpt = clientRepository.findByClientId(clientId);

        if (clientOpt.isPresent() && clientOpt.get().getClientSecret().equals(clientSecret)) {
            String token = tokenService.generateToken(clientId);
            return ResponseEntity.ok(Map.of(
                    "access_token", token,
                    "token_type", "Bearer",
                    "expires_in", 3600));
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "invalid_client"));
    }

    @GetMapping("/public-key")
    public String getPublicKey() {
        return keyService.getPublicKeysJson();
    }
}
