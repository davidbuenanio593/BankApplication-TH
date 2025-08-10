package com.devsu.hackerearth.backend.account.repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.devsu.hackerearth.backend.account.model.dto.BankStatementDto;
import com.devsu.hackerearth.backend.account.model.Transaction;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findTopByAccountIdOrderByIdDesc(Long accountId);

    @Query("SELECT NEW com.devsu.hackerearth.backend.account.model.dto.BankStatementDto( " +
            "t.date, '', a.number, a.type, a.initialAmount, a.isActive, t.type, t.amount, t.balance) " +
            "FROM Transaction t JOIN Account a ON t.accountId = a.id " +
            "WHERE a.clientId = :clientId AND t.date BETWEEN :startDate AND :endDate ORDER BY t.date ASC")
    List<BankStatementDto> getBankStatement(@Param("clientId") Long clientId,
            @Param("startDate") Date startDate, @Param("endDate") Date endDate);
}
