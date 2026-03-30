package com.example.expense_tracker.dto;

public class MonthlyTransactionResponse {

    private Integer transactionId;
    private String categoryName;
    private String transactionName;
    private Double transactionAmount;
    private String transactionDate;
    private String transactionType;

    public MonthlyTransactionResponse() {
    }

    public MonthlyTransactionResponse(Integer transactionId,
                                      String categoryName,
                                      String transactionName,
                                      Double transactionAmount,
                                      String transactionDate,
                                      String transactionType) {
        this.transactionId = transactionId;
        this.categoryName = categoryName;
        this.transactionName = transactionName;
        this.transactionAmount = transactionAmount;
        this.transactionDate = transactionDate;
        this.transactionType = transactionType;
    }

    public Integer getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Integer transactionId) {
        this.transactionId = transactionId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getTransactionName() {
        return transactionName;
    }

    public void setTransactionName(String transactionName) {
        this.transactionName = transactionName;
    }

    public Double getTransactionAmount() {
        return transactionAmount;
    }

    public void setTransactionAmount(Double transactionAmount) {
        this.transactionAmount = transactionAmount;
    }

    public String getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(String transactionDate) {
        this.transactionDate = transactionDate;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }
}