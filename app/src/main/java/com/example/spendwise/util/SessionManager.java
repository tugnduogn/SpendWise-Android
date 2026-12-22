package com.example.spendwise.util;

import android.content.Context;
import android.content.SharedPreferences;

//luu id nguoi dung dang dang nhap
public class SessionManager {

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences("session", Context.MODE_PRIVATE);
    }

    public static void login(Context context, int userId) {
        getPrefs(context).edit().putInt("user_id", userId).apply();
    }

    public static void logout(Context context) {
        getPrefs(context).edit().clear().apply();
    }

    //tra ve 0 neu chua dang nhap
    public static int getUserId(Context context) {
        return getPrefs(context).getInt("user_id", 0);
    }
}
