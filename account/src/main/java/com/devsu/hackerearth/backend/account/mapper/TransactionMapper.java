package com.devsu.hackerearth.backend.account.mapper;

import java.util.List;
import java.util.stream.Collectors;

import com.devsu.hackerearth.backend.account.model.Transaction;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;

public class TransactionMapper {
    public static Transaction toEntity(TransactionDto dto) {
        Transaction transaction = new Transaction();

        transaction.setId(dto.getId());
        transaction.setDate(dto.getDate());
        transaction.setType(dto.getType());
        transaction.setAmount(dto.getAmount());
        transaction.setBalance(dto.getBalance());
        transaction.setAccountId(dto.getAccountId());

        return transaction;
    }

    public static TransactionDto toDto(Transaction transaction) {
        TransactionDto dto = new TransactionDto();

        dto.setId(transaction.getId());
        dto.setDate(transaction.getDate());
        dto.setType(transaction.getType());
        dto.setAmount(transaction.getAmount());
        dto.setBalance(transaction.getBalance());
        dto.setAccountId(transaction.getAccountId());

        return dto;
    }

    public static List<TransactionDto> toDtoList(List<Transaction> transactions) {
        return transactions.stream()
        .map(TransactionMapper::toDto)
        .collect(Collectors.toList());
    }
}
