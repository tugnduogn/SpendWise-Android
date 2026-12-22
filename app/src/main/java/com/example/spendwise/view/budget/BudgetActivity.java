package com.example.spendwise.view.budget;

import android.app.Dialog;
import android.content.res.ColorStateList;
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
import com.example.spendwise.entity.Category;
import com.example.spendwise.entity.CategorySpending;
import com.example.spendwise.model.BudgetCategoriesModel;
import com.example.spendwise.model.BudgetMonthModel;
import com.example.spendwise.model.TransactionModel;
import com.example.spendwise.util.MoneyFormat;
import com.example.spendwise.util.Period;
import com.example.spendwise.util.SessionManager;
import com.example.spendwise.view.adapter.BudgetAdapter;

import java.util.ArrayList;

public class BudgetActivity extends AppCompatActivity {
    ArrayList<CategorySpending> listBudget;
    BudgetAdapter adapter;
    BudgetMonthModel budgetMonthModel;
    BudgetCategoriesModel budgetModel;
    TransactionModel transactionModel;
    int userId;
    Period period;

    TextView lblPeriod, lblMonthLimit, lblMonthSpent, lblRemain;
    ProgressBar prgMonth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);

        userId = SessionManager.getUserId(this);
        budgetMonthModel = new BudgetMonthModel(this);
        budgetModel = new BudgetCategoriesModel(this);
        transactionModel = new TransactionModel(this);
        period = new Period(Period.MONTH, getIntent().getLongExtra("time", System.currentTimeMillis()));

        ListView lstBudget = findViewById(R.id.lstBudget);
        View header = getLayoutInflater().inflate(R.layout.header_budget, lstBudget, false);
        lstBudget.addHeaderView(header, null, false);
        lblPeriod = header.findViewById(R.id.lblPeriod);
        lblMonthLimit = header.findViewById(R.id.lblMonthLimit);
        lblMonthSpent = header.findViewById(R.id.lblMonthSpent);
        lblRemain = header.findViewById(R.id.lblRemain);
        prgMonth = header.findViewById(R.id.prgMonth);

        listBudget = new ArrayList<>();
        adapter = new BudgetAdapter(this, R.layout.layout_budget_chitiet, listBudget);
        lstBudget.setAdapter(adapter);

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

        hienThiDanhSach();
    }

    //0 neu thang dang xem chua dat ngan sach
    private long nganSachThang() {
        BudgetMonth budget = budgetMonthModel.getByMonth(userId, period.getMonth(), period.getYear());
        return budget == null ? 0 : budget.getAmountLimit();
    }

    private void hienThiDanhSach() {
        ArrayList<CategorySpending> list =
                transactionModel.getSpendingByCategory(userId, period.getFrom(), period.getTo());
        for (Budget_categories budget : budgetModel.getByMonth(userId, period.getMonth(), period.getYear())) {
            for (CategorySpending item : list) {
                if (item.getCategoryId() == budget.getCategoryId()) {
                    item.setAmountLimit(budget.getAmountLimit());
                }
            }
        }
        //giu thu tu danh muc nhu luc tao
        list.sort((a, b) -> Integer.compare(a.getCategoryId(), b.getCategoryId()));
        listBudget.clear();
        listBudget.addAll(list);
        adapter.notifyDataSetChanged();

        long limit = nganSachThang();
        long spent = transactionModel.getTotal(userId, Category.TYPE_EXPENSE, period.getFrom(), period.getTo());
        long assigned = budgetModel.getTotalMonth(userId, period.getMonth(), period.getYear());
        int percent = limit > 0 ? (int) Math.round(spent * 100.0 / limit) : 0;

        lblPeriod.setText(period.getLabel());
        lblMonthLimit.setText(limit > 0 ? MoneyFormat.format(limit) : "Chưa đặt");
        lblMonthSpent.setText("Đã chi " + MoneyFormat.format(spent) + (limit > 0 ? " (" + percent + "%)" : ""));
        lblRemain.setText(MoneyFormat.format(Math.max(limit - assigned, 0)));
        prgMonth.setProgressTintList(ColorStateList.valueOf(
                getColor(limit > 0 && spent > limit ? R.color.sw_danger : R.color.sw_income)));
        prgMonth.setProgress(Math.min(percent, 100));
    }

    //ngan sach thang khong duoc nho hon tong han muc da chia
    private void displayDialogNganSachThang() {
        long assigned = budgetModel.getTotalMonth(userId, period.getMonth(), period.getYear());
        Dialog dialog = taoDialog("Ngân sách " + period.getLabel().toLowerCase(), nganSachThang());
        EditText txtAmount = dialog.findViewById(R.id.txtAmount);

        dialog.findViewById(R.id.btnLuu).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                long amount = MoneyFormat.parse(txtAmount.getText().toString());
                if (amount == 0) {
                    baoLoi(dialog, "Bạn cần nhập số tiền lớn hơn 0.");
                } else if (amount < assigned) {
                    baoLoi(dialog, "Đã chia cho danh mục " + MoneyFormat.format(assigned)
                            + ". Đặt tối thiểu bằng số này.");
                } else {
                    budgetMonthModel.setBudget(userId, amount, period.getMonth(), period.getYear());
                    xong(dialog);
                }
            }
        });
    }

    //public de Adapter goi duoc
    public void displayDialogHanMuc(CategorySpending item) {
        long monthLimit = nganSachThang();
        if (monthLimit == 0) {
            Toast.makeText(this, "Bạn cần đặt ngân sách cả tháng trước !", Toast.LENGTH_SHORT).show();
            return;
        }
        //phan con lai co the dat cho danh muc nay
        long max = monthLimit - budgetModel.getTotalMonth(userId, period.getMonth(), period.getYear())
                + item.getAmountLimit();
        Dialog dialog = taoDialog("Hạn mức " + item.getName(), item.getAmountLimit());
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
                    budgetModel.delete(userId, item.getCategoryId(), period.getMonth(), period.getYear());
                } else {
                    budgetModel.setAmount(userId, item.getCategoryId(), amount, period.getMonth(), period.getYear());
                }
                xong(dialog);
            }
        });
    }

    private Dialog taoDialog(String title, long amount) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_han_muc);
        ((TextView) dialog.findViewById(R.id.lblTitle)).setText(title);

        EditText txtAmount = dialog.findViewById(R.id.txtAmount);
        TextView lblError = dialog.findViewById(R.id.lblError);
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
                txtAmount.setBackgroundResource(R.drawable.bg_input);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        Button btnHuy = dialog.findViewById(R.id.btnHuy);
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
        dialog.findViewById(R.id.txtAmount).setBackgroundResource(R.drawable.bg_input_error);
    }

    private void xong(Dialog dialog) {
        Toast.makeText(this, "Đã lưu !", Toast.LENGTH_SHORT).show();
        dialog.dismiss();
        hienThiDanhSach();
    }
}
