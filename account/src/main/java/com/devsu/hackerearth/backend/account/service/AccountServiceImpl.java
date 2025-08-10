package com.devsu.hackerearth.backend.account.service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsu.hackerearth.backend.account.mapper.AccountMapper;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;
import com.devsu.hackerearth.backend.account.model.dto.PartialAccountDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;
import com.devsu.hackerearth.backend.account.exception.AccountNotFoundException;
import com.devsu.hackerearth.backend.account.exception.ClientNotFoundException;
import com.devsu.hackerearth.backend.account.exception.DatabaseException;
import com.devsu.hackerearth.backend.account.exception.DuplicateAccountException;
import com.devsu.hackerearth.backend.account.exception.ServiceException;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final ClientVerificationService clientVerificationService;

    public AccountServiceImpl(AccountRepository accountRepository,
            ClientVerificationService clientVerificationService) {
        this.accountRepository = accountRepository;
        this.clientVerificationService = clientVerificationService;
    }

    @Transactional(readOnly = true)
    @Override
    public List<AccountDto> getAll() {
        // Get all accounts
        try {
            List<Account> accounts = accountRepository.findAll();
            return AccountMapper.toDtoList(accounts);
        } catch (Exception e) {
            log.error("Error al obtener todas las cuentas: {}", e.getMessage());
            throw new ServiceException("Error al recuperar cuentas");
        }
    }

    @Transactional(readOnly = true)
    @Override
    public AccountDto getById(Long id) {
        // Get accounts by id
        try {
            Account account = accountRepository.findById(id)
                    .orElseThrow(() -> new AccountNotFoundException("Cuenta no encontrada con ID: " + id));

            return AccountMapper.toDto(account);
        } catch (AccountNotFoundException e) {
            log.warn("Cuenta no encontrada: {}", id);
            throw e;
        } catch (Exception e) {
            log.error("Error al obtener cuenta: {}", e.getMessage());
            throw new ServiceException("Error al recuperar cuenta");
        }
    }

    @Transactional
    @Override
    public AccountDto create(AccountDto accountDto) {
        try {
            CompletableFuture<Boolean> clientExistsFuture = clientVerificationService
                    .clientExistsAsync(accountDto.getClientId());

            Boolean clientExists = clientExistsFuture.join();

            if (!clientExists) {
                throw new ClientNotFoundException("Cliente no encontrado con ID: " + accountDto.getClientId());
            }

            if (accountRepository.existsByNumber(accountDto.getNumber())) {
                throw new DuplicateAccountException("Número de cuenta ya existe: " + accountDto.getNumber());
            }

            Account account = AccountMapper.toEntity(accountDto);
            account.setId(null);

            Account savedAccount = accountRepository.save(account);
            log.info("Cuenta creada exitosamente: {}", savedAccount.getId());

            return AccountMapper.toDto(savedAccount);
        } catch (ClientNotFoundException | DuplicateAccountException e) {
            log.warn("Validación fallida: {}", e.getMessage());
            throw e;
        } catch (DataAccessException e) {
            log.error("Error de base de datos al crear cuenta: {}", e.getMessage());
            throw new DatabaseException("Error al acceder a la base de datos");
        } catch (Exception e) {
            log.error("Error inesperado al crear cuenta: {}", e.getMessage());
            throw new ServiceException("Error interno del servidor");
        }
    }

    @Transactional
    @Override
    public AccountDto update(AccountDto accountDto) {
        // Update account
        try {
            Account existingAccount = accountRepository.findById(accountDto.getId())
                    .orElseThrow(
                            () -> new AccountNotFoundException("Cuenta no encontrada con ID: " + accountDto.getId()));

            if (accountDto.getType() != null) {
                existingAccount.setType(accountDto.getType());
            }
            if (accountDto.getClientId() != null) {
                existingAccount.setClientId(accountDto.getClientId());
            }
            if (accountDto.getNumber() != null) {
                existingAccount.setNumber(accountDto.getNumber());
            }
            if (accountDto.getInitialAmount() >= 0) {
                existingAccount.setInitialAmount(accountDto.getInitialAmount());
            }
            existingAccount.setActive(accountDto.isActive());

            Account updateAccount = accountRepository.save(existingAccount);
            log.info("Cuenta actualizada: {}", accountDto.getId());

            return AccountMapper.toDto(updateAccount);
        } catch (AccountNotFoundException e) {
            log.warn("Intento de actualizar cuenta no existente: {}", accountDto.getId());
            throw e;
        } catch (Exception e) {
            log.error("Error al actualizar la cuenta: {}", e.getMessage());
            throw new ServiceException("Error al actualizar la cuenta");
        }
    }

    @Override
    public AccountDto partialUpdate(Long id, PartialAccountDto partialAccountDto) {
        // Partial update account
        try {
            log.info("partialUpdate: {}", id);
            Account existingAccount = accountRepository.findById(id)
                    .orElseThrow(() -> new AccountNotFoundException("Cuenta no encontrada con ID: " + id));

            existingAccount.setActive(partialAccountDto.isActive());

            Account updateAccount = accountRepository.save(existingAccount);
            log.info("Cuenta parcialmente actualizada: {}", id);

            return AccountMapper.toDto(updateAccount);
        } catch (AccountNotFoundException e) {
            log.warn("Intento de actualizar parcialmente la cuenta no existente: {}", id);
            throw e;
        } catch (Exception e) {
            log.error("Error al actualizar parcialmente la cuenta: {}", e.getMessage());
            throw new ServiceException("Error al actualizar parcialmente la cuenta");
        }
    }

    @Override
    public void deleteById(Long id) {
        // Delete account
        try {
            if (!accountRepository.existsById(id)) {
                throw new AccountNotFoundException("Cuenta no encontrada con ID: " + id);
            }

            accountRepository.deleteById(id);
            log.info("Cuenta eliminada: {}", id);
        } catch (AccountNotFoundException e) {
            log.warn("Intento de eliminar una cuenta que no existente: {}", id);
            throw e;
        } catch (Exception e) {
            log.error("Error al eliminar la cuenta: {}", e.getMessage());
            throw new ServiceException("Error al eliminar la cuenta");
        }
    }

}
