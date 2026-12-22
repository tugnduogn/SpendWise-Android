package com.example.spendwise.model;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.spendwise.entity.User;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class UserModel {

    private Database database;

    public UserModel(Context context) {
        database = new Database(context, Database.DATABASE_NAME, null, Database.DATABASE_VERSION);
        database.createTables();
    }

    public boolean isEmailExists(String email) {
        SQLiteDatabase db = database.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT id FROM users WHERE email = ?",
                new String[]{email.trim().toLowerCase()});

        boolean exists = cursor.getCount() > 0;

        cursor.close();
        db.close();
        return exists;
    }


    public boolean register(String email, String password, String fullName) {
        if (isEmailExists(email)) {
            return false;
        }

        SQLiteDatabase db = database.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("email", email.trim().toLowerCase());
        values.put("full_name", fullName);
        values.put("password_hash", hashPassword(password));

        long result = db.insert("users", null, values);

        db.close();
        return result != -1;
    }

    public User login(String email, String password) {
        SQLiteDatabase db = database.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT id, email, password_hash, full_name FROM users " +
                        "WHERE email = ? AND password_hash = ?",
                new String[]{email.trim().toLowerCase(), hashPassword(password)});

        User user = null;
        if (cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3)
            );
        }

        cursor.close();
        db.close();
        return user;
    }

    // Băm mật khẩu bằng SHA-256, trả về chuỗi hex 64 ký tự
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes());
            StringBuilder result = new StringBuilder();
            for (byte b : bytes) {
                result.append(String.format("%02x", b));
            }
            return result.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}