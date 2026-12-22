package com.example.spendwise.model;

import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;

import com.example.spendwise.entity.Category;

import java.util.ArrayList;

//class them, sua, xoa, truy van bang categories
public class CategoryModel {

    private final Database database;

    public CategoryModel(Context context) {
        database = new Database(context, Database.DATABASE_NAME, null, Database.DATABASE_VERSION);
        database.createTables();
    }

    //id tu tang nen khong chen
    public void insert(Category category) {
        database.executeSQL("INSERT INTO categories(user_id, name, type) VALUES(" +
                category.getUserId() + ", " +
                //sqlEscapeString them dau nhay va xu ly ten co dau '
                DatabaseUtils.sqlEscapeString(category.getName()) + ", " +
                category.getType() + ")");
    }

    public void update(Category category) {
        database.executeSQL("UPDATE categories SET " +
                "name = " + DatabaseUtils.sqlEscapeString(category.getName()) + ", " +
                "type = " + category.getType() +
                " WHERE id = " + category.getId() +
                " AND user_id = " + category.getUserId());
    }

    //danh muc da co giao dich hay chua
    public boolean isUsed(int id, int userId) {
        Cursor cursor = database.retrieveData("SELECT COUNT(*) FROM transactions" +
                " WHERE category_id = " + id + " AND user_id = " + userId);
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        return count > 0;
    }

    //tra ve false neu danh muc dang co giao dich (khong xoa de tranh mat lien ket)
    public boolean delete(int id, int userId) {
        if (isUsed(id, userId)) {
            return false;
        }

        //ngan sach rieng cua danh muc nay cung xoa theo
        database.executeSQL("DELETE FROM budgets" +
                " WHERE category_id = " + id + " AND user_id = " + userId);
        database.executeSQL("DELETE FROM categories" +
                " WHERE id = " + id + " AND user_id = " + userId);
        return true;
    }

    public ArrayList<Category> getAll(int userId) {
        return getList("SELECT id, user_id, name, type FROM categories" +
                " WHERE user_id = " + userId +
                " ORDER BY type, name");
    }

    public ArrayList<Category> getByType(int userId, int type) {
        return getList("SELECT id, user_id, name, type FROM categories" +
                " WHERE user_id = " + userId + " AND type = " + type +
                " ORDER BY name");
    }

    //tra ve null neu khong tim thay
    public Category getById(int id, int userId) {
        ArrayList<Category> list = getList("SELECT id, user_id, name, type FROM categories" +
                " WHERE id = " + id + " AND user_id = " + userId);
        return list.isEmpty() ? null : list.get(0);
    }

    //duyet cursor va chuyen thanh danh sach doi tuong
    private ArrayList<Category> getList(String sql) {
        ArrayList<Category> list = new ArrayList<>();
        Cursor rs = database.retrieveData(sql);
        while (rs.moveToNext()) {
            list.add(new Category(
                    rs.getInt(0),
                    rs.getInt(1),
                    rs.getString(2),
                    rs.getInt(3)));
        }
        rs.close();
        return list;
    }
}
