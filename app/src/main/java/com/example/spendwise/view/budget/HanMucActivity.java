package com.example.spendwise.view.budget;

import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.spendwise.R;
import com.example.spendwise.model.Database;
import com.example.spendwise.util.MoneyFormat;
import com.example.spendwise.util.Period;
import com.example.spendwise.util.SessionManager;

//man nhap so tien, dung chung cho ngan sach thang va han muc danh muc
public class HanMucActivity extends AppCompatActivity {
    Database database;
    int userId;
    Period period;
    TextView lblError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_han_muc);
        userId = SessionManager.getUserId(this);
        period = new Period(Period.MONTH, getIntent().getLongExtra("time", System.currentTimeMillis()));
        createDatabase();

        int categoryId = getIntent().getIntExtra("categoryId", 0);
        long oldAmount = getIntent().getLongExtra("amount", 0);

        TextView lblTitle = findViewById(R.id.lblTitle);
        EditText txtAmount = findViewById(R.id.txtAmount);
        lblError = findViewById(R.id.lblError);
        Button btnHuy = findViewById(R.id.btnHuy);
        Button btnLuu = findViewById(R.id.btnLuu);

        lblTitle.setText(categoryId == 0 ? "Ngân sách " + period.getLabel().toLowerCase()
                : "Hạn mức " + getIntent().getStringExtra("name"));
        MoneyFormat.addSeparator(txtAmount);
        if (oldAmount > 0) {
            txtAmount.setText(MoneyFormat.number(oldAmount));
            txtAmount.setSelection(txtAmount.length());
        }
        //sua so tien thi an thong bao loi
        txtAmount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                lblError.setVisibility(View.GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnHuy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        btnLuu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                long amount = MoneyFormat.parse(txtAmount.getText().toString());
                boolean saved = categoryId == 0 ? luuNganSachThang(amount)
                        : luuHanMuc(categoryId, oldAmount, amount);
                if (saved) {
                    Toast.makeText(getApplicationContext(), "Đã lưu !",
                        Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        });
    }

    private void createDatabase() {
        database = new Database(this, "spendwise.sqlite", null, 1);
        database.createTables();
    }

    //ngan sach thang khong duoc nho hon tong han muc da chia
    private boolean luuNganSachThang(long amount) {
        long assigned = tongHanMuc();
        if (amount == 0) {
            baoLoi("Bạn cần nhập số tiền lớn hơn 0.");
            return false;
        }
        if (amount < assigned) {
            baoLoi("Đã chia cho danh mục " + MoneyFormat.format(assigned) + ". Đặt tối thiểu bằng số này.");
            return false;
        }
        //moi thang chi co 1 dong nen dung insert or replace
        database.executeSQL("insert or replace into budget_month(user_id, amount_limit, month, year)" +
                " values(" + userId + ", " + amount + ", " + period.getMonth() + ", " +
                period.getYear() + ")");
        return true;
    }

    private boolean luuHanMuc(int categoryId, long oldLimit, long amount) {
        //phan con lai co the dat cho danh muc nay
        long max = nganSachThang() - tongHanMuc() + oldLimit;
        if (amount > max) {
            baoLoi("Vượt ngân sách tháng. Đặt tối đa " + MoneyFormat.format(Math.max(max, 0)) + ".");
            return false;
        }
        //de trong hoac 0 la bo han muc
        if (amount == 0) {
            database.executeSQL("delete from budgets where category_id = " + categoryId +
                    " and month = " + period.getMonth() + " and year = " + period.getYear());
        } else {
            database.executeSQL("insert or replace into budgets(user_id, category_id, amount_limit," +
                    " month, year) values(" + userId + ", " + categoryId + ", " + amount + ", " +
                    period.getMonth() + ", " + period.getYear() + ")");
        }
        return true;
    }

    private long nganSachThang() {
        return laySo("select amount_limit from budget_month where user_id = " + userId +
                " and month = " + period.getMonth() + " and year = " + period.getYear());
    }

    //tong han muc da chia cho cac danh muc
    private long tongHanMuc() {
        return laySo("select ifnull(sum(amount_limit), 0) from budgets where user_id = " + userId +
                " and month = " + period.getMonth() + " and year = " + period.getYear());
    }

    //lay so o cot dau tien, khong co dong nao thi tra ve 0
    private long laySo(String sql) {
        Cursor rs = database.retrieveData(sql);
        long value = rs.moveToNext() ? rs.getLong(0) : 0;
        rs.close();
        return value;
    }

    private void baoLoi(String message) {
        lblError.setText(message);
        lblError.setVisibility(View.VISIBLE);
    }
}
