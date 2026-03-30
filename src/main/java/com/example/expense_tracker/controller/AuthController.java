package com.example.expense_tracker.controller;

import com.example.expense_tracker.dto.*;
import com.example.expense_tracker.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.expense_tracker.dto.MonthlySummaryResponse;
import java.util.List;


@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public String register(@RequestBody RegisterRequest request) {
        return authService.register(
                request.getFullName(),
                request.getEmail(),
                request.getPassword(),
                request.getConfirmPassword()
        );
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginRequest request) {
        return authService.login(
                request.getEmail(),
                request.getPassword()
        );
    }


    @PostMapping("/reset-password")
    public String resetPassword(@RequestBody ResetPasswordRequest request) {
        return authService.resetPassword(
                request.getEmail(),
                request.getNewPassword(),
                request.getConfirmPassword()
        );
    }

    @DeleteMapping("/delete-user")
    public String deleteUser(@RequestBody DeleteUserRequest request) {
        return authService.deleteUser(request.getEmail());
    }

    @PostMapping("/create-category")
    public String createCategory(@RequestBody CreateCategoryRequest request) {
        return authService.createCategory(
                request.getEmail(),
                request.getCategoryName(),
                request.getColor()
        );
    }
    @GetMapping("/categories")
    public java.util.List<com.example.expense_tracker.dto.CategoryResponse> getCategories(@RequestParam String email) {
        return authService.getCategoriesByUserEmail(email);
    }

    @DeleteMapping("/delete-category")
    public String deleteCategory(@RequestParam Integer categoryId) {
        return authService.deleteCategory(categoryId);
    }

    @PostMapping("/create-transaction")
    public String createTransaction(@RequestBody CreateTransactionRequest request) {
        return authService.createTransaction(
                request.getEmail(),
                request.getCategoryId(),
                request.getTransactionName(),
                request.getTransactionAmount(),
                request.getTransactionDate(),
                request.getTransactionType()
        );
    }

    @GetMapping("/transactions")
    public List<TransactionResponse> getTransactionsByUserEmail(@RequestParam String email) {
        return authService.getTransactionsByUserEmail(email);
    }

    @GetMapping("/transaction")
    public TransactionResponse getTransactionById(@RequestParam Integer transactionId) {
        return authService.getTransactionById(transactionId);
    }

    @DeleteMapping("/delete-transaction")
    public String deleteTransaction(@RequestParam Integer transactionId) {
        return authService.deleteTransaction(transactionId);
    }

    @GetMapping("/dashboard-summary")
    public DashboardSummaryResponse getDashboardSummary(@RequestParam String email) {
        return authService.getDashboardSummary(email);
    }

    @GetMapping("/monthly-summary")
    public List<MonthlySummaryResponse> getMonthlySummary(@RequestParam String email,
                                                          @RequestParam int year) {
        return authService.getMonthlySummary(email, year);
    }

    @GetMapping("/transactions-by-month")
    public List<MonthlyTransactionResponse> getTransactionsByMonth(@RequestParam String email,
                                                                   @RequestParam int year,
                                                                   @RequestParam int month) {
        return authService.getTransactionsByMonth(email, year, month);
    }

    @PutMapping("/update-transaction")
    public String updateTransaction(@RequestBody UpdateTransactionRequest request) {
        return authService.updateTransaction(
                request.getTransactionId(),
                request.getEmail(),
                request.getCategoryId(),
                request.getTransactionName(),
                request.getTransactionAmount(),
                request.getTransactionDate(),
                request.getTransactionType()
        );
    }

    @PutMapping("/update-category")
    public String updateCategory(@RequestBody UpdateCategoryRequest request) {
        return authService.updateCategory(
                request.getCategoryId(),
                request.getEmail(),
                request.getCategoryName(),
                request.getCategoryColor()
        );
    }
}