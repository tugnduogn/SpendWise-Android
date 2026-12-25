package com.example.spendwise.view.auth;

import android.database.Cursor;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.spendwise.R;
import com.example.spendwise.model.Database;
import com.example.spendwise.util.PasswordUtils;
import com.example.spendwise.util.SessionManager;

public class ChangePasswordActivity extends AppCompatActivity {
    Database database;
    EditText edtOldPassword, edtNewPassword, edtConfirm;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        //ket noi CSDL
        createDatabase();
        userId = SessionManager.getUserId(this);

        edtOldPassword = findViewById(R.id.edtOldPassword);
        edtNewPassword = findViewById(R.id.edtNewPassword);
        edtConfirm = findViewById(R.id.edtConfirm);
        ImageView imgEye = findViewById(R.id.imgEye);
        ImageView imgBack = findViewById(R.id.imgBack);
        Button btnSave = findViewById(R.id.btnSave);

        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        //an / hien ca ba o mat khau
        imgEye.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                boolean hidden = edtOldPassword.getTransformationMethod() instanceof PasswordTransformationMethod;
                for (EditText editText : new EditText[]{edtOldPassword, edtNewPassword, edtConfirm}) {
                    editText.setTransformationMethod(hidden
                            ? HideReturnsTransformationMethod.getInstance()
                            : PasswordTransformationMethod.getInstance());
                    editText.setSelection(editText.length());
                }
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                doiMatKhau();
            }
        });
    }

    private void createDatabase() {
        database = new Database(this, "spendwise.sqlite", null, 1);
    }

    private void doiMatKhau() {
        String oldPassword = edtOldPassword.getText().toString();
        String newPassword = edtNewPassword.getText().toString();
        String error = PasswordUtils.kiemTraMatKhauMoi(oldPassword, newPassword,
                edtConfirm.getText().toString());
        if (error != null) {
            Toast.makeText(getApplicationContext(), error, Toast.LENGTH_SHORT).show();
            EditText[] fields = {edtOldPassword, edtNewPassword, edtConfirm};
            fields[PasswordUtils.oNhapSai(oldPassword, newPassword,
                    edtConfirm.getText().toString())].requestFocus();
            return;
        }
        if (!dungMatKhauCu(oldPassword)) {
            Toast.makeText(getApplicationContext(), "Mật khẩu cũ không đúng !", Toast.LENGTH_SHORT).show();
            edtOldPassword.requestFocus();
            return;
        }

        database.executeSQL("update users set password_hash = '" + PasswordUtils.hash(newPassword) +
                "' where id = " + userId);
        Toast.makeText(getApplicationContext(), "Đổi mật khẩu thành công !", Toast.LENGTH_SHORT).show();
        finish();
    }

    private boolean dungMatKhauCu(String password) {
        Cursor rs = database.retrieveData("select id from users where id = " + userId +
                " and password_hash = '" + PasswordUtils.hash(password) + "'");
        boolean found = rs.moveToNext();
        rs.close();
        return found;
    }
}
