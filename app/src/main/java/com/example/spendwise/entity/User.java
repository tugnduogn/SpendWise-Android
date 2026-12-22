package com.example.spendwise.entity;


import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

public class User {
    private int id;
    private String email;
    private String passwordHash;
    private String fullname;

    public User(int id, String email, String password, String fullname){
        this.id=id;
        this.email = email;
        this.passwordHash = password;
        this.fullname = fullname;
    }
    public int getId(){
        return id;
    }
    public void setId(int id){
        this.id = id;
    }
    public String getEmail(){
        return email;
    }
    public void setEmail(String email){
        this.email = email;
    }
    public String getPasswordHash(){
        return passwordHash;
    }
    public void setPasswordHash(String passwordHash){
        this.passwordHash = passwordHash;
    }
    public String getFullname (){
        return fullname;
    }
    public void setFullname(String fullName){
        this.fullname=fullname;
    }

}