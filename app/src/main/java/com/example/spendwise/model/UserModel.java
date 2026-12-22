package com.example.spendwise.model;

import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;

import com.example.spendwise.entity.Category;
import com.example.spendwise.entity.User;
import com.example.spendwise.util.PasswordUtils;

import java.util.Locale;

//class dang ky, dang nhap tren bang users
public class UserModel {

    private final Database database;
    private final CategoryModel categoryModel;

    public UserModel(Context context) {
        database = new Database(context, Database.DATABASE_NAME, null, Database.DATABASE_VERSION);
        database.createTables();
        categoryModel = new CategoryModel(context);
    }

    private String clean(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    //tra ve null neu khong tim thay
    private User getUser(String where) {
        Cursor rs = database.retrieveData(
                "SELECT id, email, password_hash, full_name FROM users WHERE " + where);
        User user = null;
        if (rs.moveToNext()) {
            user = new User(rs.getInt(0), rs.getString(1), rs.getString(2), rs.getString(3));
        }
        rs.close();
        return user;
    }

    public User getById(int id) {
        return getUser("id = " + id);
    }

    public User getByEmail(String email) {
        return getUser("email = " + DatabaseUtils.sqlEscapeString(clean(email)));
    }

    //tra ve null neu sai email hoac mat khau
    public User login(String email, String password) {
        return getUser("email = " + DatabaseUtils.sqlEscapeString(clean(email)) +
                " AND password_hash = " + DatabaseUtils.sqlEscapeString(PasswordUtils.hash(password)));
    }

    //tra ve false neu email da duoc dung
    public boolean register(String email, String password, String fullName) {
        if (getByEmail(email) != null) {
            return false;
        }
        database.executeSQL("INSERT INTO users(email, full_name, password_hash) VALUES(" +
                DatabaseUtils.sqlEscapeString(clean(email)) + ", " +
                DatabaseUtils.sqlEscapeString(fullName) + ", " +
                DatabaseUtils.sqlEscapeString(PasswordUtils.hash(password)) + ")");
        themDanhMucMacDinh(getByEmail(email).getId());
        return true;
    }

    //tai khoan moi co san mot so danh muc de dung ngay
    private void themDanhMucMacDinh(int userId) {
        String[] expense = {"Ăn uống", "Di chuyển", "Mua sắm", "Hóa đơn", "Giải trí"};
        String[] income = {"Lương", "Làm thêm", "Được cho"};
        for (String name : expense) {
            categoryModel.insert(new Category(0, userId, name, Category.TYPE_EXPENSE));
        }
        for (String name : income) {
            categoryModel.insert(new Category(0, userId, name, Category.TYPE_INCOME));
        }
    }
}
