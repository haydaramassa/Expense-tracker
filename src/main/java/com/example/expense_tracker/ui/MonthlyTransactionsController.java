package com.example.expense_tracker.ui;

import com.example.expense_tracker.FxApp;
import com.example.expense_tracker.dto.MonthlyTransactionResponse;
import com.example.expense_tracker.service.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

@Controller
public class MonthlyTransactionsController {

    @FXML
    private Label lblTitle;

    @FXML
    private VBox transactionsContainer;

    @FXML
    private Label lblEmptyMessage;

    @Autowired
    private AuthService authService;

    private String userEmail;
    private int year;
    private int month;
    private DashboardController parentController;

    public void setParentController(DashboardController parentController) {
        this.parentController = parentController;
    }

    public void setMonthData(String userEmail, int year, int month) {
        this.userEmail = userEmail;
        this.year = year;
        this.month = month;

        String monthName = Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        lblTitle.setText(monthName + " " + year + " Transactions");

        loadMonthlyTransactions();
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void refreshMonthlyTransactions() {
        loadMonthlyTransactions();
    }

    private void loadMonthlyTransactions() {
        transactionsContainer.getChildren().clear();

        List<MonthlyTransactionResponse> transactions =
                authService.getTransactionsByMonth(userEmail, year, month);

        if (transactions.isEmpty()) {
            lblEmptyMessage.setVisible(true);
            lblEmptyMessage.setManaged(true);
            return;
        }

        lblEmptyMessage.setVisible(false);
        lblEmptyMessage.setManaged(false);

        for (MonthlyTransactionResponse transaction : transactions) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/TransactionItem.fxml"));
                loader.setControllerFactory(FxApp.getContext()::getBean);

                AnchorPane item = loader.load();

                TransactionItemController controller = loader.getController();
                controller.setParentController(parentController);
                controller.setMonthlyParentController(this);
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
}