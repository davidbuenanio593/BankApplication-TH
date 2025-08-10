package com.devsu.hackerearth.backend.client.mapper;

import java.util.List;
import java.util.stream.Collectors;

import com.devsu.hackerearth.backend.client.model.Client;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;

public class ClientMapper {
    public static Client toEntity(ClientDto dto) {
        Client client = new Client();

        client.setId(dto.getId());
        client.setName(dto.getName());
        client.setDni(dto.getDni());
        client.setGender(dto.getGender());
        client.setAge(dto.getAge());
        client.setAddress(dto.getAddress());
        client.setPhone(dto.getPhone());
        client.setPassword(dto.getPassword());
        client.setActive(dto.isActive());

        return client;
    }

    public static ClientDto toDto(Client client) {
        ClientDto dto = new ClientDto();

        dto.setId(client.getId());
        dto.setName(client.getName());
        dto.setDni(client.getDni());
        dto.setGender(client.getGender());
        dto.setAge(client.getAge());
        dto.setAddress(client.getAddress());
        dto.setPhone(client.getPhone());
        dto.setPassword(client.getPassword());
        dto.setActive(client.isActive());

        return dto;
    }

    public static List<ClientDto> toDtoList(List<Client> clients) {
        return clients.stream()
        .map(ClientMapper::toDto)
        .collect(Collectors.toList());
    }
}
