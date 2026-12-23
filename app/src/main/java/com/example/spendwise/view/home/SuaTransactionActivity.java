package com.example.spendwise.view.home;

import android.content.DialogInterface;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.example.spendwise.R;
import com.example.spendwise.entity.Category;
import com.example.spendwise.util.MoneyFormat;

public class SuaTransactionActivity extends TransactionFormActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sua_transaction);

        //lay thong tin giao dich duoc chon tu Intent
        int id = getIntent().getIntExtra("id", 0);
        int oldCategoryId = getIntent().getIntExtra("categoryId", 0);
        long value = getIntent().getLongExtra("amount", 0);
        int oldType = getIntent().getIntExtra("type", Category.TYPE_EXPENSE);
        String oldNote = getIntent().getStringExtra("note");
        calendar.setTimeInMillis(getIntent().getLongExtra("date", System.currentTimeMillis()));
        khoiTaoForm();

        //hien thi thong tin ban ghi duoc chon
        radType.check(oldType == Category.TYPE_INCOME ? R.id.radIncome : R.id.radExpense);
        txtAmount.setText(MoneyFormat.number(value));
        txtAmount.setSelection(txtAmount.length());
        txtNote.setText(oldNote);
        spnCategory.setSelection(categoryAdapter.getPosition(oldCategoryId));

        Button btnSua = findViewById(R.id.btnSua);
        Button btnXoa = findViewById(R.id.btnXoa);
        btnSua.setOnClickListener(new View.OnClickListener() {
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

                //thuc thi cau lenh update
                database.executeSQL("update transactions set category_id = " + categoryId +
                        ", amount = " + amount + ", type = " + loaiDangChon() +
                        ", note = " + DatabaseUtils.sqlEscapeString(note) +
                        ", date = " + calendar.getTimeInMillis() + " where id = " + id);
                Toast.makeText(getApplicationContext(), "Cập nhật giao dịch thành công !",
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        btnXoa.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String name = oldNote.equals("") ? layTenDanhMuc(oldCategoryId) : oldNote;
                displayDialogXoa(id, name);
            }
        });
    }

    private String layTenDanhMuc(int categoryId) {
        Cursor rs = database.retrieveData("select name from categories where id = " + categoryId);
        String name = "";
        if (rs.moveToNext()) {
            name = rs.getString(0);
        }
        rs.close();
        return name;
    }

    //hoi truoc khi xoa giao dich
    private void displayDialogXoa(int id, String name) {
        AlertDialog.Builder dlgXoa = new AlertDialog.Builder(this);
        dlgXoa.setMessage("Bạn có thực sự muốn xóa giao dịch " + name + " ?");
        dlgXoa.setPositiveButton("Có", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                //thuc thi cau lenh delete
                database.executeSQL("delete from transactions where id = " + id);
                Toast.makeText(getApplicationContext(), "Xóa giao dịch thành công !",
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        });
        dlgXoa.setNegativeButton("Không", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
            }
        });
        dlgXoa.show();
    }
}
