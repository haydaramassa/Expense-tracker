package com.example.expense_tracker.repository;

import com.example.expense_tracker.model.TransactionCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionCategoryRepository extends JpaRepository<TransactionCategory, Integer> {
    List<TransactionCategory> findByUser_Email(String email);
    boolean existsByUser_EmailAndCategoryNameIgnoreCase(String email, String categoryName);
    boolean existsByUser_EmailAndCategoryNameIgnoreCaseAndCategoryIdNot(String email, String categoryName, Integer categoryId);
}