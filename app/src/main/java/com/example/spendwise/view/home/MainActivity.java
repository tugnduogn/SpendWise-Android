package com.example.spendwise.view.home;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.spendwise.R;
import com.example.spendwise.entity.Category;
import com.example.spendwise.entity.Transaction;
import com.example.spendwise.model.Database;
import com.example.spendwise.util.MoneyFormat;
import com.example.spendwise.util.Period;
import com.example.spendwise.util.SessionManager;
import com.example.spendwise.view.adapter.TransactionAdapter;
import com.example.spendwise.view.auth.LoginActivity;
import com.example.spendwise.view.auth.ProfileActivity;
import com.example.spendwise.view.budget.BudgetActivity;
import com.example.spendwise.view.category.CategoryActivity;
import com.example.spendwise.view.report.ReportActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    ListView lstTransaction;
    ArrayList<Transaction> listTransaction;
    TransactionAdapter adapter;
    Database database;
    int userId;
    Period period;

    TextView lblFullName, lblPeriod, lblBalance, lblIncome, lblExpense, lblWarning, lblEmpty;
    ImageView imgNext;
    View layoutWarning, layoutBalance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        lstTransaction = findViewById(R.id.lstTransaction);
        lblFullName = findViewById(R.id.lblFullName);
        lblPeriod = findViewById(R.id.lblPeriod);
        lblBalance = findViewById(R.id.lblBalance);
        layoutBalance = findViewById(R.id.layoutBalance);
        lblIncome = findViewById(R.id.lblIncome);
        lblExpense = findViewById(R.id.lblExpense);
        lblWarning = findViewById(R.id.lblWarning);
        lblEmpty = findViewById(R.id.lblEmpty);
        layoutWarning = findViewById(R.id.layoutWarning);
        imgNext = findViewById(R.id.imgNext);

        //ket noi CSDL
        createDatabase();

        userId = SessionManager.getUserId(this);
        //chua dang nhap thi ve man dang nhap
        if (!hienThiTenNguoiDung()) {
            dangXuat();
            return;
        }

        period = new Period(Period.MONTH, System.currentTimeMillis());
        listTransaction = new ArrayList<>();
        adapter = new TransactionAdapter(this, R.layout.layout_transaction_chitiet, listTransaction);
        //do du lieu len ListView
        lstTransaction.setAdapter(adapter);

        xuLySuKien();
    }

    private void createDatabase() {
        //ket noi database co ten la spendwise voi version = 1
        database = new Database(this, "spendwise.sqlite", null, 1);
    }

    //tra ve false neu khong tim thay tai khoan
    private boolean hienThiTenNguoiDung() {
        Cursor rs = database.retrieveData("select full_name from users where id = " + userId);
        boolean found = rs.moveToNext();
        if (found) {
            lblFullName.setText(rs.getString(0));
        }
        rs.close();
        return found;
    }

    private void xuLySuKien() {
        findViewById(R.id.imgAdd).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent it = new Intent(MainActivity.this, ThemTransactionActivity.class);
                startActivity(it);
            }
        });

        RadioGroup radPeriod = findViewById(R.id.radPeriod);
        radPeriod.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.radDay) {
                    period.setMode(Period.DAY);
                } else if (checkedId == R.id.radWeek) {
                    period.setMode(Period.WEEK);
                } else {
                    period.setMode(Period.MONTH);
                }
                hienThiDanhSach();
            }
        });

        findViewById(R.id.imgPrev).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                period.move(-1);
                hienThiDanhSach();
            }
        });

        imgNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                period.move(1);
                hienThiDanhSach();
            }
        });

        findViewById(R.id.btnReport).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent it = new Intent(MainActivity.this, ReportActivity.class);
                it.putExtra("mode", period.getMode());
                it.putExtra("time", period.getTime());
                startActivity(it);
            }
        });

        findViewById(R.id.btnBudget).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent it = new Intent(MainActivity.this, BudgetActivity.class);
                it.putExtra("time", period.getTime());
                startActivity(it);
            }
        });

        findViewById(R.id.btnCategory).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent it = new Intent(MainActivity.this, CategoryActivity.class);
                startActivity(it);
            }
        });

        findViewById(R.id.layoutUser).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent it = new Intent(MainActivity.this, ProfileActivity.class);
                startActivity(it);
            }
        });

        findViewById(R.id.imgLogout).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                displayDialogDangXuat();
            }
        });
    }

    //nap lai moi khi quay ve man hinh (ten danh muc co the vua doi)
    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) {
            hienThiTenNguoiDung();
            hienThiDanhSach();
        }
    }

    //method chuyen dung de refresh lai du lieu cua ListView
    //sau khi ta thuc hien cac thao tac CRUD
    private void hienThiDanhSach() {
        long from = period.getFrom();
        long to = period.getTo();

        //truy van du lieu
        Cursor rs = database.retrieveData("select id, user_id, category_id, amount, type, note, date" +
                " from transactions where user_id = " + userId +
                " and date between " + from + " and " + to +
                " order by date desc, id desc");
        //xoa het du lieu cu truoc khi fill du lieu moi
        listTransaction.clear();
        long income = 0;
        long expense = 0;
        //duyet qua tap ban ghi de lay du lieu
        while (rs.moveToNext()) {
            int id = rs.getInt(0);
            int categoryId = rs.getInt(2);
            long amount = rs.getLong(3);
            int type = rs.getInt(4);
            String note = rs.getString(5);
            long date = rs.getLong(6);

            //khoi tao doi tuong Transaction
            Transaction transaction = new Transaction(id, userId, categoryId, amount, type, note, date);
            //them doi tuong Transaction vao ArrayList
            listTransaction.add(transaction);

            if (type == Category.TYPE_INCOME) {
                income += amount;
            } else {
                expense += amount;
            }
        }
        rs.close();
        adapter.notifyDataSetChanged();

        lblPeriod.setText(period.getLabel());
        lblIncome.setText(MoneyFormat.format(income));
        lblExpense.setText(MoneyFormat.format(expense));
        lblBalance.setText(MoneyFormat.format(income - expense));
        //xem theo ngay thi khong hien so du
        layoutBalance.setVisibility(period.getMode() == Period.DAY ? View.GONE : View.VISIBLE);
        lblEmpty.setVisibility(listTransaction.isEmpty() ? View.VISIBLE : View.GONE);
        imgNext.setEnabled(!period.isLatest());
        imgNext.setAlpha(period.isLatest() ? 0.3f : 1f);

        //canh bao chi vuot thu chi hien khi xem theo thang
        boolean over = period.getMode() == Period.MONTH && expense > income;
        layoutWarning.setVisibility(over ? View.VISIBLE : View.GONE);
        lblWarning.setText("Chi vượt thu " + MoneyFormat.format(expense - income));
    }

    public String getCategoryName(int categoryId) {
        Cursor rs = database.retrieveData("select name from categories where id = " + categoryId);
        String name = "";
        if (rs.moveToNext()) {
            name = rs.getString(0);
        }
        rs.close();
        return name;
    }

    private void displayDialogDangXuat() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Bạn có muốn đăng xuất ?");
        builder.setPositiveButton("Có", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                dangXuat();
            }
        });
        builder.setNegativeButton("Không", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
            }
        });
        builder.show();
    }

    private void dangXuat() {
        SessionManager.logout(this);
        Intent it = new Intent(this, LoginActivity.class);
        startActivity(it);
        finish();
    }
}
