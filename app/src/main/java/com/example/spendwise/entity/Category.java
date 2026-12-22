package com.example.spendwise.entity;

public class Category {
    public static final int TYPE_EXPENSE = 0; //chi tieu
    public static final int TYPE_INCOME = 1;  //thu nhap

    private int id;
    private int userId;
    private String name;
    private int type;

    public Category(int id, int userId, String name, int type) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.type = type;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }
}
