package com.example.spendwise.model;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.spendwise.entity.BudgetMonth;

public class BudgetMonthModel {

    private Context context;

    public BudgetMonthModel(Context context) {
        this.context = context;
    }


    public boolean setBudget(int userId, long amountLimit, int month, int year) {
        SQLiteDatabase db = Database.open(context);

        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("amount_limit", amountLimit);
        values.put("month", month);
        values.put("year", year);

        long result = db.replace("budget_month", null, values);   // -1 nếu lỗi

        db.close();
        return result != -1;
    }


    public BudgetMonth getByMonth(int userId, int month, int year) {
        SQLiteDatabase db = Database.open(context);

        Cursor cursor = db.rawQuery(
                "SELECT id, user_id, amount_limit, month, year FROM budget_month "
                        + "WHERE user_id = ? AND month = ? AND year = ?",
                new String[]{String.valueOf(userId), String.valueOf(month), String.valueOf(year)});

        BudgetMonth budgetMonth = null;
        if (cursor.moveToFirst()) {
            budgetMonth = new BudgetMonth(
                    cursor.getInt(0),    // id
                    cursor.getInt(1),    // user_id
                    cursor.getLong(2),   // amount_limit
                    cursor.getInt(3),    // month
                    cursor.getInt(4)     // year
            );
        }

        cursor.close();
        db.close();
        return budgetMonth;
    }
}