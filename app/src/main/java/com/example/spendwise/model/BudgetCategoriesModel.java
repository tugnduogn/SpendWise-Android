package com.example.spendwise.model;

import android.content.Context;
import android.database.Cursor;

import com.example.spendwise.entity.Budget_categories;

import java.util.ArrayList;

//han muc tung danh muc trong thang
public class BudgetCategoriesModel {

    private final Database database;

    public BudgetCategoriesModel(Context context) {
        database = new Database(context, Database.DATABASE_NAME, null, Database.DATABASE_VERSION);
        database.createTables();
    }

    public void setAmount(int userId, int categoryId, long amountLimit, int month, int year) {
        database.executeSQL("INSERT OR REPLACE INTO budgets(user_id, category_id, amount_limit, month, year) VALUES(" +
                userId + ", " + categoryId + ", " + amountLimit + ", " + month + ", " + year + ")");
    }

    public ArrayList<Budget_categories> getByMonth(int userId, int month, int year) {
        ArrayList<Budget_categories> list = new ArrayList<>();
        Cursor rs = database.retrieveData("SELECT id, user_id, category_id, amount_limit, month, year FROM budgets" +
                " WHERE user_id = " + userId + " AND month = " + month + " AND year = " + year);
        while (rs.moveToNext()) {
            list.add(new Budget_categories(rs.getInt(0), rs.getInt(1), rs.getInt(2),
                    rs.getLong(3), rs.getInt(4), rs.getInt(5)));
        }
        rs.close();
        return list;
    }

    //tong han muc da chia cho cac danh muc
    public long getTotalMonth(int userId, int month, int year) {
        long total = 0;
        for (Budget_categories budget : getByMonth(userId, month, year)) {
            total += budget.getAmountLimit();
        }
        return total;
    }

    public void delete(int userId, int categoryId, int month, int year) {
        database.executeSQL("DELETE FROM budgets WHERE user_id = " + userId +
                " AND category_id = " + categoryId + " AND month = " + month + " AND year = " + year);
    }
}
