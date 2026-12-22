package com.example.spendwise.view.home;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.spendwise.R;
import com.example.spendwise.entity.Category;
import com.example.spendwise.entity.Transaction;
import com.example.spendwise.entity.User;
import com.example.spendwise.model.CategoryModel;
import com.example.spendwise.model.TransactionModel;
import com.example.spendwise.model.UserModel;
import com.example.spendwise.util.DateUtils;
import com.example.spendwise.util.MoneyFormat;
import com.example.spendwise.util.Period;
import com.example.spendwise.util.SessionManager;
import com.example.spendwise.view.adapter.CategoryGridAdapter;
import com.example.spendwise.view.adapter.TransactionAdapter;
import com.example.spendwise.view.auth.LoginActivity;
import com.example.spendwise.view.budget.BudgetActivity;
import com.example.spendwise.view.category.CategoryActivity;
import com.example.spendwise.view.report.ReportActivity;

import java.util.ArrayList;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {
    ListView lstTransaction;
    ArrayList<Transaction> listTransaction;
    TransactionAdapter adapter;
    TransactionModel transactionModel;
    CategoryModel categoryModel;
    int userId;
    Period period;

    TextView lblPeriod, lblBalance, lblIncome, lblExpense, lblWarning, lblEmpty;
    ImageView imgNext;
    View layoutWarning;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        userId = SessionManager.getUserId(this);
        User user = new UserModel(this).getById(userId);
        //chua dang nhap (hoac tai khoan khong con) thi ve man dang nhap
        if (user == null) {
            dangXuat();
            return;
        }
        setContentView(R.layout.activity_main);
        categoryModel = new CategoryModel(this);
        transactionModel = new TransactionModel(this);
        period = new Period(Period.MONTH, System.currentTimeMillis());

        lstTransaction = findViewById(R.id.lstTransaction);
        //phan dau trang cuon cung danh sach
        View header = getLayoutInflater().inflate(R.layout.header_main, lstTransaction, false);
        lstTransaction.addHeaderView(header, null, false);
        anhXaHeader(header, user);

        listTransaction = new ArrayList<>();
        adapter = new TransactionAdapter(this, R.layout.layout_transaction_chitiet, listTransaction);
        //do du lieu len ListView
        lstTransaction.setAdapter(adapter);

        findViewById(R.id.imgAdd).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                displayDialogThem();
            }
        });
    }

    private void anhXaHeader(View header, User user) {
        lblPeriod = header.findViewById(R.id.lblPeriod);
        lblBalance = header.findViewById(R.id.lblBalance);
        lblIncome = header.findViewById(R.id.lblIncome);
        lblExpense = header.findViewById(R.id.lblExpense);
        lblWarning = header.findViewById(R.id.lblWarning);
        lblEmpty = header.findViewById(R.id.lblEmpty);
        layoutWarning = header.findViewById(R.id.layoutWarning);
        imgNext = header.findViewById(R.id.imgNext);
        ((TextView) header.findViewById(R.id.lblFullName)).setText(user.getFullname());

        RadioGroup radPeriod = header.findViewById(R.id.radPeriod);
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

        header.findViewById(R.id.imgPrev).setOnClickListener(new View.OnClickListener() {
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

        header.findViewById(R.id.imgLogout).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                hoiDangXuat();
            }
        });
        header.findViewById(R.id.btnReport).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent it = new Intent(MainActivity.this, ReportActivity.class);
                it.putExtra("mode", period.getMode());
                it.putExtra("time", period.getTime());
                startActivity(it);
            }
        });
        header.findViewById(R.id.btnBudget).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent it = new Intent(MainActivity.this, BudgetActivity.class);
                it.putExtra("time", period.getTime());
                startActivity(it);
            }
        });
        header.findViewById(R.id.btnCategory).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, CategoryActivity.class));
            }
        });
    }

    //nap lai moi khi quay ve man hinh (ten danh muc co the vua doi)
    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) {
            hienThiDanhSach();
        }
    }

    private void hienThiDanhSach() {
        long from = period.getFrom();
        long to = period.getTo();
        listTransaction.clear();
        listTransaction.addAll(transactionModel.getByDateRange(userId, from, to));
        adapter.notifyDataSetChanged();

        long income = transactionModel.getTotal(userId, Category.TYPE_INCOME, from, to);
        long expense = transactionModel.getTotal(userId, Category.TYPE_EXPENSE, from, to);
        lblPeriod.setText(period.getLabel());
        lblIncome.setText(MoneyFormat.format(income));
        lblExpense.setText(MoneyFormat.format(expense));
        lblBalance.setText(MoneyFormat.format(income - expense));
        lblEmpty.setVisibility(listTransaction.isEmpty() ? View.VISIBLE : View.GONE);
        imgNext.setEnabled(!period.isLatest());
        imgNext.setAlpha(period.isLatest() ? 0.3f : 1f);

        //canh bao chi vuot thu chi hien khi xem theo thang
        boolean over = period.getMode() == Period.MONTH && expense > income;
        layoutWarning.setVisibility(over ? View.VISIBLE : View.GONE);
        lblWarning.setText("Chi vượt thu " + MoneyFormat.format(expense - income));
    }

    public String getCategoryName(int categoryId) {
        Category category = categoryModel.getById(categoryId, userId);
        return category == null ? "" : category.getName();
    }

    private void displayDialogThem() {
        Dialog dialog = new Dialog(this, R.style.Theme_SpendWise_FullDialog);
        dialog.setContentView(R.layout.dialog_them_transaction);

        Calendar calendar = Calendar.getInstance();
        CategoryGridAdapter grid = khoiTaoForm(dialog, calendar, null);

        Button btnThem = dialog.findViewById(R.id.btnThem);
        btnThem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Transaction transaction = docDuLieu(0, dialog, grid, calendar);
                if (transaction == null) {
                    return;
                }
                transactionModel.insert(transaction);
                thongBao("Thêm giao dịch thành công !");
                dialog.dismiss();
                hienThiDanhSach();
            }
        });
        dialog.show();
    }

    //public de Adapter goi duoc
    public void displayDialogCapNhat(Transaction old) {
        Dialog dialog = new Dialog(this, R.style.Theme_SpendWise_FullDialog);
        dialog.setContentView(R.layout.dialog_sua_transaction);

        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(old.getDate());
        CategoryGridAdapter grid = khoiTaoForm(dialog, calendar, old);

        Button btnSua = dialog.findViewById(R.id.btnSua);
        btnSua.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Transaction transaction = docDuLieu(old.getId(), dialog, grid, calendar);
                if (transaction == null) {
                    return;
                }
                transactionModel.update(transaction);
                thongBao("Cập nhật giao dịch thành công !");
                dialog.dismiss();
                hienThiDanhSach();
            }
        });

        Button btnXoa = dialog.findViewById(R.id.btnXoa);
        btnXoa.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String name = old.getNote().isEmpty() ? getCategoryName(old.getCategoryId()) : old.getNote();
                displayDialogXoa(old.getId(), name, dialog);
            }
        });
        dialog.show();
    }

    public void displayDialogXoa(int id, String name, Dialog form) {
        AlertDialog.Builder dlgXoa = new AlertDialog.Builder(this);
        dlgXoa.setMessage("Bạn có thực sự muốn xóa giao dịch " + name + " ?");
        dlgXoa.setPositiveButton("Có", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                transactionModel.delete(id, userId);
                thongBao("Xóa giao dịch thành công !");
                form.dismiss();
                hienThiDanhSach();
            }
        });
        dlgXoa.setNegativeButton("Không", null);
        dlgXoa.show();
    }

    //phan chung cua form them va sua, old = null khi them moi
    private CategoryGridAdapter khoiTaoForm(Dialog dialog, Calendar calendar, Transaction old) {
        RadioGroup radType = dialog.findViewById(R.id.radType);
        RadioButton radIncome = dialog.findViewById(R.id.radIncome);
        EditText txtAmount = dialog.findViewById(R.id.txtAmount);
        EditText txtNote = dialog.findViewById(R.id.txtNote);
        TextView lblDate = dialog.findViewById(R.id.lblDate);
        GridView grdCategory = dialog.findViewById(R.id.grdCategory);

        ArrayList<Category> listGrid = new ArrayList<>();
        CategoryGridAdapter grid = new CategoryGridAdapter(this, R.layout.layout_category_chon, listGrid);
        grdCategory.setAdapter(grid);
        grdCategory.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                grid.setSelectedId(listGrid.get(position).getId());
            }
        });

        MoneyFormat.addSeparator(txtAmount);
        if (old != null) {
            radType.check(old.getType() == Category.TYPE_INCOME ? R.id.radIncome : R.id.radExpense);
            txtAmount.setText(MoneyFormat.number(old.getAmount()));
            txtAmount.setSelection(txtAmount.length());
            txtNote.setText(old.getNote());
        }
        napDanhMuc(listGrid, grid, radIncome.isChecked(), old == null ? 0 : old.getCategoryId());
        radType.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                napDanhMuc(listGrid, grid, radIncome.isChecked(), 0);
            }
        });
        chonNgay(lblDate, calendar);

        dialog.findViewById(R.id.imgBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        return grid;
    }

    //nap cac danh muc dung loai thu/chi, mac dinh chon o dau tien
    private void napDanhMuc(ArrayList<Category> listGrid, CategoryGridAdapter grid,
                            boolean income, int selectedId) {
        listGrid.clear();
        listGrid.addAll(categoryModel.getByType(userId,
                income ? Category.TYPE_INCOME : Category.TYPE_EXPENSE));
        if (selectedId == 0 && !listGrid.isEmpty()) {
            selectedId = listGrid.get(0).getId();
        }
        grid.setSelectedId(selectedId);
    }

    //hien thi ngay dang chon, bam vao thi mo DatePickerDialog
    private void chonNgay(TextView lblDate, Calendar calendar) {
        lblDate.setText(DateUtils.format(calendar.getTimeInMillis(), "dd-MM-yyyy"));
        lblDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DatePickerDialog picker = new DatePickerDialog(MainActivity.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker picker, int year, int month, int day) {
                        calendar.set(year, month, day);
                        lblDate.setText(DateUtils.format(calendar.getTimeInMillis(), "dd-MM-yyyy"));
                    }
                }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH));
                //khong ghi giao dich cho ngay tuong lai
                picker.getDatePicker().setMaxDate(System.currentTimeMillis());
                picker.show();
            }
        });
    }

    //kiem tra du lieu tren form, tra ve null neu chua hop le
    private Transaction docDuLieu(int id, Dialog dialog, CategoryGridAdapter grid, Calendar calendar) {
        EditText txtAmount = dialog.findViewById(R.id.txtAmount);
        EditText txtNote = dialog.findViewById(R.id.txtNote);
        RadioButton radIncome = dialog.findViewById(R.id.radIncome);

        long amount = MoneyFormat.parse(txtAmount.getText().toString());
        if (amount == 0) {
            thongBao("Bạn cần nhập số tiền lớn hơn 0 !");
            txtAmount.requestFocus();
            return null;
        }
        if (grid.getSelectedId() == 0) {
            thongBao("Chưa có danh mục loại này, hãy thêm danh mục trước !");
            return null;
        }
        int type = radIncome.isChecked() ? Category.TYPE_INCOME : Category.TYPE_EXPENSE;
        return new Transaction(id, userId, grid.getSelectedId(), amount, type,
                txtNote.getText().toString().trim(), calendar.getTimeInMillis());
    }

    private void hoiDangXuat() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Bạn có muốn đăng xuất ?");
        builder.setPositiveButton("Có", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                dangXuat();
            }
        });
        builder.setNegativeButton("Không", null);
        builder.show();
    }

    private void dangXuat() {
        SessionManager.logout(this);
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    private void thongBao(String message) {
        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
    }
}
