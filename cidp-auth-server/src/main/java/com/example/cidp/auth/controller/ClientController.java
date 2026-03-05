package com.example.cidp.auth.controller;

import com.example.cidp.auth.entity.Client;
import com.example.cidp.auth.repository.ClientRepository;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/clients")
public class ClientController {

    private final ClientRepository clientRepository;

    public ClientController(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, String> request) {
        String clientName = request.get("clientName");
        String clientId = UUID.randomUUID().toString();
        String clientSecret = UUID.randomUUID().toString();

        Client client = new Client(clientId, clientSecret, clientName);
        clientRepository.save(client);

        return Map.of(
                "clientId", clientId,
                "clientSecret", clientSecret,
                "createdAt", client.getCreatedAt().toString());
    }
}
