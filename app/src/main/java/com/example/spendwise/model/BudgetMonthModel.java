package com.example.spendwise.model;

import android.content.Context;
import android.database.Cursor;

import com.example.spendwise.entity.BudgetMonth;

//ngan sach tong cua ca thang
public class BudgetMonthModel {

    private final Database database;

    public BudgetMonthModel(Context context) {
        database = new Database(context, Database.DATABASE_NAME, null, Database.DATABASE_VERSION);
        database.createTables();
    }

    //moi thang chi co 1 dong (UNIQUE) nen dung INSERT OR REPLACE
    public void setBudget(int userId, long amountLimit, int month, int year) {
        database.executeSQL("INSERT OR REPLACE INTO budget_month(user_id, amount_limit, month, year) VALUES(" +
                userId + ", " + amountLimit + ", " + month + ", " + year + ")");
    }

    //tra ve null neu thang do chua dat
    public BudgetMonth getByMonth(int userId, int month, int year) {
        Cursor rs = database.retrieveData("SELECT id, user_id, amount_limit, month, year FROM budget_month" +
                " WHERE user_id = " + userId + " AND month = " + month + " AND year = " + year);
        BudgetMonth budget = null;
        if (rs.moveToNext()) {
            budget = new BudgetMonth(rs.getInt(0), rs.getInt(1), rs.getLong(2), rs.getInt(3), rs.getInt(4));
        }
        rs.close();
        return budget;
    }
}
