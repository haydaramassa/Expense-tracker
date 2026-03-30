package com.example.expense_tracker.ui;

import com.example.expense_tracker.FxApp;
import com.example.expense_tracker.service.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;

@Controller
@Scope("prototype")
public class TransactionItemController {

    @FXML
    private Label lblCategoryName;

    @FXML
    private Label lblTransactionName;

    @FXML
    private Label lblTransactionDate;

    @FXML
    private Label lblTransactionAmount;

    @FXML
    private Button btnEdit;

    @FXML
    private Button btnDelete;

    @Autowired
    private AuthService authService;

    private Integer transactionId;
    private DashboardController parentController;
    private MonthlyTransactionsController monthlyParentController;

    public void setParentController(DashboardController parentController) {
        this.parentController = parentController;
    }

    public void setMonthlyParentController(MonthlyTransactionsController monthlyParentController) {
        this.monthlyParentController = monthlyParentController;
    }

    public void setTransactionData(Integer transactionId,
                                   String categoryName,
                                   String transactionName,
                                   String transactionDate,
                                   Double transactionAmount,
                                   String transactionType) {

        this.transactionId = transactionId;

        lblCategoryName.setText(categoryName);
        lblTransactionName.setText(transactionName);
        lblTransactionDate.setText(transactionDate);
        lblTransactionAmount.setText(MoneyFormatter.format(transactionAmount));

        if ("income".equalsIgnoreCase(transactionType)) {
            lblTransactionAmount.setStyle("-fx-text-fill: #36c94b; -fx-font-size: 14px; -fx-font-weight: bold;");
        } else {
            lblTransactionAmount.setStyle("-fx-text-fill: #c73b48; -fx-font-size: 14px; -fx-font-weight: bold;");
        }
    }

    @FXML
    private void deleteTransaction() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to delete \"" + lblTransactionName.getText() + "\"?");

        java.util.Optional<javafx.scene.control.ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == javafx.scene.control.ButtonType.OK) {
            String deleteResult = authService.deleteTransaction(transactionId);

            if (deleteResult.equals("Transaction deleted successfully")) {
                if (parentController != null) {
                    parentController.refreshTransactions();
                    parentController.refreshDashboardSummary();
                    parentController.refreshMonthlySummary();
                }

                if (monthlyParentController != null) {
                    monthlyParentController.refreshMonthlyTransactions();
                }

            } else {
                Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                errorAlert.setTitle("Error");
                errorAlert.setHeaderText(null);
                errorAlert.setContentText(deleteResult);
                errorAlert.showAndWait();
            }
        }
    }

    @FXML
    private void openEditTransactionWindow() {
        try {
            String email = null;
            if (parentController != null) {
                email = parentController.getUserEmail();
            } else if (monthlyParentController != null) {
                email = monthlyParentController.getUserEmail();
            }

            java.util.List<com.example.expense_tracker.dto.CategoryResponse> categories =
                    authService.getCategoriesByUserEmail(email);

            if (categories == null || categories.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText(null);
                alert.setContentText("Please create a category first");
                alert.showAndWait();
                return;
            }
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/EditTransaction.fxml"));
            loader.setControllerFactory(FxApp.getContext()::getBean);

            Parent root = loader.load();

            EditTransactionController controller = loader.getController();
            controller.setParentController(parentController);
            controller.setMonthlyParentController(monthlyParentController);

            controller.setTransactionData(email, transactionId);

            Stage stage = new Stage();
            stage.setTitle("Edit Transaction");
            stage.setScene(new Scene(root));

            if (btnEdit.getScene() != null) {
                stage.initOwner(btnEdit.getScene().getWindow());
            }
            stage.initModality(Modality.APPLICATION_MODAL);

            stage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}