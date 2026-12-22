package com.example.spendwise.model;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.spendwise.entity.Budget_categories;

import java.util.ArrayList;
import java.util.List;

public class BudgetCategoriesModel {

    private Database database;

    public BudgetCategoriesModel(Context context) {
        database = new Database(context, Database.DATABASE_NAME, null, Database.DATABASE_VERSION);
        database.createTables();
    }


    public boolean setAmount(int userId, int categoryId, long amountLimit, int month, int year) {
        SQLiteDatabase db = database.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("category_id", categoryId);
        values.put("amount_limit", amountLimit);
        values.put("month", month);
        values.put("year", year);

        long result = db.replace("budgets", null, values);   // -1 nếu lỗi

        db.close();
        return result != -1;
    }


    public List<Budget_categories> getByMonth(int userId, int month, int year) {
        SQLiteDatabase db = database.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id, user_id, category_id, amount_limit, month, year FROM budgets "
                        + "WHERE user_id = ? AND month = ? AND year = ?",
                new String[]{String.valueOf(userId), String.valueOf(month), String.valueOf(year)});

        List<Budget_categories> list = new ArrayList<>();
        while (cursor.moveToNext()) {
            list.add(new Budget_categories(
                    cursor.getInt(0),    // id
                    cursor.getInt(1),    // user_id
                    cursor.getInt(2),    // category_id
                    cursor.getLong(3),   // amount_limit
                    cursor.getInt(4),    // month
                    cursor.getInt(5)     // year
            ));
        }

        cursor.close();
        db.close();
        return list;
    }


    public long getTotalMonth(int userId, int month, int year) {
        long total = 0;
        for (Budget_categories budget : getByMonth(userId, month, year)) {
            total = total + budget.getAmountLimit();
        }
        return total;
    }


    public boolean delete(int id) {
        SQLiteDatabase db = database.getWritableDatabase();
        int rows = db.delete("budgets", "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }
}