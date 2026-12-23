package com.example.spendwise.view.home;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.spendwise.R;
import com.example.spendwise.entity.Category;
import com.example.spendwise.model.Database;
import com.example.spendwise.util.DateUtils;
import com.example.spendwise.util.MoneyFormat;
import com.example.spendwise.util.SessionManager;
import com.example.spendwise.view.adapter.CategorySpinnerAdapter;
import java.util.ArrayList;
import java.util.Calendar;

//phan chung cua man them va man sua giao dich
public abstract class TransactionFormActivity extends AppCompatActivity {
    Database database;
    int userId;
    final Calendar calendar = Calendar.getInstance();
    ArrayList<Category> listCategory = new ArrayList<>();
    CategorySpinnerAdapter categoryAdapter;
    Spinner spnCategory;
    EditText txtAmount, txtNote;
    RadioGroup radType;
    RadioButton radIncome;
    TextView lblDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        userId = SessionManager.getUserId(this);
        createDatabase();
    }

    private void createDatabase() {
        database = new Database(this, "spendwise.sqlite", null, 1);
        database.createTables();
    }

    //goi sau setContentView: o chon danh muc, chon ngay, nut quay lai
    void khoiTaoForm() {
        radType = findViewById(R.id.radType);
        radIncome = findViewById(R.id.radIncome);
        txtAmount = findViewById(R.id.txtAmount);
        txtNote = findViewById(R.id.txtNote);
        lblDate = findViewById(R.id.lblDate);
        spnCategory = findViewById(R.id.spnCategory);

        categoryAdapter = new CategorySpinnerAdapter(this, R.layout.layout_category_chon, listCategory);
        spnCategory.setAdapter(categoryAdapter);

        //tu them dau cham khi go so tien
        MoneyFormat.addSeparator(txtAmount);
        hienThiDanhMuc();
        radType.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                hienThiDanhMuc();
            }
        });

        //hien thi ngay dang chon, bam vao thi mo DatePickerDialog
        hienThiNgay();
        lblDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DatePickerDialog picker = new DatePickerDialog(TransactionFormActivity.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker picker, int year, int month, int day) {
                        calendar.set(year, month, day);
                        hienThiNgay();
                    }
                }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH));
                //khong ghi giao dich cho ngay tuong lai
                picker.getDatePicker().setMaxDate(System.currentTimeMillis());
                picker.show();
            }
        });

        findViewById(R.id.imgBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    void hienThiNgay() {
        lblDate.setText(DateUtils.format(calendar.getTimeInMillis(), "dd-MM-yyyy"));
    }

    //lay cac danh muc dung loai thu/chi, mac dinh chon muc dau tien
    private void hienThiDanhMuc() {
        int type = loaiDangChon();
        Cursor rs = database.retrieveData("select id, user_id, name, type from categories" +
                " where user_id = " + userId + " and type = " + type + " order by id");
        listCategory.clear();
        while (rs.moveToNext()) {
            Category category = new Category(rs.getInt(0), userId, rs.getString(2), rs.getInt(3));
            listCategory.add(category);
        }
        rs.close();
        categoryAdapter.notifyDataSetChanged();
        spnCategory.setSelection(0);
    }

    int loaiDangChon() {
        return radIncome.isChecked() ? Category.TYPE_INCOME : Category.TYPE_EXPENSE;
    }

    //id danh muc dang chon trong o tha xuong
    int layDanhMucDaChon() {
        return categoryAdapter.getCategoryId(spnCategory.getSelectedItemPosition());
    }
}
