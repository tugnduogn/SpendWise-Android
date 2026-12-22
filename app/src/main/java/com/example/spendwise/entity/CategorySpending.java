package com.example.spendwise.entity;

//mot dong o man ngan sach / bao cao: danh muc kem so da chi va han muc
public class CategorySpending {

    private int categoryId;
    private String name;
    private long spent;
    private long amountLimit; //0: chua dat han muc

    public CategorySpending(int categoryId, String name, long spent, long amountLimit) {
        this.categoryId = categoryId;
        this.name = name;
        this.spent = spent;
        this.amountLimit = amountLimit;
    }

    public int getCategoryId() { return categoryId; }

    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public long getSpent() { return spent; }

    public void setSpent(long spent) { this.spent = spent; }

    public long getAmountLimit() { return amountLimit; }

    public void setAmountLimit(long amountLimit) { this.amountLimit = amountLimit; }
}
