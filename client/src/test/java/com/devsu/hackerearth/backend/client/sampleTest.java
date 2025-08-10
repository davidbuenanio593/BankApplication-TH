package com.devsu.hackerearth.backend.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;

import com.devsu.hackerearth.backend.client.controller.ClientController;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.service.ClientService;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
public class sampleTest {

    private ClientService clientService = mock(ClientService.class);
    private ClientController clientController = new ClientController(clientService);

    @Test
    @DisplayName("Prueba Unitaria: Crear cliente / Retorna: 201 CREATED")
    void createClientTest() {
        // Arrange
        ClientDto newClient = new ClientDto(1L, "Dni", "Name", "Password", "Gender", 1, "Address", "9999999999", true);
        ClientDto createdClient = new ClientDto(1L, "Dni", "Name", "Password", "Gender", 1, "Address", "9999999999",
                true);
        when(clientService.create(newClient)).thenReturn(createdClient);

        // Act
        ResponseEntity<ClientDto> response = clientController.create(newClient);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(createdClient, response.getBody());
    }

    @Test
    @DisplayName("Prueba Unitaria: Obtener cliente por id / Retorna: 200 OK")
    void getClientByIdTest() {
        Long clientId = 1L;
        ClientDto clientDto = new ClientDto(1L, "Dni", "Name", "Password", "Gender", 1, "Address", "9999999999", true);

        when(clientService.getById(clientId)).thenReturn(clientDto);

        ResponseEntity<ClientDto> response = clientController.get(clientId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(clientDto, response.getBody());
    }

    @Test
    @DisplayName("Prueba Unitaria: Actualizar cliente / Retorna: 200 OK")
    void updateClientTest() {
        Long clientId = 1L;
        ClientDto updateDto = new ClientDto();
        updateDto.setId(clientId);
        updateDto.setName("Jhon Doe");
        updateDto.setAddress("10 de Agosto Avenue");

        ClientDto updatedClient = new ClientDto(1L, "Dni", "Jhon Doe", "Password", "Gender", 1, "10 de Agosto Avenue",
                "9999999999", true);

        when(clientService.update(updateDto)).thenReturn(updatedClient);

        ResponseEntity<ClientDto> response = clientController.update(clientId, updateDto);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(updatedClient, response.getBody());
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Prueba de Integración: Flujo completo de cliente")
    void shouldPerformFullClientFlow() throws Exception {
        // Step 1: Create client
        ClientDto newClient = new ClientDto(null, "1720259876", "David Buenaño", "Test*12345", "M", 38,
                "Quito, Ecuador", "0962356677", true);
        String clientJson = objectMapper.writeValueAsString(newClient);

        String response = mockMvc
                .perform(post("/api/clients").contentType(MediaType.APPLICATION_JSON).content(clientJson))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.dni").value("1720259876")).andReturn().getRequest().getContentAsString();

        ClientDto createdClient = objectMapper.readValue(response, ClientDto.class);

        // Step 2. List all clients
        mockMvc.perform(get("/api/clients")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].dni").value("1720259876"));

        // Step 3: Get client by Id
        mockMvc.perform(get("/api/clients/{id}",
                createdClient.getId())).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("David Buenaño"));

    }
}
