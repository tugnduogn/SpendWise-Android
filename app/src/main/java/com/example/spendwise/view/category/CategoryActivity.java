package com.example.spendwise.view.category;

import android.app.Dialog;
import android.content.DialogInterface;
import android.database.Cursor;
import android.database.DatabaseUtils;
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
import com.example.spendwise.model.Database;
import com.example.spendwise.util.SessionManager;
import com.example.spendwise.view.adapter.CategoryAdapter;

import java.util.ArrayList;

public class CategoryActivity extends AppCompatActivity {
    ListView lstCategory;
    ArrayList<Category> listCategory;
    CategoryAdapter adapter;
    Database database;
    RadioButton radIncome;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);
        userId = SessionManager.getUserId(this);

        radIncome = findViewById(R.id.radIncome);
        lstCategory = findViewById(R.id.lstCategory);
        listCategory = new ArrayList<>();
        adapter = new CategoryAdapter(this, R.layout.layout_category_chitiet, listCategory);
        //do du lieu len ListView
        lstCategory.setAdapter(adapter);

        //tao CSDL va tao bang
        createDatabase();
        hienThiDanhSach();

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

        Button btnThem = findViewById(R.id.btnThem);
        btnThem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                displayDialogThem();
            }
        });
    }

    //method nay dung de hien thi hop thoai them danh muc
    private void displayDialogThem() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_them_category);

        EditText txtName = dialog.findViewById(R.id.txtName);
        Button btnThem = dialog.findViewById(R.id.btnThem);
        Button btnHuy = dialog.findViewById(R.id.btnHuy);

        btnThem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String name = txtName.getText().toString().trim();
                //validate du lieu
                if (!hopLe(txtName, name, 0)) {
                    return;
                }
                //them danh muc moi vao CSDL
                database.executeSQL("insert into categories(user_id, name, type) values(" +
                        userId + ", " + DatabaseUtils.sqlEscapeString(name) + ", " + loaiDangChon() + ")");
                Toast.makeText(getApplicationContext(), "Thêm danh mục thành công !",
                        Toast.LENGTH_SHORT).show();
                //dong hop thoai
                dialog.dismiss();
                //refresh lai danh sach du lieu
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

    private void createDatabase() {
        //tao database co ten la spendwise voi version = 1
        database = new Database(this, "spendwise.sqlite", null, 1);
        //tao bang
        database.createTables();
    }

    //0 = chi tieu, 1 = thu nhap
    private int loaiDangChon() {
        return radIncome.isChecked() ? 1 : 0;
    }

    //method chuyen dung de refresh lai du lieu cua ListView
    //sau khi ta thuc hien cac thao tac CRUD
    private void hienThiDanhSach() {
        //truy van du lieu
        Cursor rs = database.retrieveData("select id, user_id, name, type from categories" +
                " where user_id = " + userId + " and type = " + loaiDangChon() + " order by id");
        //xoa het du lieu cu truoc khi fill du lieu moi
        listCategory.clear();
        //duyet qua tap ban ghi de lay du lieu
        while (rs.moveToNext()) {
            int id = rs.getInt(0);
            String name = rs.getString(2);
            int type = rs.getInt(3);

            //khoi tao doi tuong Category
            Category category = new Category(id, userId, name, type);
            //them doi tuong Category vao ArrayList
            listCategory.add(category);
        }
        rs.close();

        adapter.notifyDataSetChanged();
    }

    //ten khong duoc trong va khong trung voi danh muc khac cung loai
    private boolean hopLe(EditText txtName, String name, int id) {
        if (name.equals("")) {
            Toast.makeText(getApplicationContext(), "Bạn cần nhập tên danh mục !",
                    Toast.LENGTH_SHORT).show();
            txtName.requestFocus();
            return false;
        }
        for (Category category : listCategory) {
            if (category.getId() != id && category.getName().equalsIgnoreCase(name)) {
                Toast.makeText(getApplicationContext(), "Danh mục này đã có !",
                        Toast.LENGTH_SHORT).show();
                txtName.requestFocus();
                return false;
            }
        }
        return true;
    }

    //method nay dung de hien thi hop thoai cap nhat
    public void displayDialogCapNhat(int id, String name) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_sua_category);

        EditText txtName = dialog.findViewById(R.id.txtName);
        Button btnSua = dialog.findViewById(R.id.btnSua);
        Button btnHuy = dialog.findViewById(R.id.btnHuy);

        //hien thi thong tin ban ghi duoc chon
        txtName.setText(name);

        btnSua.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String ten = txtName.getText().toString().trim();
                if (!hopLe(txtName, ten, id)) {
                    return;
                }
                //thuc thi cau lenh update
                database.executeSQL("update categories set name = " + DatabaseUtils.sqlEscapeString(ten) +
                        " where id = " + id);
                Toast.makeText(getApplicationContext(), "Cập nhật danh mục thành công !",
                        Toast.LENGTH_SHORT).show();
                //dong hop thoai
                dialog.dismiss();
                //refresh lai danh sach du lieu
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

    //method nay dung de hien thi hop thoai xoa
    public void displayDialogXoa(int id, String name) {
        //tao hop thoai AlertDialog
        AlertDialog.Builder dlgXoa = new AlertDialog.Builder(this);
        //thiet lap cac button va message cho dialog
        dlgXoa.setMessage("Bạn có thực sự muốn xóa danh mục " + name + " ?");
        dlgXoa.setPositiveButton("Có", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                //danh muc dang co giao dich thi khong cho xoa
                Cursor rs = database.retrieveData("select id from transactions where category_id = " + id);
                boolean used = rs.moveToNext();
                rs.close();
                if (used) {
                    Toast.makeText(getApplicationContext(), "Danh mục đang có giao dịch, không xóa được !",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                //thuc thi cau lenh delete (xoa ca han muc cua danh muc nay)
                database.executeSQL("delete from budgets where category_id = " + id);
                database.executeSQL("delete from categories where id = " + id);
                Toast.makeText(getApplicationContext(), "Xóa danh mục thành công !",
                        Toast.LENGTH_SHORT).show();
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
}
