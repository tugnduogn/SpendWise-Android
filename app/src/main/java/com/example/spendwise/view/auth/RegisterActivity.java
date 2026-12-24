package com.example.spendwise.view.auth;

import android.content.Intent;
import android.database.Cursor;
import android.database.DatabaseUtils;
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
import com.example.spendwise.model.Database;
import com.example.spendwise.util.PasswordUtils;
import com.example.spendwise.util.SessionManager;
import com.example.spendwise.view.home.MainActivity;

import java.util.Locale;

public class RegisterActivity extends AppCompatActivity {
    Database database;
    EditText edtName, edtEmail, edtPassword, edtConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        //tao CSDL va tao bang
        createDatabase();

        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirm = findViewById(R.id.edtConfirm);
        ImageView imgEye = findViewById(R.id.imgEye);
        ImageView imgBack = findViewById(R.id.imgBack);
        TextView tvLogin = findViewById(R.id.tvLogin);
        Button btnRegister = findViewById(R.id.btnRegister);

        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        tvLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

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

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dangKy();
            }
        });
    }

    private void createDatabase() {
        database = new Database(this, "spendwise.sqlite", null, 1);
        database.createTables();
    }

    private void dangKy() {
        String name = edtName.getText().toString().trim();
        String email = edtEmail.getText().toString().trim().toLowerCase(Locale.ROOT);
        String password = edtPassword.getText().toString();

        //validate du lieu
        if (name.equals("")) {
            baoLoi(edtName, "Bạn cần nhập họ và tên !");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            baoLoi(edtEmail, "Gmail không hợp lệ !");
            return;
        }
        if (password.length() < 8) {
            baoLoi(edtPassword, "Mật khẩu tối thiểu 8 ký tự !");
            return;
        }
        if (!password.equals(edtConfirm.getText().toString())) {
            baoLoi(edtConfirm, "Mật khẩu nhập lại không khớp !");
            return;
        }
        if (timNguoiDung(email) != 0) {
            baoLoi(edtEmail, "Gmail này đã được đăng ký !");
            return;
        }

        //them tai khoan moi vao CSDL
        database.executeSQL("insert into users(email, full_name, password_hash) values(" +
                DatabaseUtils.sqlEscapeString(email) + ", " +
                DatabaseUtils.sqlEscapeString(name) + ", '" + PasswordUtils.hash(password) + "')");
        int userId = timNguoiDung(email);
        themDanhMucMacDinh(userId);
        Toast.makeText(getApplicationContext(), "Đăng ký thành công !", Toast.LENGTH_SHORT).show();

        SessionManager.login(this, userId);
        Intent it = new Intent(this, MainActivity.class);
        it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(it);
    }

    //tai khoan moi co san mot so danh muc de dung ngay
    private void themDanhMucMacDinh(int userId) {
        String[] expense = {"Ăn uống", "Di chuyển", "Mua sắm", "Hóa đơn", "Giải trí"};
        String[] income = {"Lương", "Làm thêm", "Được cho"};
        for (String name : expense) {
            database.executeSQL("insert into categories(user_id, name, type) values(" + userId + ", '" + name + "', 0)");
        }
        for (String name : income) {
            database.executeSQL("insert into categories(user_id, name, type) values(" + userId + ", '" + name + "', 1)");
        }
    }

    //tra ve id cua tai khoan dung email nay, 0 neu chua co
    private int timNguoiDung(String email) {
        Cursor rs = database.retrieveData("select id from users where email = " +
                DatabaseUtils.sqlEscapeString(email));
        int id = 0;
        if (rs.moveToNext()) {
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
