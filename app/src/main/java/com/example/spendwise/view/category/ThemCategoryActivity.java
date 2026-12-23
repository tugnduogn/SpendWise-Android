package com.example.spendwise.view.category;

import android.database.Cursor;
import android.database.DatabaseUtils;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.spendwise.R;
import com.example.spendwise.model.Database;
import com.example.spendwise.util.SessionManager;

public class ThemCategoryActivity extends AppCompatActivity {
    Database database;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_them_category);
        userId = SessionManager.getUserId(this);
        createDatabase();

        EditText txtName = findViewById(R.id.txtName);
        Button btnThem = findViewById(R.id.btnThem);
        Button btnHuy = findViewById(R.id.btnHuy);
        //loai danh muc dang chon o man Danh muc
        int type = getIntent().getIntExtra("type", 0);

        btnThem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String name = txtName.getText().toString().trim();
                if (!hopLe(txtName, name, type, 0)) {
                    return;
                }
                database.executeSQL("insert into categories(user_id, name, type) values(" +
                        userId + ", " + DatabaseUtils.sqlEscapeString(name) + ", " + type + ")");
                Toast.makeText(getApplicationContext(), "Thêm danh mục thành công !",
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        btnHuy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    private void createDatabase() {
        database = new Database(this, "spendwise.sqlite", null, 1);
        database.createTables();
    }

    //ten khong duoc trong va khong trung voi danh muc khac cung loai
    private boolean hopLe(EditText txtName, String name, int type, int id) {
        if (name.equals("")) {
            Toast.makeText(getApplicationContext(), "Bạn cần nhập tên danh mục !",
                    Toast.LENGTH_SHORT).show();
            txtName.requestFocus();
            return false;
        }
        Cursor rs = database.retrieveData("select id, name from categories" +
                " where user_id = " + userId + " and type = " + type);
        boolean trung = false;
        while (rs.moveToNext()) {
            if (rs.getInt(0) != id && rs.getString(1).equalsIgnoreCase(name)) {
                trung = true;
            }
        }
        rs.close();
        if (trung) {
            Toast.makeText(getApplicationContext(), "Danh mục này đã có !",
                    Toast.LENGTH_SHORT).show();
            txtName.requestFocus();
        }
        return !trung;
    }
}
