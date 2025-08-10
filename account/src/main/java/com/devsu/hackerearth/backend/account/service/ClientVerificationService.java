package com.devsu.hackerearth.backend.account.service;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.devsu.hackerearth.backend.account.model.dto.ClientDto;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ClientVerificationService {
    
    @Value("${client.service.url}")
    private String clienteServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    @Async("asyncExecutor")
    public CompletableFuture<Boolean> clientExistsAsync(Long clientId) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String url = clienteServiceUrl + "/api/clients/" + clientId;
                ResponseEntity<ClientDto> response = restTemplate.getForEntity(url, ClientDto.class);

                boolean isActive = Optional.ofNullable(response.getBody())
                .map(ClientDto::isActive)
                .orElse(false);

                return response.getStatusCode().is2xxSuccessful() 
                && Boolean.TRUE.equals(isActive);
            } catch (Exception e) {
                log.error("Error verificando cliente: " + e.getMessage());
                return false;
            }
        });
    }

    @Async("asyncExecutor")
    public CompletableFuture<ClientDto> clientAsync(Long clientId) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String url = clienteServiceUrl + "/api/clients/" + clientId;
                ResponseEntity<ClientDto> response = restTemplate.getForEntity(url, ClientDto.class);

                return response.getBody();
            } catch (Exception e) {
                log.error("Error buscando el cliente: " + e.getMessage());
                return null;
            }
        });
    }
}
