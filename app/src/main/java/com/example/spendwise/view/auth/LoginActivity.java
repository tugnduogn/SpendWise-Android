package com.example.spendwise.view.auth;

import android.content.Intent;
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
import com.example.spendwise.entity.User;
import com.example.spendwise.model.DemoData;
import com.example.spendwise.model.UserModel;
import com.example.spendwise.util.SessionManager;
import com.example.spendwise.view.home.MainActivity;

public class LoginActivity extends AppCompatActivity {

    UserModel userModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (SessionManager.getUserId(this) != 0) {
            vaoTrangChu();
            return;
        }
        setContentView(R.layout.activity_login);

        DemoData.create(this);
        userModel = new UserModel(this);

        EditText edtEmail = findViewById(R.id.edtEmail);
        EditText edtPassword = findViewById(R.id.edtPassword);
        ImageView imgEye = findViewById(R.id.imgEye);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvRegister = findViewById(R.id.tvRegister);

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

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String email = edtEmail.getText().toString().trim();
                String password = edtPassword.getText().toString();
                if (email.isEmpty() || password.isEmpty()) {
                    thongBao("Bạn cần nhập Gmail và mật khẩu !");
                    return;
                }
                User user = userModel.login(email, password);
                if (user == null) {
                    thongBao("Sai Gmail hoặc mật khẩu !");
                    return;
                }
                SessionManager.login(LoginActivity.this, user.getId());
                vaoTrangChu();
            }
        });

        tvRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            }
        });
    }

    //xoa het man hinh cu de bam Back khong quay lai dang nhap
    private void vaoTrangChu() {
        Intent it = new Intent(this, MainActivity.class);
        it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(it);
        finish();
    }

    private void thongBao(String message) {
        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
    }
}
