package com.example.spendwise.model;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

public class Database {
        public static SQLiteDatabase open(Context context){
            SQLiteDatabase db = context.openOrCreateDatabase("spendwise.db",
                    Context.MODE_PRIVATE, null);
            db.execSQL("PRAGMA foreign_keys = ON");

            String sqlUsers = "CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "email TEXT NOT NULL UNIQUE," +
                    "full_name TEXT NOT NULL," +
                    "password_hash TEXT NOT NULL)";
            db.execSQL(sqlUsers);

            //categories
            //transactions
            //budgets
            return db;
        }

}