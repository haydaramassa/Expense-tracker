package com.example.expense_tracker.dto;

public class CategoryResponse {

    private Integer categoryId;
    private String categoryName;
    private String color;

    public CategoryResponse() {
    }

    public CategoryResponse(Integer categoryId, String categoryName, String color) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.color = color;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }
}