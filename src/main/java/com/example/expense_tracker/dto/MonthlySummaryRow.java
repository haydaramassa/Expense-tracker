package com.example.expense_tracker.ui;

public class MonthlySummaryRow {

    private String month;
    private Double income;
    private Double expense;

    public MonthlySummaryRow(String month, Double income, Double expense) {
        this.month = month;
        this.income = income;
        this.expense = expense;
    }

    public String getMonth() {
        return month;
    }

    public Double getIncome() {
        return income;
    }

    public Double getExpense() {
        return expense;
    }

    public String getFormattedIncome() {
        return MoneyFormatter.format(income);
    }

    public String getFormattedExpense() {
        return MoneyFormatter.format(expense);
    }
}