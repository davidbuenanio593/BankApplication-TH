package com.devsu.hackerearth.backend.client.service;

import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsu.hackerearth.backend.client.exception.ClientNotFoundException;
import com.devsu.hackerearth.backend.client.exception.DatabaseException;
import com.devsu.hackerearth.backend.client.exception.DuplicateClientException;
import com.devsu.hackerearth.backend.client.exception.ServiceException;
import com.devsu.hackerearth.backend.client.mapper.ClientMapper;
import com.devsu.hackerearth.backend.client.model.Client;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.model.dto.PartialClientDto;
import com.devsu.hackerearth.backend.client.repository.ClientRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ClientServiceImpl implements ClientService {

	private final ClientRepository clientRepository;

	public ClientServiceImpl(ClientRepository clientRepository) {
		this.clientRepository = clientRepository;
	}

	@Transactional(readOnly = true)
	@Override
	public List<ClientDto> getAll() {
		// Get all clients
		try {
			List<Client> clients = clientRepository.findAll();
			return ClientMapper.toDtoList(clients);
		} catch (Exception e) {
            log.error("Error al traer todos los clientes: {}", e.getMessage());
            throw new ServiceException("Error al recuperar clientes");
        }
	}

	@Transactional(readOnly = true)
	@Override
	public ClientDto getById(Long id) {
		// Get clients by id
		try {
            Client client = clientRepository.findById(id)
            .orElseThrow(() -> new ClientNotFoundException("Cliente no encontrado con ID: " + id));

            return ClientMapper.toDto(client);
        } catch (ClientNotFoundException e) {
            log.warn("Cliente no encontrado: {}", id);
            throw e;
        } catch (Exception e) {
            log.error("Error al obtener cliente: {}", e.getMessage());
            throw new ServiceException("Error al recuperar cliente");
        }
	}

	@Transactional
	@Override
	public ClientDto create(ClientDto clientDto) {
		// Create client
		try {
            if (clientRepository.existsByDni(clientDto.getDni())) {
                throw new DuplicateClientException("Número de dni ya existe: " + clientDto.getDni());
            }

            Client client = ClientMapper.toEntity(clientDto);
            client.setId(null);

            Client savedClient = clientRepository.save(client);
            log.info("Cliente creado exitosamente: {}", savedClient.getId());

            return ClientMapper.toDto(savedClient);
        } catch (DuplicateClientException e) {
            log.warn("Validación fallida: {}", e.getMessage());
            throw e;
        } catch (DataAccessException e) {
            log.error("Error de base de datos al crear cliente: {}", e.getMessage());
            throw new DatabaseException("Error al acceder a la base de datos");
        } catch (Exception e) {
            log.error("Error inesperado al crear cliente: {}", e.getMessage());
            throw new ServiceException("Error interno del servidor");
        }
	}

	@Transactional
	@Override
	public ClientDto update(ClientDto clientDto) {
		// Update client
		try {
            Client existingClient = clientRepository.findById(clientDto.getId())
            .orElseThrow(() -> new ClientNotFoundException("Cliente no encontrado con ID: " + clientDto.getId()));
    
            if (clientDto.getDni() != null) {
                existingClient.setDni(clientDto.getDni());
            }
            if (clientDto.getName() != null) {
                existingClient.setName(clientDto.getName());
            }
            if (clientDto.getPassword() != null) {
                existingClient.setPassword(clientDto.getPassword());
            }
            if (clientDto.getGender() != null) {
                existingClient.setGender(clientDto.getGender());
            }
            if (clientDto.getAge() > 0) {
                existingClient.setAge(clientDto.getAge());
            }
            if (clientDto.getAddress() != null) {
                existingClient.setAddress(clientDto.getAddress());
            }
            if (clientDto.getPhone() != null) {
                existingClient.setPhone(clientDto.getPhone());
            }
            existingClient.setActive(clientDto.isActive());
            
    
            Client updateClient = clientRepository.save(existingClient);
            log.info("Cliente actualizado: {}", clientDto.getId());
    
            return ClientMapper.toDto(updateClient);   
        } catch (ClientNotFoundException e) {
            log.warn("Intento de actualizar cliente no existente: {}", clientDto.getId());
            throw e;
        } catch (Exception e) {
            log.error("Error al actualizar el cliente: {}", e.getMessage());
            throw new ServiceException("Error al actualizar el cliente");
        }
	}

	@Override
    public ClientDto partialUpdate(Long id, PartialClientDto partialClientDto) {
        // Partial update client
		try {
            Client existingClient = clientRepository.findById(id)
            .orElseThrow(() -> new ClientNotFoundException("Cliente no encontrado con ID: " + id));
    
            existingClient.setActive(partialClientDto.isActive());
            
            Client updateClient = clientRepository.save(existingClient);
            log.info("Cliente parcialmente actualizado: {}", id);
    
            return ClientMapper.toDto(updateClient);   
        } catch (ClientNotFoundException e) {
            log.warn("Intento de actualizar parcialmente un cliente que no existente: {}", id);
            throw e;
        } catch (Exception e) {
            log.error("Error al actualizar parcialmente el cliente: {}", e.getMessage());
            throw new ServiceException("Error al actualizar parcialmente el cliente");
        }
    }

	@Override
	public void deleteById(Long id) {
		// Delete client
		try {
            if (!clientRepository.existsById(id)) {
                throw new ClientNotFoundException("Cliente no encontrado con ID: " + id);
            }

            clientRepository.deleteById(id);
            log.info("Cliente eliminado: {}", id);
        } catch (ClientNotFoundException e) {
            log.warn("Intento de eliminar un cliente que no existente: {}", id);
            throw e;
        } catch (Exception e) {
            log.error("Error al eliminar el cliente: {}", e.getMessage());
            throw new ServiceException("Error al eliminar cliente");
        }
	}
}
