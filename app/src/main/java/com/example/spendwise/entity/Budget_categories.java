package com.example.spendwise.entity;


public class Budget_categories
{

    private int id;
    private int userId;
    private int categoryId;
    private long amountLimit;
    private int month;
    private int year;

    public Budget_categories(int id, int userId, int categoryId, long amountLimit, int month, int year) {
        this.id = id;
        this.userId = userId;
        this.categoryId = categoryId;
        this.amountLimit = amountLimit;
        this.month = month;
        this.year = year;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public long getAmountLimit() {
        return amountLimit;
    }

    public int getMonth() {
        return month;
    }

    public int getYear() {
        return year;
    }
}