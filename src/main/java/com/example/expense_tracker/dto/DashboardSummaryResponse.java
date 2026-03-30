package com.example.expense_tracker.dto;

public class DashboardSummaryResponse {

    private Double currentBalance;
    private Double totalIncome;
    private Double totalExpense;

    public DashboardSummaryResponse() {
    }

    public DashboardSummaryResponse(Double currentBalance, Double totalIncome, Double totalExpense) {
        this.currentBalance = currentBalance;
        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
    }

    public Double getCurrentBalance() {
        return currentBalance;
    }

    public void setCurrentBalance(Double currentBalance) {
        this.currentBalance = currentBalance;
    }

    public Double getTotalIncome() {
        return totalIncome;
    }

    public void setTotalIncome(Double totalIncome) {
        this.totalIncome = totalIncome;
    }

    public Double getTotalExpense() {
        return totalExpense;
    }

    public void setTotalExpense(Double totalExpense) {
        this.totalExpense = totalExpense;
    }
}