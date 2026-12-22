package com.example.spendwise.model;

import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;

import com.example.spendwise.entity.Category;
import com.example.spendwise.entity.CategorySpending;
import com.example.spendwise.entity.Transaction;

import java.util.ArrayList;

//class them, sua, xoa, truy van bang transactions
public class TransactionModel {

    private static final String SELECT =
            "SELECT id, user_id, category_id, amount, type, note, date FROM transactions";

    private final Database database;

    public TransactionModel(Context context) {
        database = new Database(context, Database.DATABASE_NAME, null, Database.DATABASE_VERSION);
        database.createTables();
    }

    //id tu tang nen khong chen
    public void insert(Transaction transaction) {
        database.executeSQL("INSERT INTO transactions" +
                "(user_id, category_id, amount, type, note, date) VALUES(" +
                transaction.getUserId() + ", " +
                transaction.getCategoryId() + ", " +
                transaction.getAmount() + ", " +
                transaction.getType() + ", " +
                escape(transaction.getNote()) + ", " +
                transaction.getDate() + ")");
    }

    public void update(Transaction transaction) {
        database.executeSQL("UPDATE transactions SET " +
                "category_id = " + transaction.getCategoryId() + ", " +
                "amount = " + transaction.getAmount() + ", " +
                "type = " + transaction.getType() + ", " +
                "note = " + escape(transaction.getNote()) + ", " +
                "date = " + transaction.getDate() +
                " WHERE id = " + transaction.getId() +
                " AND user_id = " + transaction.getUserId());
    }

    public void delete(int id, int userId) {
        database.executeSQL("DELETE FROM transactions" +
                " WHERE id = " + id + " AND user_id = " + userId);
    }

    //moi nhat xep truoc
    public ArrayList<Transaction> getAll(int userId) {
        return getList(SELECT +
                " WHERE user_id = " + userId +
                " ORDER BY date DESC, id DESC");
    }

    //lay giao dich trong khoang thoi gian [from, to], don vi mili giay
    public ArrayList<Transaction> getByDateRange(int userId, long from, long to) {
        return getList(SELECT +
                " WHERE user_id = " + userId +
                " AND date BETWEEN " + from + " AND " + to +
                " ORDER BY date DESC, id DESC");
    }

    //tra ve null neu khong tim thay
    public Transaction getById(int id, int userId) {
        ArrayList<Transaction> list = getList(SELECT +
                " WHERE id = " + id + " AND user_id = " + userId);
        return list.isEmpty() ? null : list.get(0);
    }

    //tong tien thu hoac chi trong khoang thoi gian [from, to]
    public long getTotal(int userId, int type, long from, long to) {
        Cursor cursor = database.retrieveData("SELECT SUM(amount) FROM transactions" +
                " WHERE user_id = " + userId + " AND type = " + type +
                " AND date BETWEEN " + from + " AND " + to);
        cursor.moveToFirst();
        long total = cursor.getLong(0); //khong co giao dich thi la 0
        cursor.close();
        return total;
    }

    //so da chi cua tung danh muc chi trong khoang [from, to], nhieu nhat xep truoc
    //danh muc chua chi gi van co trong danh sach voi spent = 0
    public ArrayList<CategorySpending> getSpendingByCategory(int userId, long from, long to) {
        ArrayList<CategorySpending> list = new ArrayList<>();
        Cursor rs = database.retrieveData("SELECT c.id, c.name, IFNULL(SUM(t.amount), 0) AS spent" +
                " FROM categories c LEFT JOIN transactions t ON t.category_id = c.id" +
                " AND t.type = " + Category.TYPE_EXPENSE +
                " AND t.date BETWEEN " + from + " AND " + to +
                " WHERE c.user_id = " + userId + " AND c.type = " + Category.TYPE_EXPENSE +
                " GROUP BY c.id, c.name ORDER BY spent DESC, c.id");
        while (rs.moveToNext()) {
            list.add(new CategorySpending(rs.getInt(0), rs.getString(1), rs.getLong(2), 0));
        }
        rs.close();
        return list;
    }

    //ghi chu co the de trong
    private String escape(String note) {
        return DatabaseUtils.sqlEscapeString(note == null ? "" : note);
    }

    //duyet cursor va chuyen thanh danh sach doi tuong
    private ArrayList<Transaction> getList(String sql) {
        ArrayList<Transaction> list = new ArrayList<>();
        Cursor rs = database.retrieveData(sql);
        while (rs.moveToNext()) {
            list.add(new Transaction(
                    rs.getInt(0),
                    rs.getInt(1),
                    rs.getInt(2),
                    rs.getLong(3),
                    rs.getInt(4),
                    rs.getString(5),
                    rs.getLong(6)));
        }
        rs.close();
        return list;
    }
}
