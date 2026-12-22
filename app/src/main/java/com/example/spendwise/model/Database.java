package com.example.spendwise.model;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

//class dung de tao va ket noi den CSDL
public class Database extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "spendwise.sqlite";
    public static final int DATABASE_VERSION = 1;

    public Database(@Nullable Context context, @Nullable String name,
                    @Nullable SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version);
    }

    //bat khoa ngoai (SQLite mac dinh tat)
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
    }

    //method nay cho phep thuc thi cau sql update/delete/insert/create/alter/drop ...
    public void executeSQL(String sql) {
        SQLiteDatabase database = getWritableDatabase();
        database.execSQL(sql);
    }

    //method nay cho phep select du lieu
    public Cursor retrieveData(String sql) {
        SQLiteDatabase database = getReadableDatabase();
        return database.rawQuery(sql, null);
    }

    //tao 5 bang cua app neu chua co
    public void createTables() {
        //tai khoan nguoi dung
        executeSQL("CREATE TABLE IF NOT EXISTS users(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "email TEXT NOT NULL UNIQUE," +
                "full_name TEXT NOT NULL," +
                "password_hash TEXT NOT NULL)");

        //danh muc (type: 0 = chi, 1 = thu)
        executeSQL("CREATE TABLE IF NOT EXISTS categories(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "name TEXT NOT NULL," +
                "type INTEGER NOT NULL," +
                "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)");

        //giao dich thu chi
        executeSQL("CREATE TABLE IF NOT EXISTS transactions(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "category_id INTEGER NOT NULL," +
                "amount INTEGER NOT NULL," +
                "type INTEGER NOT NULL," +
                "note TEXT," +
                "date INTEGER NOT NULL," +
                "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE," +
                "FOREIGN KEY (category_id) REFERENCES categories(id))");

        //ngan sach tong cua ca thang
        executeSQL("CREATE TABLE IF NOT EXISTS budget_month(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "amount_limit INTEGER NOT NULL," +
                "month INTEGER NOT NULL," +
                "year INTEGER NOT NULL," +
                "UNIQUE (user_id, month, year)," +
                "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)");

        //han muc tung danh muc trong thang
        executeSQL("CREATE TABLE IF NOT EXISTS budgets(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "category_id INTEGER NOT NULL," +
                "amount_limit INTEGER NOT NULL," +
                "month INTEGER NOT NULL," +
                "year INTEGER NOT NULL," +
                "UNIQUE (user_id, category_id, month, year)," +
                "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE," +
                "FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE)");
    }
}