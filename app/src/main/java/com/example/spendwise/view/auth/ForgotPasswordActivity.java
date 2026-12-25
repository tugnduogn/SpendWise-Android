package com.example.spendwise.view.auth;

import android.database.Cursor;
import android.database.DatabaseUtils;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.spendwise.R;
import com.example.spendwise.model.Database;
import com.example.spendwise.util.AccountUtils;
import com.example.spendwise.util.PasswordUtils;

import java.util.Locale;

public class ForgotPasswordActivity extends AppCompatActivity {
    Database database;
    EditText edtEmail, edtName, edtPassword, edtConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        //ket noi CSDL
        createDatabase();

        edtEmail = findViewById(R.id.edtEmail);
        edtName = findViewById(R.id.edtName);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirm = findViewById(R.id.edtConfirm);

        findViewById(R.id.imgBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        //an / hien hai o mat khau
        findViewById(R.id.imgEye).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                boolean hidden = edtPassword.getTransformationMethod() instanceof PasswordTransformationMethod;
                for (EditText editText : new EditText[]{edtPassword, edtConfirm}) {
                    editText.setTransformationMethod(hidden
                            ? HideReturnsTransformationMethod.getInstance()
                            : PasswordTransformationMethod.getInstance());
                    editText.setSelection(editText.length());
                }
            }
        });

        findViewById(R.id.btnSave).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                datLaiMatKhau();
            }
        });
    }

    private void createDatabase() {
        database = new Database(this, "spendwise.sqlite", null, 1);
    }

    private void datLaiMatKhau() {
        String email = edtEmail.getText().toString().trim().toLowerCase(Locale.ROOT);
        String name = edtName.getText().toString();
        String password = edtPassword.getText().toString();

        //validate du lieu
        if (email.equals("")) {
            baoLoi(edtEmail, "Bạn cần nhập Gmail !");
            return;
        }
        if (name.trim().equals("")) {
            baoLoi(edtName, "Bạn cần nhập họ và tên !");
            return;
        }
        String error = AccountUtils.kiemTraMatKhauDatLai(password, edtConfirm.getText().toString());
        if (error != null) {
            baoLoi(password.length() < 8 ? edtPassword : edtConfirm, error);
            return;
        }

        int userId = timTaiKhoan(email, name);
        if (userId == 0) {
            //bao chung mot cau, khong cho biet Gmail co ton tai hay khong
            baoLoi(edtEmail, "Gmail hoặc họ tên không đúng !");
            return;
        }

        database.executeSQL("update users set password_hash = '" + PasswordUtils.hash(password) +
                "' where id = " + userId);
        Toast.makeText(getApplicationContext(), "Đặt lại mật khẩu thành công !", Toast.LENGTH_SHORT).show();
        finish();
    }

    //tra ve id neu dung ca Gmail va ho ten, 0 neu khong
    private int timTaiKhoan(String email, String name) {
        Cursor rs = database.retrieveData("select id, full_name from users where email = " +
                DatabaseUtils.sqlEscapeString(email));
        int id = 0;
        if (rs.moveToNext() && AccountUtils.cungHoTen(rs.getString(1), name)) {
            id = rs.getInt(0);
        }
        rs.close();
        return id;
    }

    private void baoLoi(EditText editText, String message) {
        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
        editText.requestFocus();
    }
}
