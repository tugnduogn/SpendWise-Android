package com.example.spendwise.view.budget;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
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
                moManNhapTien(0, "", nganSachThang());
            }
        });
    }

    //nap lai khi quay ve tu man nhap so tien
    @Override
    protected void onResume() {
        super.onResume();
        hienThiDanhSach();
    }

    //public de Adapter goi duoc
    public void moManHanMuc(int categoryId, String name, long oldLimit) {
        if (nganSachThang() == 0) {
            Toast.makeText(getApplicationContext(), "Bạn cần đặt ngân sách cả tháng trước !",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        moManNhapTien(categoryId, name, oldLimit);
    }

    //categoryId = 0 la dat ngan sach ca thang
    private void moManNhapTien(int categoryId, String name, long amount) {
        Intent it = new Intent(this, HanMucActivity.class);
        it.putExtra("categoryId", categoryId);
        it.putExtra("name", name);
        it.putExtra("amount", amount);
        it.putExtra("time", period.getTime());
        startActivity(it);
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
        lblMonthSpent.setText("Đã chi " + MoneyFormat.format(spent));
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
}
