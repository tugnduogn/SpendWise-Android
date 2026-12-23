package com.example.spendwise.view.home;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.spendwise.R;
import com.example.spendwise.entity.Category;
import com.example.spendwise.entity.Transaction;
import com.example.spendwise.model.Database;
import com.example.spendwise.util.DateUtils;
import com.example.spendwise.util.MoneyFormat;
import com.example.spendwise.util.Period;
import com.example.spendwise.util.SessionManager;
import com.example.spendwise.view.adapter.CategorySpinnerAdapter;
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

        //tao CSDL va tao bang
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
        //tao database co ten la spendwise voi version = 1
        database = new Database(this, "spendwise.sqlite", null, 1);
        //tao bang
        database.createTables();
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
                displayDialogThem();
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

    //method nay dung de hien thi hop thoai them giao dich
    private void displayDialogThem() {
        Dialog dialog = new Dialog(this, R.style.Theme_SpendWise_FullDialog);
        dialog.setContentView(R.layout.dialog_them_transaction);

        Calendar calendar = Calendar.getInstance();
        Spinner spnCategory = khoiTaoForm(dialog, calendar);

        EditText txtAmount = dialog.findViewById(R.id.txtAmount);
        EditText txtNote = dialog.findViewById(R.id.txtNote);
        RadioButton radIncome = dialog.findViewById(R.id.radIncome);
        Button btnThem = dialog.findViewById(R.id.btnThem);

        btnThem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //validate du lieu trong hop thoai
                long amount = MoneyFormat.parse(txtAmount.getText().toString());
                if (amount == 0) {
                    Toast.makeText(getApplicationContext(), "Bạn cần nhập số tiền lớn hơn 0 !",
                            Toast.LENGTH_SHORT).show();
                    txtAmount.requestFocus();
                    return;
                }
                int categoryId = layDanhMucDaChon(spnCategory);
                if (categoryId == 0) {
                    Toast.makeText(getApplicationContext(), "Chưa có danh mục loại này, hãy thêm danh mục trước !",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                int type = radIncome.isChecked() ? Category.TYPE_INCOME : Category.TYPE_EXPENSE;
                String note = txtNote.getText().toString().trim();

                //them giao dich moi vao CSDL
                database.executeSQL("insert into transactions(user_id, category_id, amount, type, note, date)" +
                        " values(" + userId + ", " + categoryId + ", " + amount + ", " + type + ", " +
                        DatabaseUtils.sqlEscapeString(note) + ", " + calendar.getTimeInMillis() + ")");
                Toast.makeText(getApplicationContext(), "Thêm giao dịch thành công !",
                        Toast.LENGTH_SHORT).show();

                //dong hop thoai
                dialog.dismiss();
                //refresh lai danh sach du lieu
                hienThiDanhSach();
            }
        });
        dialog.show();
    }

    //method nay dung de hien thi hop thoai cap nhat, public de Adapter goi duoc
    public void displayDialogCapNhat(int id, int categoryId, long value, int oldType, String oldNote, long date) {
        Dialog dialog = new Dialog(this, R.style.Theme_SpendWise_FullDialog);
        dialog.setContentView(R.layout.dialog_sua_transaction);

        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(date);
        Spinner spnCategory = khoiTaoForm(dialog, calendar);

        RadioGroup radType = dialog.findViewById(R.id.radType);
        RadioButton radIncome = dialog.findViewById(R.id.radIncome);
        EditText txtAmount = dialog.findViewById(R.id.txtAmount);
        EditText txtNote = dialog.findViewById(R.id.txtNote);
        Button btnSua = dialog.findViewById(R.id.btnSua);
        Button btnXoa = dialog.findViewById(R.id.btnXoa);

        //hien thi thong tin ban ghi duoc chon
        radType.check(oldType == Category.TYPE_INCOME ? R.id.radIncome : R.id.radExpense);
        txtAmount.setText(MoneyFormat.number(value));
        txtAmount.setSelection(txtAmount.length());
        txtNote.setText(oldNote);
        CategorySpinnerAdapter categoryAdapter = (CategorySpinnerAdapter) spnCategory.getAdapter();
        spnCategory.setSelection(categoryAdapter.getPosition(categoryId));

        btnSua.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                long amount = MoneyFormat.parse(txtAmount.getText().toString());
                if (amount == 0) {
                    Toast.makeText(getApplicationContext(), "Bạn cần nhập số tiền lớn hơn 0 !",
                            Toast.LENGTH_SHORT).show();
                    txtAmount.requestFocus();
                    return;
                }
                int newCategoryId = layDanhMucDaChon(spnCategory);
                if (newCategoryId == 0) {
                    Toast.makeText(getApplicationContext(), "Chưa có danh mục loại này, hãy thêm danh mục trước !",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                int type = radIncome.isChecked() ? Category.TYPE_INCOME : Category.TYPE_EXPENSE;
                String note = txtNote.getText().toString().trim();

                //thuc thi cau lenh update
                database.executeSQL("update transactions set category_id = " + newCategoryId +
                        ", amount = " + amount + ", type = " + type +
                        ", note = " + DatabaseUtils.sqlEscapeString(note) +
                        ", date = " + calendar.getTimeInMillis() + " where id = " + id);
                Toast.makeText(getApplicationContext(), "Cập nhật giao dịch thành công !",
                        Toast.LENGTH_SHORT).show();

                //dong hop thoai
                dialog.dismiss();
                //refresh lai danh sach du lieu
                hienThiDanhSach();
            }
        });

        btnXoa.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String name = oldNote.equals("") ? getCategoryName(categoryId) : oldNote;
                displayDialogXoa(id, name, dialog);
            }
        });
        dialog.show();
    }

    //method nay dung de hien thi hop thoai xoa giao dich
    public void displayDialogXoa(int id, String name, Dialog form) {
        //tao hop thoai AlertDialog
        AlertDialog.Builder dlgXoa = new AlertDialog.Builder(this);
        //thiet lap cac button va message cho dialog
        dlgXoa.setMessage("Bạn có thực sự muốn xóa giao dịch " + name + " ?");
        dlgXoa.setPositiveButton("Có", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                //thuc thi cau lenh delete
                database.executeSQL("delete from transactions where id = " + id);
                Toast.makeText(getApplicationContext(), "Xóa giao dịch thành công !",
                        Toast.LENGTH_SHORT).show();
                form.dismiss();
                //refresh lai danh sach du lieu
                hienThiDanhSach();
            }
        });
        dlgXoa.setNegativeButton("Không", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
            }
        });
        dlgXoa.show();
    }

    //phan chung cua form them va sua: o chon danh muc, chon ngay, nut quay lai
    private Spinner khoiTaoForm(Dialog dialog, Calendar calendar) {
        RadioGroup radType = dialog.findViewById(R.id.radType);
        RadioButton radIncome = dialog.findViewById(R.id.radIncome);
        EditText txtAmount = dialog.findViewById(R.id.txtAmount);
        TextView lblDate = dialog.findViewById(R.id.lblDate);
        Spinner spnCategory = dialog.findViewById(R.id.spnCategory);

        ArrayList<Category> listCategory = new ArrayList<>();
        CategorySpinnerAdapter categoryAdapter = new CategorySpinnerAdapter(this, R.layout.layout_category_chon, listCategory);
        spnCategory.setAdapter(categoryAdapter);

        //tu them dau cham khi go so tien
        MoneyFormat.addSeparator(txtAmount);
        hienThiDanhMuc(listCategory, spnCategory, radIncome.isChecked());
        radType.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                hienThiDanhMuc(listCategory, spnCategory, radIncome.isChecked());
            }
        });

        //hien thi ngay dang chon, bam vao thi mo DatePickerDialog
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

        dialog.findViewById(R.id.imgBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        return spnCategory;
    }

    //lay cac danh muc dung loai thu/chi, mac dinh chon muc dau tien
    private void hienThiDanhMuc(ArrayList<Category> listCategory, Spinner spnCategory, boolean income) {
        int type = income ? Category.TYPE_INCOME : Category.TYPE_EXPENSE;
        Cursor rs = database.retrieveData("select id, user_id, name, type from categories" +
                " where user_id = " + userId + " and type = " + type + " order by id");
        listCategory.clear();
        while (rs.moveToNext()) {
            Category category = new Category(rs.getInt(0), userId, rs.getString(2), rs.getInt(3));
            listCategory.add(category);
        }
        rs.close();
        ((CategorySpinnerAdapter) spnCategory.getAdapter()).notifyDataSetChanged();
        spnCategory.setSelection(0);
    }

    //id danh muc dang chon trong o tha xuong
    private int layDanhMucDaChon(Spinner spnCategory) {
        CategorySpinnerAdapter categoryAdapter = (CategorySpinnerAdapter) spnCategory.getAdapter();
        return categoryAdapter.getCategoryId(spnCategory.getSelectedItemPosition());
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
