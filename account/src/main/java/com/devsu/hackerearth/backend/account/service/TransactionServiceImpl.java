package com.devsu.hackerearth.backend.account.service;

import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsu.hackerearth.backend.account.exception.AccountNotFoundException;
import com.devsu.hackerearth.backend.account.exception.ClientNotFoundException;
import com.devsu.hackerearth.backend.account.exception.DatabaseException;
import com.devsu.hackerearth.backend.account.exception.InsufficientFundsException;
import com.devsu.hackerearth.backend.account.exception.ServiceException;
import com.devsu.hackerearth.backend.account.exception.TransactionNotFoundException;
import com.devsu.hackerearth.backend.account.exception.ValidationException;
import com.devsu.hackerearth.backend.account.mapper.TransactionMapper;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.Transaction;
import com.devsu.hackerearth.backend.account.model.dto.BankStatementDto;
import com.devsu.hackerearth.backend.account.model.dto.ClientDto;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;
import com.devsu.hackerearth.backend.account.repository.TransactionRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final ClientVerificationService clientVerificationService;

    public TransactionServiceImpl(TransactionRepository transactionRepository,
            AccountRepository accountRepository,
            ClientVerificationService clientVerificationService) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.clientVerificationService = clientVerificationService;
    }

    @Transactional(readOnly = true)
    @Override
    public List<TransactionDto> getAll() {
        // Get all transactions
        try {
            List<Transaction> transactions = transactionRepository.findAll();
            return TransactionMapper.toDtoList(transactions);
        } catch (Exception e) {
            log.error("Error al traer todas las cuentas: {}", e.getMessage());
            throw new ServiceException("Error al recuperar todas las transacciones");
        }
    }

    @Transactional(readOnly = true)
    @Override
    public TransactionDto getById(Long id) {
        // Get transactions by id
        try {
            Transaction transaction = transactionRepository.findById(id)
                    .orElseThrow(() -> new TransactionNotFoundException("Transacción no encontrada con ID: " + id));

            return TransactionMapper.toDto(transaction);
        } catch (TransactionNotFoundException e) {
            log.warn("Transacción no encontrada: {}", id);
            throw e;
        } catch (Exception e) {
            log.error("Error al obtener la transacción: {}", e.getMessage());
            throw new ServiceException("Error al recuperar la transacción");
        }
    }

    @Override
    public TransactionDto create(TransactionDto transactionDto) {
        // Create transaction
        try {
            Account existingAccount = accountRepository.findById(transactionDto.getAccountId())
                    .orElseThrow(
                            () -> new AccountNotFoundException(
                                    "Cuenta no encontrada con ID: " + transactionDto.getAccountId()));

            if (!existingAccount.isActive()) {
                throw new AccountNotFoundException(
                        "Cuenta no está activa con ID: " + transactionDto.getAccountId());
            }

            TransactionDto lastTransaction = getLastByAccountId(transactionDto.getAccountId());

            double currentBalance = lastTransaction == null ? existingAccount.getInitialAmount()
                    : lastTransaction.getBalance();

            double balance = currentBalance + transactionDto.getAmount();

            if (balance < 0) {
                throw new InsufficientFundsException("Saldo no disponible");
            }

            Transaction transaction = TransactionMapper.toEntity(transactionDto);
            transaction.setId(null);
            transaction.setBalance(balance);
            transaction.setDate(new Date());

            Transaction savedTransaction = transactionRepository.save(transaction);
            log.info("Transacción creada exitosamente: {}", savedTransaction.getId());

            return TransactionMapper.toDto(savedTransaction);
        } catch (InsufficientFundsException | AccountNotFoundException e) {
            log.warn("Validación fallida: {}", transactionDto.getAccountId());
            throw e;
        } catch (DataAccessException e) {
            log.error("Error de base de datos al crear cuenta: {}", e.getMessage());
            throw new DatabaseException("Error al acceder a la base de datos");
        } catch (Exception e) {
            log.error("Error inesperado al crear transacción: {}", e.getMessage());
            throw new ServiceException("Error interno del servidor");
        }
    }

    @Override
    public List<BankStatementDto> getAllByAccountClientIdAndDateBetween(Long clientId, Date dateTransactionStart,
            Date dateTransactionEnd) {
        // Report
        try {
            if (dateTransactionStart == null || dateTransactionEnd == null) {
                throw new ValidationException("No se ha proporcionado rango de fechas");
            }

            CompletableFuture<ClientDto> clientFuture = clientVerificationService.clientAsync(clientId);

            ClientDto client = clientFuture.join();

            if (client == null) {
                throw new ClientNotFoundException("Cliente no encontrado con ID: " + clientId);
            }

            List<BankStatementDto> bankStatements = transactionRepository.getBankStatement(clientId,
                    dateTransactionStart, dateTransactionEnd);

            bankStatements.forEach(dto -> dto.setClient(client.getName()));

            return bankStatements;
        } catch (ClientNotFoundException | ValidationException e) {
            log.warn("Validación fallida para reporte de cliente: {}", clientId);
            throw e;
        } catch (DataAccessException e) {
            log.error("Error de base de datos al crear cuenta: {}", e.getMessage());
            throw new DatabaseException("Error al acceder a la base de datos");
        } catch (Exception e) {
            log.error("Error inesperado al crear transacción: {}", e.getMessage());
            throw new ServiceException("Error interno del servidor");
        }
    }

    @Override
    public TransactionDto getLastByAccountId(Long accountId) {
        try {
            return transactionRepository.findTopByAccountIdOrderByIdDesc(accountId)
                    .map(TransactionMapper::toDto)
                    .orElse(null);
        } catch (DataAccessException e) {
            log.error("Error de base de datos al crear cuenta: {}", e.getMessage());
            throw new DatabaseException("Error al acceder a la base de datos");
        } catch (Exception e) {
            log.error("Error inesperado al crear transacción: {}", e.getMessage());
            throw new ServiceException("Error interno del servidor");
        }
    }

}
