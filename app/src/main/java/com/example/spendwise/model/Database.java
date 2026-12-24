package com.example.spendwise.model;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

//class dung de tao va ket noi den CSDL
public class Database extends SQLiteOpenHelper {

    public Database(@Nullable Context context, @Nullable String name,
                    @Nullable SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version);
    }

    //bat kiem tra khoa ngoai (SQLite mac dinh tat)
    @Override
    public void onConfigure(SQLiteDatabase sqLiteDatabase) {
        sqLiteDatabase.setForeignKeyConstraintsEnabled(true);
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

    //Android chi goi 1 lan, khi file CSDL duoc tao lan dau
    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        //tai khoan nguoi dung
        sqLiteDatabase.execSQL("CREATE TABLE users(id integer primary key autoincrement," +
                "email varchar(200) unique, full_name varchar(200), password_hash varchar(64))");
        //danh muc (type: 0 = chi, 1 = thu)
        sqLiteDatabase.execSQL("CREATE TABLE categories(id integer primary key autoincrement," +
                "user_id int, name varchar(200), type int, " +
                "foreign key(user_id) references users(id))");
        //giao dich thu chi
        sqLiteDatabase.execSQL("CREATE TABLE transactions(id integer primary key autoincrement," +
                "user_id int, category_id int, amount integer, type int, note varchar(500), date integer, " +
                "foreign key(user_id) references users(id), " +
                "foreign key(category_id) references categories(id))");
        //ngan sach tong cua ca thang
        sqLiteDatabase.execSQL("CREATE TABLE budget_month(id integer primary key autoincrement," +
                "user_id int, amount_limit integer, month int, year int," +
                "unique (user_id, month, year), " +
                "foreign key(user_id) references users(id))");
        //han muc tung danh muc trong thang
        sqLiteDatabase.execSQL("CREATE TABLE budgets(id integer primary key autoincrement," +
                "user_id int, category_id int, amount_limit integer, month int, year int," +
                "unique (user_id, category_id, month, year), " +
                "foreign key(user_id) references users(id), " +
                "foreign key(category_id) references categories(id))");
    }
}
