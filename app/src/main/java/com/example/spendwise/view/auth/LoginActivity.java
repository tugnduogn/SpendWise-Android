package com.example.spendwise.view.auth;

import android.content.Intent;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.spendwise.R;
import com.example.spendwise.model.Database;
import com.example.spendwise.util.PasswordUtils;
import com.example.spendwise.util.SessionManager;
import com.example.spendwise.view.home.MainActivity;

import java.util.Locale;

public class LoginActivity extends AppCompatActivity {
    Database database;
    EditText edtEmail, edtPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        //ket noi CSDL
        createDatabase();

        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        ImageView imgEye = findViewById(R.id.imgEye);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvRegister = findViewById(R.id.tvRegister);

        //an / hien mat khau
        imgEye.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                boolean hidden = edtPassword.getTransformationMethod() instanceof PasswordTransformationMethod;
                edtPassword.setTransformationMethod(hidden
                        ? HideReturnsTransformationMethod.getInstance()
                        : PasswordTransformationMethod.getInstance());
                edtPassword.setSelection(edtPassword.length());
            }
        });

        findViewById(R.id.tvForgot).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent it = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
                startActivity(it);
            }
        });

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dangNhap();
            }
        });

        tvRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent it = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(it);
            }
        });
    }

    private void createDatabase() {
        database = new Database(this, "spendwise.sqlite", null, 1);
    }

    private void dangNhap() {
        String email = edtEmail.getText().toString().trim().toLowerCase(Locale.ROOT);
        String password = edtPassword.getText().toString();
        if (email.equals("") || password.equals("")) {
            Toast.makeText(getApplicationContext(), "Bạn cần nhập Gmail và mật khẩu !",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Cursor rs = database.retrieveData("select id from users where email = " +
                DatabaseUtils.sqlEscapeString(email) +
                " and password_hash = '" + PasswordUtils.hash(password) + "'");
        int userId = 0;
        if (rs.moveToNext()) {
            userId = rs.getInt(0);
        }
        rs.close();

        if (userId == 0) {
            Toast.makeText(getApplicationContext(), "Sai Gmail hoặc mật khẩu !", Toast.LENGTH_SHORT).show();
            return;
        }
        SessionManager.login(this, userId);
        //xoa het man hinh cu de bam Back khong quay lai dang nhap
        Intent it = new Intent(this, MainActivity.class);
        it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(it);
    }
}
