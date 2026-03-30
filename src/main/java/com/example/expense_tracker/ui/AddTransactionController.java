package com.example.expense_tracker.ui;

import com.example.expense_tracker.dto.CategoryResponse;
import com.example.expense_tracker.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import javafx.scene.control.TextFormatter;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class AddTransactionController {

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
    private Button btnSaveTransaction;

    @FXML
    private Button btnCancel;

    @Autowired
    private AuthService authService;

    private DashboardController parentController;
    private String userEmail;

    private final Map<String, Integer> categoryMap = new HashMap<>();

    public void setParentController(DashboardController parentController) {
        this.parentController = parentController;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
        loadCategories();

        if (dpTransactionDate.getValue() == null) {
            dpTransactionDate.setValue(java.time.LocalDate.now());
        }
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

    @FXML
    private void saveTransaction() {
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

        String result = authService.createTransaction(
                userEmail,
                categoryId,
                transactionName,
                amount,
                selectedDate.toString(),
                transactionType
        );

        if (result.equals("Transaction created successfully")) {
            showAlert(Alert.AlertType.INFORMATION, "Success", result);

            if (parentController != null) {
                parentController.refreshTransactions();
                parentController.refreshDashboardSummary();
                parentController.refreshMonthlySummary();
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