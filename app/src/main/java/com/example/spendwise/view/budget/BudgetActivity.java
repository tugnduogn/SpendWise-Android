package com.example.spendwise.view.budget;

import android.app.Dialog;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.spendwise.R;
import com.example.spendwise.entity.BudgetMonth;
import com.example.spendwise.entity.Budget_categories;
import com.example.spendwise.entity.CategorySpending;
import com.example.spendwise.model.Database;
import com.example.spendwise.util.MoneyFormat;
import com.example.spendwise.util.Period;
import com.example.spendwise.util.SessionManager;
import com.example.spendwise.view.adapter.BudgetAdapter;

import java.util.ArrayList;

public class BudgetActivity extends AppCompatActivity {
    ListView lstBudget;
    ArrayList<CategorySpending> listBudget;
    BudgetAdapter adapter;
    Database database;
    int userId;
    Period period;

    TextView lblPeriod, lblMonthLimit, lblMonthSpent, lblRemain;
    ProgressBar prgMonth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);
        userId = SessionManager.getUserId(this);
        period = new Period(Period.MONTH, getIntent().getLongExtra("time", System.currentTimeMillis()));

        lstBudget = findViewById(R.id.lstBudget);
        //phan dau trang cuon cung danh sach
        View header = getLayoutInflater().inflate(R.layout.header_budget, lstBudget, false);
        lstBudget.addHeaderView(header, null, false);
        lblPeriod = header.findViewById(R.id.lblPeriod);
        lblMonthLimit = header.findViewById(R.id.lblMonthLimit);
        lblMonthSpent = header.findViewById(R.id.lblMonthSpent);
        lblRemain = header.findViewById(R.id.lblRemain);
        prgMonth = header.findViewById(R.id.prgMonth);

        listBudget = new ArrayList<>();
        adapter = new BudgetAdapter(this, R.layout.layout_budget_chitiet, listBudget);
        //do du lieu len ListView
        lstBudget.setAdapter(adapter);

        //tao CSDL va tao bang
        createDatabase();
        hienThiDanhSach();

        findViewById(R.id.imgBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        header.findViewById(R.id.imgPrev).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                period.move(-1);
                hienThiDanhSach();
            }
        });

        header.findViewById(R.id.imgNext).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                period.move(1);
                hienThiDanhSach();
            }
        });

        header.findViewById(R.id.imgEditMonth).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                displayDialogNganSachThang();
            }
        });
    }

    private void createDatabase() {
        database = new Database(this, "spendwise.sqlite", null, 1);
        database.createTables();
    }

    //method chuyen dung de refresh lai du lieu cua ListView
    private void hienThiDanhSach() {
        //so da chi cua tung danh muc chi, danh muc chua chi gi thi bang 0
        Cursor rs = database.retrieveData("select c.id, c.name, ifnull(sum(t.amount), 0) from categories c" +
                " left join transactions t on t.category_id = c.id and t.type = 0" +
                " and t.date between " + period.getFrom() + " and " + period.getTo() +
                " where c.user_id = " + userId + " and c.type = 0" +
                " group by c.id, c.name order by c.id");
        listBudget.clear();
        long spent = 0;
        while (rs.moveToNext()) {
            CategorySpending item = new CategorySpending(rs.getInt(0), rs.getString(1), rs.getLong(2), 0);
            listBudget.add(item);
            spent += item.getSpent();
        }
        rs.close();

        //gan han muc cho tung danh muc
        Cursor rsBudget = database.retrieveData("select id, user_id, category_id, amount_limit, month, year" +
                " from budgets where user_id = " + userId +
                " and month = " + period.getMonth() + " and year = " + period.getYear());
        while (rsBudget.moveToNext()) {
            Budget_categories budget = new Budget_categories(rsBudget.getInt(0), rsBudget.getInt(1),
                    rsBudget.getInt(2), rsBudget.getLong(3), rsBudget.getInt(4), rsBudget.getInt(5));
            for (CategorySpending item : listBudget) {
                if (item.getCategoryId() == budget.getCategoryId()) {
                    item.setAmountLimit(budget.getAmountLimit());
                }
            }
        }
        rsBudget.close();
        adapter.notifyDataSetChanged();

        long limit = nganSachThang();
        int percent = limit > 0 ? (int) Math.round(spent * 100.0 / limit) : 0;
        lblPeriod.setText(period.getLabel());
        lblMonthLimit.setText(limit > 0 ? MoneyFormat.format(limit) : "Chưa đặt");
        lblMonthSpent.setText("Đã chi " + MoneyFormat.format(spent) + (limit > 0 ? " (" + percent + "%)" : ""));
        lblRemain.setText(MoneyFormat.format(Math.max(limit - tongHanMuc(), 0)));
        prgMonth.setProgressTintList(ColorStateList.valueOf(
                getColor(limit > 0 && spent > limit ? R.color.sw_danger : R.color.sw_income)));
        prgMonth.setProgress(Math.min(percent, 100));
    }

    //0 neu thang dang xem chua dat ngan sach
    private long nganSachThang() {
        Cursor rs = database.retrieveData("select id, user_id, amount_limit, month, year from budget_month" +
                " where user_id = " + userId +
                " and month = " + period.getMonth() + " and year = " + period.getYear());
        long limit = 0;
        if (rs.moveToNext()) {
            BudgetMonth budget = new BudgetMonth(rs.getInt(0), rs.getInt(1), rs.getLong(2),
                    rs.getInt(3), rs.getInt(4));
            limit = budget.getAmountLimit();
        }
        rs.close();
        return limit;
    }

    //tong han muc da chia cho cac danh muc
    private long tongHanMuc() {
        Cursor rs = database.retrieveData("select ifnull(sum(amount_limit), 0) from budgets" +
                " where user_id = " + userId +
                " and month = " + period.getMonth() + " and year = " + period.getYear());
        rs.moveToNext();
        long total = rs.getLong(0);
        rs.close();
        return total;
    }

    //ngan sach thang khong duoc nho hon tong han muc da chia
    private void displayDialogNganSachThang() {
        long assigned = tongHanMuc();
        Dialog dialog = taoDialog("Ngân sách " + period.getLabel().toLowerCase(), nganSachThang());
        EditText txtAmount = dialog.findViewById(R.id.txtAmount);

        dialog.findViewById(R.id.btnLuu).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                long amount = MoneyFormat.parse(txtAmount.getText().toString());
                if (amount == 0) {
                    baoLoi(dialog, "Bạn cần nhập số tiền lớn hơn 0.");
                    return;
                }
                if (amount < assigned) {
                    baoLoi(dialog, "Đã chia cho danh mục " + MoneyFormat.format(assigned)
                            + ". Đặt tối thiểu bằng số này.");
                    return;
                }
                //moi thang chi co 1 dong nen dung insert or replace
                database.executeSQL("insert or replace into budget_month(user_id, amount_limit, month, year)" +
                        " values(" + userId + ", " + amount + ", " + period.getMonth() + ", " +
                        period.getYear() + ")");
                Toast.makeText(getApplicationContext(), "Đã lưu !", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                hienThiDanhSach();
            }
        });
    }

    //public de Adapter goi duoc
    public void displayDialogHanMuc(int categoryId, String name, long oldLimit) {
        long monthLimit = nganSachThang();
        if (monthLimit == 0) {
            Toast.makeText(getApplicationContext(), "Bạn cần đặt ngân sách cả tháng trước !",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        //phan con lai co the dat cho danh muc nay
        long max = monthLimit - tongHanMuc() + oldLimit;

        Dialog dialog = taoDialog("Hạn mức " + name, oldLimit);
        EditText txtAmount = dialog.findViewById(R.id.txtAmount);

        dialog.findViewById(R.id.btnLuu).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                long amount = MoneyFormat.parse(txtAmount.getText().toString());
                if (amount > max) {
                    baoLoi(dialog, "Vượt ngân sách tháng. Đặt tối đa " + MoneyFormat.format(Math.max(max, 0)) + ".");
                    return;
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
                Toast.makeText(getApplicationContext(), "Đã lưu !", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                hienThiDanhSach();
            }
        });
    }

    //hop thoai nhap so tien, dung chung cho ngan sach thang va han muc danh muc
    private Dialog taoDialog(String title, long amount) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_han_muc);

        TextView lblTitle = dialog.findViewById(R.id.lblTitle);
        EditText txtAmount = dialog.findViewById(R.id.txtAmount);
        TextView lblError = dialog.findViewById(R.id.lblError);
        Button btnHuy = dialog.findViewById(R.id.btnHuy);

        lblTitle.setText(title);
        MoneyFormat.addSeparator(txtAmount);
        if (amount > 0) {
            txtAmount.setText(MoneyFormat.number(amount));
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
                dialog.dismiss();
            }
        });
        dialog.show();
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        return dialog;
    }

    private void baoLoi(Dialog dialog, String message) {
        TextView lblError = dialog.findViewById(R.id.lblError);
        lblError.setText(message);
        lblError.setVisibility(View.VISIBLE);
    }
}
