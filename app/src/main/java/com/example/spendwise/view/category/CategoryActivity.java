package com.example.spendwise.view.category;

import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.spendwise.R;
import com.example.spendwise.entity.Category;
import com.example.spendwise.model.CategoryModel;
import com.example.spendwise.util.SessionManager;
import com.example.spendwise.view.adapter.CategoryAdapter;

import java.util.ArrayList;

public class CategoryActivity extends AppCompatActivity {
    ListView lstCategory;
    ArrayList<Category> listCategory;
    CategoryAdapter adapter;
    CategoryModel categoryModel;
    RadioButton radIncome;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        userId = SessionManager.getUserId(this);
        categoryModel = new CategoryModel(this);

        radIncome = findViewById(R.id.radIncome);
        lstCategory = findViewById(R.id.lstCategory);
        listCategory = new ArrayList<>();
        adapter = new CategoryAdapter(this, R.layout.layout_category_chitiet, listCategory);
        //do du lieu len ListView
        lstCategory.setAdapter(adapter);

        RadioGroup radType = findViewById(R.id.radType);
        radType.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                hienThiDanhSach();
            }
        });

        findViewById(R.id.imgBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        EditText txtName = findViewById(R.id.txtName);
        Button btnThem = findViewById(R.id.btnThem);
        btnThem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String name = txtName.getText().toString().trim();
                if (!hopLe(txtName, name, 0)) {
                    return;
                }
                categoryModel.insert(new Category(0, userId, name, loaiDangChon()));
                thongBao("Thêm danh mục thành công !");
                txtName.setText("");
                hienThiDanhSach();
            }
        });

        hienThiDanhSach();
    }

    private int loaiDangChon() {
        return radIncome.isChecked() ? Category.TYPE_INCOME : Category.TYPE_EXPENSE;
    }

    //refresh lai du lieu cua ListView sau khi them/sua/xoa
    private void hienThiDanhSach() {
        listCategory.clear();
        listCategory.addAll(categoryModel.getByType(userId, loaiDangChon()));
        adapter.notifyDataSetChanged();
    }

    //ten khong duoc trong va khong trung voi danh muc khac cung loai
    private boolean hopLe(EditText txtName, String name, int id) {
        String error = null;
        if (name.equals("")) {
            error = "Bạn cần nhập tên danh mục !";
        } else {
            for (Category category : listCategory) {
                if (category.getId() != id && category.getName().equalsIgnoreCase(name)) {
                    error = "Danh mục này đã có !";
                }
            }
        }
        if (error != null) {
            thongBao(error);
            txtName.requestFocus();
            return false;
        }
        return true;
    }

    //public de Adapter goi duoc
    public void displayDialogCapNhat(Category category) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_sua_category);

        EditText txtName = dialog.findViewById(R.id.txtName);
        Button btnSua = dialog.findViewById(R.id.btnSua);
        Button btnHuy = dialog.findViewById(R.id.btnHuy);

        //hien thi thong tin ban ghi duoc chon
        txtName.setText(category.getName());

        btnSua.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String name = txtName.getText().toString().trim();
                if (!hopLe(txtName, name, category.getId())) {
                    return;
                }
                categoryModel.update(new Category(category.getId(), userId, name, category.getType()));
                thongBao("Cập nhật danh mục thành công !");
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
        dlgXoa.setMessage("Bạn có thực sự muốn xóa danh mục " + name + " ?");
        dlgXoa.setPositiveButton("Có", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                if (categoryModel.delete(id, userId)) {
                    thongBao("Xóa danh mục thành công !");
                    hienThiDanhSach();
                } else {
                    thongBao("Danh mục đang có giao dịch, không xóa được !");
                }
            }
        });
        dlgXoa.setNegativeButton("Không", null);
        dlgXoa.show();
    }

    private void thongBao(String message) {
        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
    }
}
