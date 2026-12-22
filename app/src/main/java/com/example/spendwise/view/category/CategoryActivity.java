package com.example.spendwise.view.category;

import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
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
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);
        setTitle("Quản lý danh mục");

        userId = SessionManager.getUserId(this);
        categoryModel = new CategoryModel(this);

        lstCategory = findViewById(R.id.lstCategory);
        listCategory = new ArrayList<>();
        adapter = new CategoryAdapter(this, R.layout.layout_category_chitiet, listCategory);
        //do du lieu len ListView
        lstCategory.setAdapter(adapter);

        hienThiDanhSach();
    }

    //refresh lai du lieu cua ListView sau khi them/sua/xoa
    private void hienThiDanhSach() {
        listCategory.clear();
        listCategory.addAll(categoryModel.getAll(userId));
        adapter.notifyDataSetChanged();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_category, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.mnuThemDanhMuc) {
            displayDialogThem();
        }
        return super.onOptionsItemSelected(item);
    }

    private void displayDialogThem() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_them_category);

        EditText txtName = dialog.findViewById(R.id.txtName);
        RadioButton radIncome = dialog.findViewById(R.id.radIncome);
        Button btnThem = dialog.findViewById(R.id.btnThem);
        Button btnHuy = dialog.findViewById(R.id.btnHuy);

        btnThem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String name = txtName.getText().toString().trim();
                //validate du lieu trong hop thoai
                if (name.equals("")) {
                    thongBao("Bạn cần nhập tên danh mục !");
                    txtName.requestFocus();
                    return;
                }
                int type = radIncome.isChecked() ? Category.TYPE_INCOME : Category.TYPE_EXPENSE;

                categoryModel.insert(new Category(0, userId, name, type));
                thongBao("Thêm danh mục thành công !");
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
    public void displayDialogCapNhat(Category category) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_sua_category);

        EditText txtName = dialog.findViewById(R.id.txtName);
        RadioButton radExpense = dialog.findViewById(R.id.radExpense);
        RadioButton radIncome = dialog.findViewById(R.id.radIncome);
        Button btnSua = dialog.findViewById(R.id.btnSua);
        Button btnHuy = dialog.findViewById(R.id.btnHuy);

        //hien thi thong tin ban ghi duoc chon
        txtName.setText(category.getName());
        if (category.getType() == Category.TYPE_INCOME) {
            radIncome.setChecked(true);
        } else {
            radExpense.setChecked(true);
        }

        btnSua.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String name = txtName.getText().toString().trim();
                if (name.equals("")) {
                    thongBao("Bạn cần nhập tên danh mục !");
                    txtName.requestFocus();
                    return;
                }
                int type = radIncome.isChecked() ? Category.TYPE_INCOME : Category.TYPE_EXPENSE;
                //doi loai se lam lech thu/chi cua cac giao dich da co
                if (type != category.getType() && categoryModel.isUsed(category.getId(), userId)) {
                    thongBao("Danh mục đã có giao dịch, không đổi loại được !");
                    return;
                }

                categoryModel.update(new Category(category.getId(), userId, name, type));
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
        dlgXoa.setNegativeButton("Không", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
            }
        });
        dlgXoa.show();
    }

    private void thongBao(String message) {
        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
    }
}
