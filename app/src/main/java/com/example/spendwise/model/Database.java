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
    //tao 4 bang cua app neu chua co
    public void createTables() {
        executeSQL("CREATE TABLE IF NOT EXISTS categories(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "name TEXT NOT NULL," +
                "type INTEGER NOT NULL)");

        executeSQL("CREATE TABLE IF NOT EXISTS transactions(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "category_id INTEGER NOT NULL," +
                "amount INTEGER NOT NULL," +
                "type INTEGER NOT NULL," +
                "note TEXT," +
                "date INTEGER NOT NULL)");

    }
}
