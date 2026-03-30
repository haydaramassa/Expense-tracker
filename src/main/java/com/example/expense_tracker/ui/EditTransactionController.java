package com.example.expense_tracker.ui;

import com.example.expense_tracker.dto.CategoryResponse;
import com.example.expense_tracker.dto.TransactionResponse;
import com.example.expense_tracker.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class EditTransactionController {

    @FXML
    private ComboBox<String> cbCategory;

    @FXML
    private TextField txtTransactionName;

    @FXML
    private TextField txtAmount;

    @FXML
    private DatePicker dpTransactionDate;

    @FXML
    private RadioButton rbIncome;

    @FXML
    private RadioButton rbExpense;

    @FXML
    private ToggleGroup transactionTypeGroup;

    @FXML
    private Button btnUpdateTransaction;

    @FXML
    private Button btnCancel;

    @Autowired
    private AuthService authService;

    private String userEmail;
    private Integer transactionId;
    private DashboardController parentController;
    private MonthlyTransactionsController monthlyParentController;

    private final Map<String, Integer> categoryMap = new HashMap<>();

    public void setParentController(DashboardController parentController) {
        this.parentController = parentController;
    }

    public void setMonthlyParentController(MonthlyTransactionsController monthlyParentController) {
        this.monthlyParentController = monthlyParentController;
    }

    public void setTransactionData(String userEmail, Integer transactionId) {
        this.userEmail = userEmail;
        this.transactionId = transactionId;

        loadCategories();
        loadTransactionDetails();
    }

    private void loadCategories() {
        cbCategory.getItems().clear();
        categoryMap.clear();

        List<CategoryResponse> categories = authService.getCategoriesByUserEmail(userEmail);

        for (CategoryResponse category : categories) {
            cbCategory.getItems().add(category.getCategoryName());
            categoryMap.put(category.getCategoryName(), category.getCategoryId());
        }
    }

    private void loadTransactionDetails() {
        TransactionResponse transaction = authService.getTransactionById(transactionId);

        if (transaction == null) {
            showAlert(Alert.AlertType.ERROR, "Error", "Transaction not found");
            closeWindow();
            return;
        }

        cbCategory.setValue(transaction.getCategoryName());
        txtTransactionName.setText(transaction.getTransactionName());
        txtAmount.setText(String.valueOf(transaction.getTransactionAmount()));
        dpTransactionDate.setValue(LocalDate.parse(transaction.getTransactionDate()));

        if ("income".equalsIgnoreCase(transaction.getTransactionType())) {
            rbIncome.setSelected(true);
        } else if ("expense".equalsIgnoreCase(transaction.getTransactionType())) {
            rbExpense.setSelected(true);
        }
    }

    @FXML
    private void updateTransaction() {
        String selectedCategoryName = cbCategory.getValue();
        String transactionName = txtTransactionName.getText().trim();
        String amountText = txtAmount.getText().trim();
        LocalDate selectedDate = dpTransactionDate.getValue();

        String transactionType = null;
        if (rbIncome.isSelected()) {
            transactionType = "income";
        } else if (rbExpense.isSelected()) {
            transactionType = "expense";
        }

        if (selectedCategoryName == null || transactionName.isEmpty() || amountText.isEmpty()
                || selectedDate == null || transactionType == null) {
            showAlert(Alert.AlertType.ERROR, "Error", "Please fill in all fields");
            return;
        }

        Double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Amount must be a valid number");
            return;
        }

        if (amount <= 0) {
            showAlert(Alert.AlertType.ERROR, "Error", "Amount must be greater than 0");
            return;
        }

        if (amount > 1_000_000) {
            showAlert(Alert.AlertType.ERROR, "Error", "Amount is too large");
            return;
        }

        Integer categoryId = categoryMap.get(selectedCategoryName);

        String result = authService.updateTransaction(
                transactionId,
                userEmail,
                categoryId,
                transactionName,
                amount,
                selectedDate.toString(),
                transactionType
        );

        if (result.equals("Transaction updated successfully")) {
            showAlert(Alert.AlertType.INFORMATION, "Success", result);

            if (parentController != null) {
                parentController.refreshTransactions();
                parentController.refreshDashboardSummary();
                parentController.refreshMonthlySummary();
            }

            if (monthlyParentController != null) {
                monthlyParentController.refreshMonthlyTransactions();
            }

            closeWindow();
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", result);
        }
    }

    @FXML
    private void closeWindow() {
        Stage stage = (Stage) btnCancel.getScene().getWindow();
        stage.close();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    @FXML
    public void initialize() {
        txtAmount.setTextFormatter(new TextFormatter<>(change -> {
            String newText = change.getControlNewText();

            if (newText.isEmpty()) {
                return change;
            }

            if (newText.matches("\\d*(\\.\\d{0,2})?")) {
                return change;
            }

            return null;
        }));
    }
}