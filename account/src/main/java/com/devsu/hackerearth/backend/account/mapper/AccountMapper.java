package com.devsu.hackerearth.backend.account.mapper;

import java.util.List;
import java.util.stream.Collectors;

import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;

public class AccountMapper {
    public static Account toEntity(AccountDto dto) {
        Account account = new Account();

        account.setId(dto.getId());
        account.setNumber(dto.getNumber());
        account.setType(dto.getType());
        account.setInitialAmount(dto.getInitialAmount());
        account.setActive(dto.isActive());
        account.setClientId(dto.getClientId());

        return account;
    }

    public static AccountDto toDto(Account account) {
        AccountDto dto = new AccountDto();

        dto.setId(account.getId());
        dto.setNumber(account.getNumber());
        dto.setType(account.getType());
        dto.setInitialAmount(account.getInitialAmount());
        dto.setActive(account.isActive());
        dto.setClientId(account.getClientId());

        return dto;
    }

    public static List<AccountDto> toDtoList(List<Account> accounts) {
        return accounts.stream()
        .map(AccountMapper::toDto)
        .collect(Collectors.toList());
    }
}
