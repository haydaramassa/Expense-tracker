package com.example.expense_tracker.service;

import com.example.expense_tracker.dto.CategoryResponse;
import com.example.expense_tracker.dto.DashboardSummaryResponse;
import com.example.expense_tracker.dto.MonthlySummaryResponse;
import com.example.expense_tracker.dto.MonthlyTransactionResponse;
import com.example.expense_tracker.dto.TransactionResponse;
import com.example.expense_tracker.model.Transaction;
import com.example.expense_tracker.model.TransactionCategory;
import com.example.expense_tracker.model.User;
import com.example.expense_tracker.repository.TransactionCategoryRepository;
import com.example.expense_tracker.repository.TransactionRepository;
import com.example.expense_tracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private TransactionCategoryRepository transactionCategoryRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    private static final String PASSWORD_REGEX =
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&+\\-_#/\\\\.,])[A-Za-z\\d@$!%*?&+\\-_#/\\\\.,]{8,}$";

    private static final String PASSWORD_RULES_MESSAGE =
            "Password must have 8+ characters, uppercase, lowercase, number, and special character";

    private static final String DELETED_CATEGORY_NAME = "Deleted Category";
    private static final double MAX_TRANSACTION_AMOUNT = 1_000_000.0;

    private boolean isValidPassword(String password) {
        return password != null && password.matches(PASSWORD_REGEX);
    }

    private String resolveCategoryName(Transaction transaction) {
        if (transaction.getCategory() != null) {
            return transaction.getCategory().getCategoryName();
        }
        return DELETED_CATEGORY_NAME;
    }

    public String register(String fullName, String email, String password, String confirmPassword) {
        if (fullName == null || fullName.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || password == null || password.trim().isEmpty()
                || confirmPassword == null || confirmPassword.trim().isEmpty()) {
            return "Please fill in all fields";
        }

        if (!password.equals(confirmPassword)) {
            return "Passwords do not match";
        }

        if (!isValidPassword(password)) {
            return PASSWORD_RULES_MESSAGE;
        }

        Optional<User> existingUser = userRepository.findByEmail(email);
        if (existingUser.isPresent()) {
            return "Email already exists";
        }

        User user = new User();
        user.setName(fullName);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setCreatedAt(LocalDateTime.now());

        userRepository.save(user);

        return "Account created successfully";
    }

    public String login(String email, String password) {
        if (email == null || email.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            return "Please fill in all fields";
        }

        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()) {
            return "User not found";
        }

        User user = optionalUser.get();

        if (!passwordEncoder.matches(password, user.getPassword())) {
            return "Incorrect password";
        }

        return "Login successful";
    }

    public String resetPassword(String email, String newPassword, String confirmPassword) {
        if (email == null || email.trim().isEmpty()
                || newPassword == null || newPassword.trim().isEmpty()
                || confirmPassword == null || confirmPassword.trim().isEmpty()) {
            return "Please fill in all fields";
        }

        if (!newPassword.equals(confirmPassword)) {
            return "Passwords do not match";
        }

        if (!isValidPassword(newPassword)) {
            return PASSWORD_RULES_MESSAGE;
        }

        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()) {
            return "User not found";
        }

        User user = optionalUser.get();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return "Password changed successfully";
    }

    public String deleteUser(String email) {
        if (email == null || email.trim().isEmpty()) {
            return "Email is required";
        }

        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()) {
            return "User not found";
        }

        userRepository.delete(optionalUser.get());

        return "User deleted successfully";
    }

    public String createCategory(String email, String categoryName, String color) {
        if (email == null || email.trim().isEmpty()
                || categoryName == null || categoryName.trim().isEmpty()
                || color == null || color.trim().isEmpty()) {
            return "Please fill in all fields";
        }

        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()) {
            return "User not found";
        }

        if (transactionCategoryRepository.existsByUser_EmailAndCategoryNameIgnoreCase(email, categoryName)) {
            return "Category name already exists";
        }

        TransactionCategory category = new TransactionCategory();
        category.setCategoryName(categoryName);
        category.setColor(color);
        category.setUser(optionalUser.get());

        transactionCategoryRepository.save(category);

        return "Category created successfully";
    }

    public List<CategoryResponse> getCategoriesByUserEmail(String email) {
        return transactionCategoryRepository.findByUser_Email(email)
                .stream()
                .map(category -> new CategoryResponse(
                        category.getCategoryId(),
                        category.getCategoryName(),
                        category.getColor()
                ))
                .toList();
    }

    public String updateCategory(Integer categoryId,
                                 String email,
                                 String categoryName,
                                 String categoryColor) {
        if (categoryId == null
                || email == null || email.trim().isEmpty()
                || categoryName == null || categoryName.trim().isEmpty()
                || categoryColor == null || categoryColor.trim().isEmpty()) {
            return "Please fill in all fields";
        }

        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()) {
            return "User not found";
        }

        Optional<TransactionCategory> optionalCategory = transactionCategoryRepository.findById(categoryId);
        if (optionalCategory.isEmpty()) {
            return "Category not found";
        }

        TransactionCategory category = optionalCategory.get();

        if (!category.getUser().getUserId().equals(optionalUser.get().getUserId())) {
            return "Category does not belong to this user";
        }

        if (transactionCategoryRepository.existsByUser_EmailAndCategoryNameIgnoreCaseAndCategoryIdNot(
                email, categoryName, categoryId)) {
            return "Category name already exists";
        }

        category.setCategoryName(categoryName);
        category.setColor(categoryColor);

        transactionCategoryRepository.save(category);

        return "Category updated successfully";
    }

    public String deleteCategory(Integer categoryId) {
        if (categoryId == null) {
            return "Category id is required";
        }

        Optional<TransactionCategory> optionalCategory = transactionCategoryRepository.findById(categoryId);
        if (optionalCategory.isEmpty()) {
            return "Category not found";
        }

        if (transactionRepository.existsByCategory_CategoryId(categoryId)) {
            return "Cannot delete category because it has transactions";
        }

        transactionCategoryRepository.delete(optionalCategory.get());

        return "Category deleted successfully";
    }

    public String createTransaction(String email,
                                    Integer categoryId,
                                    String transactionName,
                                    Double transactionAmount,
                                    String transactionDate,
                                    String transactionType) {
        if (email == null || email.trim().isEmpty()
                || categoryId == null
                || transactionName == null || transactionName.trim().isEmpty()
                || transactionAmount == null
                || transactionDate == null || transactionDate.trim().isEmpty()
                || transactionType == null || transactionType.trim().isEmpty()) {
            return "Please fill in all fields";
        }

        if (transactionAmount <= 0) {
            return "Amount must be greater than 0";
        }

        if (transactionAmount > MAX_TRANSACTION_AMOUNT) {
            return "Amount is too large";
        }

        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()) {
            return "User not found";
        }

        Optional<TransactionCategory> optionalCategory = transactionCategoryRepository.findById(categoryId);
        if (optionalCategory.isEmpty()) {
            return "Category not found";
        }

        Transaction transaction = new Transaction();
        transaction.setUser(optionalUser.get());
        transaction.setCategory(optionalCategory.get());
        transaction.setTransactionName(transactionName);
        transaction.setTransactionAmount(transactionAmount);
        transaction.setTransactionDate(LocalDate.parse(transactionDate));
        transaction.setTransactionType(transactionType);

        transactionRepository.save(transaction);

        return "Transaction created successfully";
    }

    public String updateTransaction(Integer transactionId,
                                    String email,
                                    Integer categoryId,
                                    String transactionName,
                                    Double transactionAmount,
                                    String transactionDate,
                                    String transactionType) {
        if (transactionId == null
                || email == null || email.trim().isEmpty()
                || categoryId == null
                || transactionName == null || transactionName.trim().isEmpty()
                || transactionAmount == null
                || transactionDate == null || transactionDate.trim().isEmpty()
                || transactionType == null || transactionType.trim().isEmpty()) {
            return "Please fill in all fields";
        }

        if (transactionAmount <= 0) {
            return "Amount must be greater than 0";
        }

        if (transactionAmount > MAX_TRANSACTION_AMOUNT) {
            return "Amount is too large";
        }

        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()) {
            return "User not found";
        }

        Optional<TransactionCategory> optionalCategory = transactionCategoryRepository.findById(categoryId);
        if (optionalCategory.isEmpty()) {
            return "Category not found";
        }

        Optional<Transaction> optionalTransaction = transactionRepository.findById(transactionId);
        if (optionalTransaction.isEmpty()) {
            return "Transaction not found";
        }

        Transaction transaction = optionalTransaction.get();
        transaction.setUser(optionalUser.get());
        transaction.setCategory(optionalCategory.get());
        transaction.setTransactionName(transactionName);
        transaction.setTransactionAmount(transactionAmount);
        transaction.setTransactionDate(LocalDate.parse(transactionDate));
        transaction.setTransactionType(transactionType);

        transactionRepository.save(transaction);

        return "Transaction updated successfully";
    }

    public String deleteTransaction(Integer transactionId) {
        if (transactionId == null) {
            return "Transaction id is required";
        }

        Optional<Transaction> optionalTransaction = transactionRepository.findById(transactionId);
        if (optionalTransaction.isEmpty()) {
            return "Transaction not found";
        }

        transactionRepository.delete(optionalTransaction.get());

        return "Transaction deleted successfully";
    }

    public List<TransactionResponse> getTransactionsByUserEmail(String email) {
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()) {
            return new ArrayList<>();
        }

        List<Transaction> transactions = transactionRepository.findByUserOrderByTransactionDateDesc(optionalUser.get());
        List<TransactionResponse> responseList = new ArrayList<>();

        for (Transaction transaction : transactions) {
            responseList.add(new TransactionResponse(
                    transaction.getTransactionId(),
                    resolveCategoryName(transaction),
                    transaction.getTransactionName(),
                    transaction.getTransactionAmount(),
                    transaction.getTransactionDate().toString(),
                    transaction.getTransactionType()
            ));
        }

        return responseList;
    }

    public TransactionResponse getTransactionById(Integer transactionId) {
        Optional<Transaction> optionalTransaction = transactionRepository.findById(transactionId);
        if (optionalTransaction.isEmpty()) {
            return null;
        }

        Transaction transaction = optionalTransaction.get();

        return new TransactionResponse(
                transaction.getTransactionId(),
                resolveCategoryName(transaction),
                transaction.getTransactionName(),
                transaction.getTransactionAmount(),
                transaction.getTransactionDate().toString(),
                transaction.getTransactionType()
        );
    }

    public DashboardSummaryResponse getDashboardSummary(String email) {
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()) {
            return new DashboardSummaryResponse(0.0, 0.0, 0.0);
        }

        List<Transaction> transactions = transactionRepository.findByUser(optionalUser.get());

        double totalIncome = 0.0;
        double totalExpense = 0.0;

        for (Transaction transaction : transactions) {
            if ("income".equalsIgnoreCase(transaction.getTransactionType())) {
                totalIncome += transaction.getTransactionAmount();
            } else if ("expense".equalsIgnoreCase(transaction.getTransactionType())) {
                totalExpense += transaction.getTransactionAmount();
            }
        }

        double currentBalance = totalIncome - totalExpense;

        return new DashboardSummaryResponse(currentBalance, totalIncome, totalExpense);
    }

    public List<MonthlySummaryResponse> getMonthlySummary(String email, int year) {
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()) {
            return new ArrayList<>();
        }

        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.of(year, 12, 31);

        List<Transaction> transactions = transactionRepository
                .findByUserAndTransactionDateBetweenOrderByTransactionDateAsc(
                        optionalUser.get(),
                        startDate,
                        endDate
                );

        List<MonthlySummaryResponse> result = new ArrayList<>();

        for (int month = 1; month <= 12; month++) {
            double income = 0.0;
            double expense = 0.0;

            for (Transaction transaction : transactions) {
                if (transaction.getTransactionDate().getMonthValue() == month) {
                    if ("income".equalsIgnoreCase(transaction.getTransactionType())) {
                        income += transaction.getTransactionAmount();
                    } else if ("expense".equalsIgnoreCase(transaction.getTransactionType())) {
                        expense += transaction.getTransactionAmount();
                    }
                }
            }

            String monthName = YearMonth.of(year, month).getMonth().name();
            monthName = monthName.substring(0, 1).toUpperCase() + monthName.substring(1).toLowerCase();

            result.add(new MonthlySummaryResponse(monthName, income, expense));
        }

        return result;
    }

    public List<MonthlyTransactionResponse> getTransactionsByMonth(String email, int year, int month) {
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()) {
            return new ArrayList<>();
        }

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        List<Transaction> transactions =
                transactionRepository.findByUserAndTransactionDateBetweenOrderByTransactionDateDesc(
                        optionalUser.get(),
                        startDate,
                        endDate
                );

        List<MonthlyTransactionResponse> responseList = new ArrayList<>();

        for (Transaction transaction : transactions) {
            responseList.add(new MonthlyTransactionResponse(
                    transaction.getTransactionId(),
                    resolveCategoryName(transaction),
                    transaction.getTransactionName(),
                    transaction.getTransactionAmount(),
                    transaction.getTransactionDate().toString(),
                    transaction.getTransactionType()
            ));
        }

        return responseList;
    }
}