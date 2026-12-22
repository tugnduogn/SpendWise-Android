package com.example.spendwise.view.home;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.spendwise.R;
import com.example.spendwise.entity.Category;
import com.example.spendwise.entity.Transaction;
import com.example.spendwise.model.CategoryModel;
import com.example.spendwise.model.TransactionModel;
import com.example.spendwise.util.DateUtils;
import com.example.spendwise.util.SessionManager;
import com.example.spendwise.view.adapter.TransactionAdapter;
import com.example.spendwise.view.category.CategoryActivity;

import java.util.ArrayList;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {
    ListView lstTransaction;
    ArrayList<Transaction> listTransaction;
    TransactionAdapter adapter;
    TransactionModel transactionModel;
    CategoryModel categoryModel;
    int userId;

    //danh muc dang hien trong Spinner cua hop thoai
    private ArrayList<Category> listSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        userId = SessionManager.getUserId(this);
        categoryModel = new CategoryModel(this);
        transactionModel = new TransactionModel(this);

        lstTransaction = findViewById(R.id.lstTransaction);
        listTransaction = new ArrayList<>();
        adapter = new TransactionAdapter(this, R.layout.layout_transaction_chitiet, listTransaction);
        //do du lieu len ListView
        lstTransaction.setAdapter(adapter);
    }

    //nap lai moi khi quay ve man hinh (ten danh muc co the vua doi)
    @Override
    protected void onResume() {
        super.onResume();
        hienThiDanhSach();
    }

    private void hienThiDanhSach() {
        listTransaction.clear();
        listTransaction.addAll(transactionModel.getAll(userId));
        adapter.notifyDataSetChanged();
    }

    public String getCategoryName(int categoryId) {
        Category category = categoryModel.getById(categoryId, userId);
        return category == null ? "" : category.getName();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.mnuThemGiaoDich) {
            displayDialogThem();
        } else if (item.getItemId() == R.id.mnuDanhMuc) {
            Intent it = new Intent(MainActivity.this, CategoryActivity.class);
            startActivity(it);
        }
        return super.onOptionsItemSelected(item);
    }

    private void displayDialogThem() {
        if (categoryModel.getAll(userId).isEmpty()) {
            thongBao("Bạn cần thêm danh mục trước !");
            return;
        }
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_them_transaction);

        RadioGroup radType = dialog.findViewById(R.id.radType);
        RadioButton radIncome = dialog.findViewById(R.id.radIncome);
        Spinner spnCategory = dialog.findViewById(R.id.spnCategory);
        EditText txtAmount = dialog.findViewById(R.id.txtAmount);
        EditText txtNote = dialog.findViewById(R.id.txtNote);
        TextView lblDate = dialog.findViewById(R.id.lblDate);
        Button btnThem = dialog.findViewById(R.id.btnThem);
        Button btnHuy = dialog.findViewById(R.id.btnHuy);

        Calendar calendar = Calendar.getInstance();
        chonNgay(lblDate, calendar);

        napSpinner(spnCategory, Category.TYPE_EXPENSE);
        radType.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                napSpinner(spnCategory, radIncome.isChecked() ? Category.TYPE_INCOME : Category.TYPE_EXPENSE);
            }
        });

        btnThem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Transaction transaction = docDuLieu(0, spnCategory, txtAmount, txtNote, radIncome, calendar);
                if (transaction == null) {
                    return;
                }
                transactionModel.insert(transaction);
                thongBao("Thêm giao dịch thành công !");
                dialog.dismiss();
                hienThiDanhSach();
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
    }

    //public de Adapter goi duoc
    public void displayDialogCapNhat(Transaction old) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_sua_transaction);

        RadioGroup radType = dialog.findViewById(R.id.radType);
        RadioButton radExpense = dialog.findViewById(R.id.radExpense);
        RadioButton radIncome = dialog.findViewById(R.id.radIncome);
        Spinner spnCategory = dialog.findViewById(R.id.spnCategory);
        EditText txtAmount = dialog.findViewById(R.id.txtAmount);
        EditText txtNote = dialog.findViewById(R.id.txtNote);
        TextView lblDate = dialog.findViewById(R.id.lblDate);
        Button btnSua = dialog.findViewById(R.id.btnSua);
        Button btnHuy = dialog.findViewById(R.id.btnHuy);

        //hien thi thong tin ban ghi duoc chon
        if (old.getType() == Category.TYPE_INCOME) {
            radIncome.setChecked(true);
        } else {
            radExpense.setChecked(true);
        }
        napSpinner(spnCategory, old.getType());
        for (int i = 0; i < listSpinner.size(); i++) {
            if (listSpinner.get(i).getId() == old.getCategoryId()) {
                spnCategory.setSelection(i);
            }
        }
        txtAmount.setText("" + old.getAmount());
        txtNote.setText(old.getNote());
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(old.getDate());
        chonNgay(lblDate, calendar);

        radType.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                napSpinner(spnCategory, radIncome.isChecked() ? Category.TYPE_INCOME : Category.TYPE_EXPENSE);
            }
        });

        btnSua.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Transaction transaction = docDuLieu(old.getId(), spnCategory, txtAmount, txtNote, radIncome, calendar);
                if (transaction == null) {
                    return;
                }
                transactionModel.update(transaction);
                thongBao("Cập nhật giao dịch thành công !");
                dialog.dismiss();
                hienThiDanhSach();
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
    }

    public void displayDialogXoa(int id, String name) {
        AlertDialog.Builder dlgXoa = new AlertDialog.Builder(this);
        dlgXoa.setMessage("Bạn có thực sự muốn xóa giao dịch " + name + " ?");
        dlgXoa.setPositiveButton("Có", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                transactionModel.delete(id, userId);
                thongBao("Xóa giao dịch thành công !");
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

    //nap cac danh muc dung loai thu/chi vao Spinner
    private void napSpinner(Spinner spinner, int type) {
        listSpinner = categoryModel.getByType(userId, type);
        ArrayList<String> names = new ArrayList<>();
        for (Category category : listSpinner) {
            names.add(category.getName());
        }
        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, names);
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(arrayAdapter);
    }

    //hien thi ngay dang chon, bam vao thi mo DatePickerDialog
    private void chonNgay(TextView lblDate, Calendar calendar) {
        lblDate.setText(DateUtils.format(calendar.getTimeInMillis()));
        lblDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new DatePickerDialog(MainActivity.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker picker, int year, int month, int day) {
                        calendar.set(year, month, day);
                        lblDate.setText(DateUtils.format(calendar.getTimeInMillis()));
                    }
                }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)).show();
            }
        });
    }

    //kiem tra du lieu tren hop thoai, tra ve null neu chua hop le
    private Transaction docDuLieu(int id, Spinner spnCategory, EditText txtAmount, EditText txtNote,
                                  RadioButton radIncome, Calendar calendar) {
        int position = spnCategory.getSelectedItemPosition();
        if (position < 0) {
            thongBao("Chưa có danh mục loại này, hãy thêm danh mục trước !");
            return null;
        }
        String value = txtAmount.getText().toString().trim();
        if (value.equals("") || Long.parseLong(value) == 0) {
            thongBao("Bạn cần nhập số tiền lớn hơn 0 !");
            txtAmount.requestFocus();
            return null;
        }
        int type = radIncome.isChecked() ? Category.TYPE_INCOME : Category.TYPE_EXPENSE;
        return new Transaction(id, userId, listSpinner.get(position).getId(), Long.parseLong(value),
                type, txtNote.getText().toString().trim(), calendar.getTimeInMillis());
    }

    private void thongBao(String message) {
        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
    }
}
