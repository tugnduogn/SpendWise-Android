package com.example.spendwise.view.auth;

import android.content.Intent;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.spendwise.R;
import com.example.spendwise.model.Database;
import com.example.spendwise.util.SessionManager;

import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {
    Database database;
    EditText edtName, edtEmail;
    int userId;
    boolean editing;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        //ket noi CSDL
        createDatabase();
        userId = SessionManager.getUserId(this);

        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        //xoay man hinh thi giu noi dung dang go
        if (savedInstanceState == null) {
            hienThiThongTin();
        }

        xuLySuKien();

        if (savedInstanceState != null && savedInstanceState.getBoolean("editing")) {
            choPhepSua();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("editing", editing);
    }

    //mo khoa cac o nhap va doi nut "Sua" thanh nut "Luu"
    private void choPhepSua() {
        editing = true;
        edtName.setEnabled(true);
        edtEmail.setEnabled(true);
        findViewById(R.id.btnEdit).setVisibility(View.GONE);
        findViewById(R.id.btnSave).setVisibility(View.VISIBLE);
    }

    private void createDatabase() {
        database = new Database(this, "spendwise.sqlite", null, 1);
    }

    private void hienThiThongTin() {
        Cursor rs = database.retrieveData("select full_name, email from users where id = " + userId);
        if (rs.moveToNext()) {
            edtName.setText(rs.getString(0));
            edtEmail.setText(rs.getString(1));
        }
        rs.close();
    }

    private void xuLySuKien() {
        findViewById(R.id.imgBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        findViewById(R.id.btnEdit).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                choPhepSua();
                edtName.requestFocus();
                edtName.setSelection(edtName.length());
            }
        });

        findViewById(R.id.btnSave).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                luuThongTin();
            }
        });

        findViewById(R.id.btnChangePassword).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent it = new Intent(ProfileActivity.this, ChangePasswordActivity.class);
                startActivity(it);
            }
        });
    }

    private void luuThongTin() {
        String name = edtName.getText().toString().trim();
        String email = edtEmail.getText().toString().trim().toLowerCase(Locale.ROOT);

        //validate du lieu
        if (name.equals("")) {
            baoLoi(edtName, "Bạn cần nhập họ và tên !");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            baoLoi(edtEmail, "Gmail không hợp lệ !");
            return;
        }
        if (daCoNguoiDung(email)) {
            baoLoi(edtEmail, "Gmail này đã được đăng ký !");
            return;
        }

        database.executeSQL("update users set full_name = " + DatabaseUtils.sqlEscapeString(name) +
                ", email = " + DatabaseUtils.sqlEscapeString(email) + " where id = " + userId);
        Toast.makeText(getApplicationContext(), "Đã lưu thông tin !", Toast.LENGTH_SHORT).show();
        finish();
    }

    //true neu Gmail da thuoc ve tai khoan khac
    private boolean daCoNguoiDung(String email) {
        Cursor rs = database.retrieveData("select id from users where email = " +
                DatabaseUtils.sqlEscapeString(email) + " and id <> " + userId);
        boolean found = rs.moveToNext();
        rs.close();
        return found;
    }

    private void baoLoi(EditText editText, String message) {
        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
        editText.requestFocus();
    }
}
