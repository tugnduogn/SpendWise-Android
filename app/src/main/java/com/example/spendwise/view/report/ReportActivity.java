package com.example.spendwise.view.report;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.spendwise.R;
import com.example.spendwise.entity.Category;
import com.example.spendwise.entity.CategorySpending;
import com.example.spendwise.model.Database;
import com.example.spendwise.util.MoneyFormat;
import com.example.spendwise.util.Period;
import com.example.spendwise.util.SessionManager;
import com.example.spendwise.view.adapter.ReportAdapter;

import java.util.ArrayList;
import java.util.Locale;

public class ReportActivity extends AppCompatActivity {
    ListView lstReport;
    ArrayList<CategorySpending> listReport;
    ReportAdapter adapter;
    Database database;
    int userId;
    Period period;

    TextView lblPeriod, lblIncome, lblExpense, lblBalance, lblEmpty;
    ImageView imgNext;
    LinearLayout layoutChart;
    View layoutBalance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);
        userId = SessionManager.getUserId(this);
        period = new Period(getIntent().getIntExtra("mode", Period.MONTH),
                getIntent().getLongExtra("time", System.currentTimeMillis()));

        lstReport = findViewById(R.id.lstReport);
        //phan dau va cuoi trang cuon cung danh sach
        View header = getLayoutInflater().inflate(R.layout.header_report, lstReport, false);
        View footer = getLayoutInflater().inflate(R.layout.footer_report, lstReport, false);
        lstReport.addHeaderView(header, null, false);
        lstReport.addFooterView(footer, null, false);
        lblPeriod = header.findViewById(R.id.lblPeriod);
        lblIncome = header.findViewById(R.id.lblIncome);
        lblExpense = header.findViewById(R.id.lblExpense);
        lblBalance = header.findViewById(R.id.lblBalance);
        layoutBalance = header.findViewById(R.id.layoutBalance);
        lblEmpty = header.findViewById(R.id.lblEmpty);
        imgNext = header.findViewById(R.id.imgNext);
        layoutChart = footer.findViewById(R.id.layoutChart);

        listReport = new ArrayList<>();
        adapter = new ReportAdapter(this, R.layout.layout_budget_chitiet, listReport);
        //do du lieu len ListView
        lstReport.setAdapter(adapter);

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
                hienThiBaoCao();
            }
        });

        imgNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                period.move(1);
                hienThiBaoCao();
            }
        });

        RadioGroup radPeriod = findViewById(R.id.radPeriod);
        int[] ids = {R.id.radDay, R.id.radWeek, R.id.radMonth};
        radPeriod.check(ids[period.getMode()]);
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
                hienThiBaoCao();
            }
        });

        hienThiBaoCao();
    }

    private void createDatabase() {
        database = new Database(this, "spendwise.sqlite", null, 1);
        database.createTables();
    }

    //tong tien thu hoac chi trong khoang thoi gian
    private long tinhTong(int type, long from, long to) {
        Cursor rs = database.retrieveData("select ifnull(sum(amount), 0) from transactions" +
                " where user_id = " + userId + " and type = " + type +
                " and date between " + from + " and " + to);
        rs.moveToNext();
        long total = rs.getLong(0);
        rs.close();
        return total;
    }

    private void hienThiBaoCao() {
        long from = period.getFrom();
        long to = period.getTo();
        long income = tinhTong(Category.TYPE_INCOME, from, to);
        long expense = tinhTong(Category.TYPE_EXPENSE, from, to);
        lblPeriod.setText(period.getLabel());
        lblIncome.setText(MoneyFormat.format(income));
        lblExpense.setText(MoneyFormat.format(expense));
        lblBalance.setText(MoneyFormat.format(income - expense));
        //xem theo ngay thi khong hien so du
        layoutBalance.setVisibility(period.getMode() == Period.DAY ? View.GONE : View.VISIBLE);
        imgNext.setEnabled(!period.isLatest());
        imgNext.setAlpha(period.isLatest() ? 0.3f : 1f);

        //chi cua tung danh muc, nhieu nhat xep truoc
        Cursor rs = database.retrieveData("select c.id, c.name, sum(t.amount) as spent from categories c" +
                " join transactions t on t.category_id = c.id" +
                " where t.user_id = " + userId + " and t.type = 0" +
                " and t.date between " + from + " and " + to +
                " group by c.id, c.name order by spent desc, c.id");
        listReport.clear();
        while (rs.moveToNext()) {
            listReport.add(new CategorySpending(rs.getInt(0), rs.getString(1), rs.getLong(2), 0));
        }
        rs.close();
        adapter.notifyDataSetChanged();
        lblEmpty.setVisibility(listReport.isEmpty() ? View.VISIBLE : View.GONE);
        veBieuDo();
    }

    //cot thu va chi cua 6 thang, ket thuc o thang dang xem
    private void veBieuDo() {
        long[][] values = new long[6][2];
        int[] months = new int[6];
        long max = 1;
        Period month = new Period(Period.MONTH, period.getTime());
        month.move(-5);
        for (int i = 0; i < 6; i++) {
            months[i] = month.getMonth();
            values[i][0] = tinhTong(Category.TYPE_INCOME, month.getFrom(), month.getTo());
            values[i][1] = tinhTong(Category.TYPE_EXPENSE, month.getFrom(), month.getTo());
            max = Math.max(max, Math.max(values[i][0], values[i][1]));
            month.move(1);
        }

        layoutChart.removeAllViews();
        for (int i = 0; i < 6; i++) {
            View column = getLayoutInflater().inflate(R.layout.layout_cot_bieudo, layoutChart, false);
            ((TextView) column.findViewById(R.id.lblMonth)).setText("T" + months[i]);
            veCot(column.findViewById(R.id.barIncome), column.findViewById(R.id.lblIncome), values[i][0], max);
            veCot(column.findViewById(R.id.barExpense), column.findViewById(R.id.lblExpense), values[i][1], max);
            layoutChart.addView(column);
        }
    }

    //chieu cao cot ti le voi gia tri lon nhat, so ghi theo trieu dong
    private void veCot(View bar, TextView label, long value, long max) {
        ViewGroup.LayoutParams params = bar.getLayoutParams();
        params.height = (int) (120 * getResources().getDisplayMetrics().density * value / max);
        bar.setLayoutParams(params);
        if (value > 0) {
            String text = String.format(new Locale("vi", "VN"), "%.1f", value / 1000000.0);
            label.setText(text.replace(",0", ""));
        }
    }
}
