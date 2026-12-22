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

            //budgets_month - hạn mức cho cả tháng
            String sqlBudgetMonth = "CREATE TABLE IF NOT EXISTS budget_month ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "user_id INTEGER NOT NULL, "
                    + "amount_limit INTEGER NOT NULL, "
                    + "month INTEGER NOT NULL, "
                    + "year INTEGER NOT NULL, "
                    + "UNIQUE (user_id, month, year), "
                    + "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)";
            db.execSQL(sqlBudgetMonth);
            //budgets_categories - hạn mức cho từng danh mục
            String sqlBudgetsCategories = "CREATE TABLE IF NOT EXISTS budgets_categories ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "user_id INTEGER NOT NULL, "
                    + "category_id INTEGER NOT NULL, "
                    + "amount_limit INTEGER NOT NULL, "
                    + "month INTEGER NOT NULL, "
                    + "year INTEGER NOT NULL, "
                    + "UNIQUE (user_id, category_id, month, year), "
                    + "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE, "
                    + "FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE)";
            db.execSQL(sqlBudgetsCategories);

            return db;
        }

}