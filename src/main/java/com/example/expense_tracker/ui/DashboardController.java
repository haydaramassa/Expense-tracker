package com.example.expense_tracker.ui;

import com.example.expense_tracker.FxApp;
import com.example.expense_tracker.dto.DashboardSummaryResponse;
import com.example.expense_tracker.dto.MonthlySummaryResponse;
import com.example.expense_tracker.dto.TransactionResponse;
import com.example.expense_tracker.service.AuthService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class DashboardController {

    @FXML
    private VBox transactionsContainer;

    @FXML
    private Label lblCurrentBalance;

    @FXML
    private Label lblTotalIncome;

    @FXML
    private Label lblTotalExpense;

    @FXML
    private ComboBox<Integer> cbYear;

    @FXML
    private TableView<com.example.expense_tracker.ui.MonthlySummaryRow> monthlySummaryTable;

    @FXML
    private TableColumn<com.example.expense_tracker.ui.MonthlySummaryRow, String> colMonth;

    @FXML
    private TableColumn<com.example.expense_tracker.ui.MonthlySummaryRow, String> colIncome;

    @FXML
    private TableColumn<com.example.expense_tracker.ui.MonthlySummaryRow, String> colExpense;

    @Autowired
    private AuthService authService;

    private String userEmail;

    @FXML
    public void initialize() {
        colMonth.setCellValueFactory(new PropertyValueFactory<>("month"));
        colIncome.setCellValueFactory(new PropertyValueFactory<>("formattedIncome"));
        colExpense.setCellValueFactory(new PropertyValueFactory<>("formattedExpense"));

        List<Integer> years = new ArrayList<>();
        for (int year = 2020; year <= 2035; year++) {
            years.add(year);
        }

        cbYear.setItems(FXCollections.observableArrayList(years));
        cbYear.setValue(2026);

        cbYear.setOnAction(e -> loadMonthlySummary());

        monthlySummaryTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 1) {
                com.example.expense_tracker.ui.MonthlySummaryRow selectedRow = monthlySummaryTable.getSelectionModel().getSelectedItem();

                if (selectedRow == null || cbYear.getValue() == null) {
                    return;
                }

                boolean hasData =
                        (selectedRow.getIncome() != null && selectedRow.getIncome() > 0)
                                || (selectedRow.getExpense() != null && selectedRow.getExpense() > 0);

                if (!hasData) {
                    return;
                }

                int month = getMonthNumber(selectedRow.getMonth());
                if (month > 0) {
                    openMonthlyTransactionsWindow(cbYear.getValue(), month);
                }
            }
        });
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
        loadTransactions();
        loadDashboardSummary();
        loadMonthlySummary();
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void refreshTransactions() {
        loadTransactions();
    }

    public void refreshDashboardSummary() {
        loadDashboardSummary();
    }

    public void refreshMonthlySummary() {
        loadMonthlySummary();
    }

    public void openCreateCategoryWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/CreateCategory.fxml"));
            loader.setControllerFactory(FxApp.getContext()::getBean);

            Parent root = loader.load();

            CreateCategoryController controller = loader.getController();
            controller.setUserEmail(userEmail);

            Stage stage = new Stage();
            stage.setTitle("Create new Category");
            stage.setScene(new Scene(root));
            stage.initOwner(transactionsContainer.getScene().getWindow());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void openViewCategoriesWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ViewCategories.fxml"));
            loader.setControllerFactory(FxApp.getContext()::getBean);

            Parent root = loader.load();

            ViewCategoriesController controller = loader.getController();
            controller.setUserEmail(userEmail);
            controller.setParentController(this);

            Stage stage = new Stage();
            stage.setTitle("View Categories");
            stage.setScene(new Scene(root));
            stage.initOwner(transactionsContainer.getScene().getWindow());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openAddTransactionWindow() {
        try {
            java.util.List<com.example.expense_tracker.dto.CategoryResponse> categories =
                    authService.getCategoriesByUserEmail(userEmail);

            if (categories == null || categories.isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Error", "Please create a category first");
                return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AddTransaction.fxml"));
            loader.setControllerFactory(FxApp.getContext()::getBean);

            Parent root = loader.load();

            AddTransactionController controller = loader.getController();
            controller.setUserEmail(userEmail);
            controller.setParentController(this);

            Stage stage = new Stage();
            stage.setTitle("Add Transaction");
            stage.setScene(new Scene(root));
            stage.initOwner(transactionsContainer.getScene().getWindow());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openMonthlyChartWindow() {
        try {
            if (cbYear.getValue() == null) {
                showAlert(Alert.AlertType.ERROR, "Error", "Please select a year first");
                return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MonthlyChart.fxml"));
            loader.setControllerFactory(FxApp.getContext()::getBean);

            Parent root = loader.load();

            MonthlyChartController controller = loader.getController();
            controller.setChartData(userEmail, cbYear.getValue());

            Stage stage = new Stage();
            stage.setTitle("Monthly Chart");
            stage.setScene(new Scene(root));
            stage.initOwner(monthlySummaryTable.getScene().getWindow());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void deleteAccount() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to delete your account?");

        Optional<javafx.scene.control.ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == javafx.scene.control.ButtonType.OK) {
            String deleteResult = FxApp.getContext()
                    .getBean(AuthService.class)
                    .deleteUser(userEmail);

            if (deleteResult.equals("User deleted successfully")) {
                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                successAlert.setTitle("Success");
                successAlert.setHeaderText(null);
                successAlert.setContentText(deleteResult);
                successAlert.showAndWait();

                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/LoginView.fxml"));
                    loader.setControllerFactory(FxApp.getContext()::getBean);

                    AnchorPane root = loader.load();

                    Stage stage = new Stage();
                    stage.setScene(new Scene(root));
                    stage.show();

                    Stage currentStage = (Stage) Window.getWindows()
                            .filtered(Window::isShowing)
                            .get(0);
                    currentStage.close();

                } catch (Exception e) {
                    e.printStackTrace();
                }

            } else {
                showAlert(Alert.AlertType.ERROR, "Error", deleteResult);
            }
        }
    }

    @FXML
    private void logout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Logout");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to logout?");

        Optional<javafx.scene.control.ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == javafx.scene.control.ButtonType.OK) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/LoginView.fxml"));
                loader.setControllerFactory(FxApp.getContext()::getBean);

                AnchorPane root = loader.load();

                Stage stage = (Stage) Window.getWindows()
                        .filtered(Window::isShowing)
                        .get(0);
                stage.setScene(new Scene(root));
                stage.show();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void loadTransactions() {
        if (transactionsContainer == null || userEmail == null || userEmail.isBlank()) {
            return;
        }

        transactionsContainer.getChildren().clear();

        List<TransactionResponse> transactions = authService.getTransactionsByUserEmail(userEmail);

        for (TransactionResponse transaction : transactions) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/TransactionItem.fxml"));
                loader.setControllerFactory(FxApp.getContext()::getBean);

                AnchorPane item = loader.load();

                TransactionItemController controller = loader.getController();
                controller.setParentController(this);
                controller.setTransactionData(
                        transaction.getTransactionId(),
                        transaction.getCategoryName(),
                        transaction.getTransactionName(),
                        transaction.getTransactionDate(),
                        transaction.getTransactionAmount(),
                        transaction.getTransactionType()
                );

                transactionsContainer.getChildren().add(item);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void loadDashboardSummary() {
        if (userEmail == null || userEmail.isBlank()) {
            return;
        }

        DashboardSummaryResponse summary = authService.getDashboardSummary(userEmail);

        lblCurrentBalance.setText(MoneyFormatter.format(summary.getCurrentBalance()));
        lblTotalIncome.setText(MoneyFormatter.format(summary.getTotalIncome()));
        lblTotalExpense.setText(MoneyFormatter.format(summary.getTotalExpense()));

        if (summary.getCurrentBalance() > 0) {
            lblCurrentBalance.setStyle("-fx-text-fill: #36c94b; -fx-font-size: 24px; -fx-font-weight: bold;");
        } else if (summary.getCurrentBalance() < 0) {
            lblCurrentBalance.setStyle("-fx-text-fill: #e63b4a; -fx-font-size: 24px; -fx-font-weight: bold;");
        } else {
            lblCurrentBalance.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");
        }

        lblTotalIncome.setStyle("-fx-text-fill: #36c94b; -fx-font-size: 24px; -fx-font-weight: bold;");
        lblTotalExpense.setStyle("-fx-text-fill: #e63b4a; -fx-font-size: 24px; -fx-font-weight: bold;");
    }

    private void loadMonthlySummary() {
        if (userEmail == null || userEmail.isBlank() || cbYear.getValue() == null) {
            return;
        }

        List<MonthlySummaryResponse> summaryList =
                authService.getMonthlySummary(userEmail, cbYear.getValue());

        List<com.example.expense_tracker.ui.MonthlySummaryRow> rows = new ArrayList<>();

        for (MonthlySummaryResponse summary : summaryList) {
            rows.add(new com.example.expense_tracker.ui.MonthlySummaryRow(
                    summary.getMonth(),
                    summary.getIncome(),
                    summary.getExpense()
            ));
        }

        monthlySummaryTable.setItems(FXCollections.observableArrayList(rows));
    }

    private int getMonthNumber(String monthName) {
        return switch (monthName.toLowerCase()) {
            case "january" -> 1;
            case "february" -> 2;
            case "march" -> 3;
            case "april" -> 4;
            case "may" -> 5;
            case "june" -> 6;
            case "july" -> 7;
            case "august" -> 8;
            case "september" -> 9;
            case "october" -> 10;
            case "november" -> 11;
            case "december" -> 12;
            default -> 0;
        };
    }

    private void openMonthlyTransactionsWindow(int year, int month) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MonthlyTransactions.fxml"));
            loader.setControllerFactory(FxApp.getContext()::getBean);

            Parent root = loader.load();

            MonthlyTransactionsController controller = loader.getController();
            controller.setParentController(this);
            controller.setMonthData(userEmail, year, month);

            Stage stage = new Stage();
            stage.setTitle("Monthly Transactions");
            stage.setScene(new Scene(root));
            stage.initOwner(monthlySummaryTable.getScene().getWindow());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void refreshAllDashboardData() {
        loadTransactions();
        loadDashboardSummary();
        loadMonthlySummary();
    }
    @FXML
    private void showAboutDialog() {
        showAlert(
                Alert.AlertType.INFORMATION,
                "About",
                "Expense Tracker\nVersion 1.0\nBuilt with JavaFX and Spring Boot \n\n designed by Haydara Massa"

        );
    }
}