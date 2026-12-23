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

    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }

    public void setUserId(int userId) { this.userId = userId; }

    public long getAmountLimit() { return amountLimit; }

    public void setAmountLimit(long amountLimit) { this.amountLimit = amountLimit; }

    public int getMonth() { return month; }

    public void setMonth(int month) { this.month = month; }

    public int getYear() { return year; }

    public void setYear(int year) { this.year = year; }
}
