package com.example.spendwise.view.category;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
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
                Intent it = new Intent(CategoryActivity.this, ThemCategoryActivity.class);
                it.putExtra("type", loaiDangChon());
                startActivity(it);
            }
        });
    }

    //nap lai khi quay ve tu man them / sua
    @Override
    protected void onResume() {
        super.onResume();
        hienThiDanhSach();
    }

    //mo man sua, public de Adapter goi duoc
    public void moManSua(int id, String name) {
        Intent it = new Intent(this, SuaCategoryActivity.class);
        it.putExtra("id", id);
        it.putExtra("name", name);
        it.putExtra("type", loaiDangChon());
        startActivity(it);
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
