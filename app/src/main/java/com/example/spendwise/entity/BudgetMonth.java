package com.example.spendwise.entity;

public class BudgetMonth {

    private int id;
    private int userId;
    private long amountLimit;
    private int month;
    private int year;

    public BudgetMonth(int id, int userId, long amountLimit, int month, int year) {
        this.id = id;
        this.userId = userId;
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