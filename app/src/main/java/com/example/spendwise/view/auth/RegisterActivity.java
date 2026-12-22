package com.example.spendwise.view.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.spendwise.R;
import com.example.spendwise.model.UserModel;
import com.example.spendwise.util.SessionManager;
import com.example.spendwise.view.home.MainActivity;

public class RegisterActivity extends AppCompatActivity {

    UserModel userModel;
    EditText edtName, edtEmail, edtPassword, edtConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        userModel = new UserModel(this);

        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirm = findViewById(R.id.edtConfirm);
        ImageView imgEye = findViewById(R.id.imgEye);
        ImageView imgBack = findViewById(R.id.imgBack);
        TextView tvLogin = findViewById(R.id.tvLogin);
        Button btnRegister = findViewById(R.id.btnRegister);

        View.OnClickListener quayLai = new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        };
        imgBack.setOnClickListener(quayLai);
        tvLogin.setOnClickListener(quayLai);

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

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dangKy();
            }
        });
    }

    private void dangKy() {
        String name = edtName.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString();

        if (name.isEmpty()) {
            baoLoi(edtName, "Bạn cần nhập họ và tên !");
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            baoLoi(edtEmail, "Gmail không hợp lệ !");
        } else if (password.length() < 8) {
            baoLoi(edtPassword, "Mật khẩu tối thiểu 8 ký tự !");
        } else if (!password.equals(edtConfirm.getText().toString())) {
            baoLoi(edtConfirm, "Mật khẩu nhập lại không khớp !");
        } else if (!userModel.register(email, password, name)) {
            baoLoi(edtEmail, "Gmail này đã được đăng ký !");
        } else {
            thongBao("Đăng ký thành công !");
            SessionManager.login(this, userModel.getByEmail(email).getId());
            Intent it = new Intent(this, MainActivity.class);
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(it);
        }
    }

    private void baoLoi(EditText editText, String message) {
        thongBao(message);
        editText.requestFocus();
    }

    private void thongBao(String message) {
        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
    }
}
