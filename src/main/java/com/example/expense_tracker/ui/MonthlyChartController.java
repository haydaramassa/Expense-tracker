package com.example.expense_tracker.ui;

import com.example.expense_tracker.dto.MonthlySummaryResponse;
import com.example.expense_tracker.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class MonthlyChartController {

    @FXML
    private Label lblChartTitle;

    @FXML
    private BarChart<String, Number> monthlyBarChart;

    @FXML
    private CategoryAxis xAxis;

    @FXML
    private NumberAxis yAxis;

    @Autowired
    private AuthService authService;

    public void setChartData(String email, int year) {
        lblChartTitle.setText("Monthly Chart - " + year);

        List<MonthlySummaryResponse> summaryList = authService.getMonthlySummary(email, year);

        monthlyBarChart.getData().clear();

        XYChart.Series<String, Number> incomeSeries = new XYChart.Series<>();
        incomeSeries.setName("Income");

        XYChart.Series<String, Number> expenseSeries = new XYChart.Series<>();
        expenseSeries.setName("Expense");

        for (MonthlySummaryResponse summary : summaryList) {
            incomeSeries.getData().add(new XYChart.Data<>(summary.getMonth(), summary.getIncome()));
            expenseSeries.getData().add(new XYChart.Data<>(summary.getMonth(), summary.getExpense()));
        }

        monthlyBarChart.getData().addAll(incomeSeries, expenseSeries);
    }
}