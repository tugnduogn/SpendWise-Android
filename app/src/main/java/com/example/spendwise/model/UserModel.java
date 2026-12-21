package com.example.spendwise.model;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.spendwise.entity.User;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class UserModel {

    private Context context;

    public UserModel(Context context) {
        this.context = context;
    }


    public boolean isEmailExists(String email) {
        SQLiteDatabase db = Database.open(context);

        Cursor cursor = db.rawQuery("SELECT id FROM users WHERE email = ?",
                new String[]{email.trim().toLowerCase()});

        boolean exists = cursor.getCount() > 0;

        cursor.close();
        db.close();
        return exists;
    }

    // Đăng ký: trả về true nếu thành công, false nếu email đã tồn tại
    public boolean register(String email, String password, String fullName) {
        if (isEmailExists(email)) {
            return false;
        }

        SQLiteDatabase db = Database.open(context);

        ContentValues values = new ContentValues();
        values.put("email", email.trim().toLowerCase());        // lưu chữ thường
        values.put("full_name", fullName);
        values.put("password_hash", hashPassword(password));    // lưu mật khẩu đã băm

        long result = db.insert("users", null, values);         // trả về -1 nếu lỗi

        db.close();
        return result != -1;
    }

    // Đăng nhập: trả về User nếu đúng, null nếu sai
    public User login(String email, String password) {
        SQLiteDatabase db = Database.open(context);

        Cursor cursor = db.rawQuery("SELECT id, email, password_hash, full_name FROM users " +
                "WHERE email = ? AND password_has = ? ",
                new String[]{email.trim().toLowerCase(), hashPassword(password)});
        User user = null;
        if (cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(0),      // id
                    cursor.getString(1),   // email
                    cursor.getString(2),   // password_hash
                    cursor.getString(3)    // full_name
            );
        }

        cursor.close();
        db.close();
        return user;
    }


    private String hashPassword(String password) {
        try {
           MessageDigest md = MessageDigest.getInstance("SHA-256");
           byte[] bytes = md.digest(password.getBytes());
           StringBuilder result = new StringBuilder();
           for (byte b: bytes){
               result.append(String.format("%02x", b));
           }
            return result.toString();
        }  catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

}