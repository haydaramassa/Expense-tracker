package com.example.expense_tracker.repository;

import com.example.expense_tracker.model.Transaction;
import com.example.expense_tracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Integer> {

    List<Transaction> findByUserOrderByTransactionDateDesc(User user);

    void deleteById(Integer transactionId);

    List<Transaction> findByUserAndTransactionTypeIgnoreCase(User user, String transactionType);

    List<Transaction> findByUser(User user);

    List<Transaction> findByUserAndTransactionDateBetweenOrderByTransactionDateAsc(
            User user,
            LocalDate startDate,
            LocalDate endDate
    );

    List<Transaction> findByUserAndTransactionDateBetweenOrderByTransactionDateDesc(
            User user,
            LocalDate startDate,
            LocalDate endDate
    );

    boolean existsByCategory_CategoryId(Integer categoryId);
}