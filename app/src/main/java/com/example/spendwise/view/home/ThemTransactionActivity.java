package com.example.spendwise.view.home;

import android.database.DatabaseUtils;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import com.example.spendwise.R;
import com.example.spendwise.util.MoneyFormat;

public class ThemTransactionActivity extends TransactionFormActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_them_transaction);
        khoiTaoForm();

        Button btnThem = findViewById(R.id.btnThem);
        btnThem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //validate du lieu
                long amount = MoneyFormat.parse(txtAmount.getText().toString());
                if (amount == 0) {
                    Toast.makeText(getApplicationContext(), "Bạn cần nhập số tiền lớn hơn 0 !",
                        Toast.LENGTH_SHORT).show();
                    txtAmount.requestFocus();
                    return;
                }
                int categoryId = layDanhMucDaChon();
                if (categoryId == 0) {
                    Toast.makeText(getApplicationContext(), "Chưa có danh mục loại này, hãy thêm danh mục trước !",
                        Toast.LENGTH_SHORT).show();
                    return;
                }
                String note = txtNote.getText().toString().trim();

                //them giao dich moi vao CSDL
                database.executeSQL("insert into transactions(user_id, category_id, amount, type, note, date)" +
                        " values(" + userId + ", " + categoryId + ", " + amount + ", " + loaiDangChon() + ", " +
                        DatabaseUtils.sqlEscapeString(note) + ", " + calendar.getTimeInMillis() + ")");
                Toast.makeText(getApplicationContext(), "Thêm giao dịch thành công !",
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}
