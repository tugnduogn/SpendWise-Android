package com.example.spendwise.model;

import android.content.Context;

import com.example.spendwise.entity.Category;
import com.example.spendwise.entity.Transaction;

import java.util.Calendar;

//tai khoan demo de trinh bay: vinh@gmail.com / 12345678, du lieu T7 - T12/2026
public class DemoData {

    public static final String EMAIL = "vinh@gmail.com";
    public static final String PASSWORD = "12345678";

    private final UserModel userModel;
    private final CategoryModel categoryModel;
    private final TransactionModel transactionModel;
    private int userId;

    private DemoData(Context context) {
        userModel = new UserModel(context);
        categoryModel = new CategoryModel(context);
        transactionModel = new TransactionModel(context);
    }

    //chi tao khi chua co tai khoan demo
    public static void create(Context context) {
        DemoData demo = new DemoData(context);
        if (demo.userModel.register(EMAIL, PASSWORD, "Nguyễn Thành Vinh")) {
            demo.userId = demo.userModel.getByEmail(EMAIL).getId();
            demo.themGiaoDich();
            demo.themNganSach(context);
        }
    }

    private void themGiaoDich() {
        //thang 7 -> 10: tong thu, tong chi theo nghin dong
        int[][] months = {{7, 8200, 5100}, {8, 8000, 6300}, {9, 8500, 4800}, {10, 9000, 7200}};
        for (int[] m : months) {
            them("Lương", "Lương tháng", m[1], m[0], 5, 9);
            them("Ăn uống", "Tiền ăn", m[2] * 4 / 10, m[0], 10, 12);
            them("Hóa đơn", "Tiền nhà, điện nước", m[2] * 3 / 10, m[0], 12, 8);
            them("Mua sắm", "Đồ dùng", m[2] * 3 / 10, m[0], 18, 19);
        }

        //thang 11: chi vuot thu 600.000
        them("Lương", "Lương tháng", 8000, 11, 5, 9);
        them("Ăn uống", "Tiền ăn", 2000, 11, 10, 12);
        them("Hóa đơn", "Tiền nhà, điện nước", 1490, 11, 12, 8);
        them("Giải trí", "Du lịch cuối tuần", 1000, 11, 15, 8);
        them("Ăn uống", "Lẩu với bạn", 320, 11, 29, 19);
        them("Mua sắm", "Áo khoác", 890, 11, 30, 10);
        them("Di chuyển", "Vé máy bay về Tết", 2900, 11, 30, 20);

        //thang 12: thu 9.500.000, chi 4.300.000
        them("Lương", "Lương tháng", 6000, 12, 5, 9);
        them("Làm thêm", "Gia sư", 3300, 12, 10, 18);
        them("Hóa đơn", "Tiền nhà, điện nước", 980, 12, 8, 8);
        them("Ăn uống", "Tiền ăn", 1595, 12, 12, 12);
        them("Di chuyển", "Đổ xăng", 288, 12, 14, 7);
        them("Mua sắm", "Đồ dùng", 500, 12, 16, 17);
        them("Giải trí", "Xem phim", 210, 12, 18, 20);
        them("Được cho", "Mẹ cho", 200, 12, 21, 8);
        them("Mua sắm", "Mua giày", 650, 12, 21, 18);
        them("Di chuyển", "Grab đi học", 32, 12, 22, 7);
        them("Ăn uống", "Ăn trưa", 45, 12, 22, 12);
    }

    private void themNganSach(Context context) {
        new BudgetMonthModel(context).setBudget(userId, 6000000, 12, 2026);
        BudgetCategoriesModel budget = new BudgetCategoriesModel(context);
        budget.setAmount(userId, timDanhMuc("Ăn uống").getId(), 2000000, 12, 2026);
        budget.setAmount(userId, timDanhMuc("Di chuyển").getId(), 500000, 12, 2026);
        budget.setAmount(userId, timDanhMuc("Mua sắm").getId(), 1000000, 12, 2026);
        budget.setAmount(userId, timDanhMuc("Hóa đơn").getId(), 1200000, 12, 2026);
        budget.setAmount(userId, timDanhMuc("Giải trí").getId(), 500000, 12, 2026);
    }

    private Category timDanhMuc(String name) {
        for (Category category : categoryModel.getAll(userId)) {
            if (category.getName().equals(name)) {
                return category;
            }
        }
        throw new IllegalStateException(name);
    }

    //thousands: so tien tinh theo nghin dong, nam 2026
    private void them(String categoryName, String note, long thousands, int month, int day, int hour) {
        Category category = timDanhMuc(categoryName);
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(2026, month - 1, day, hour, 0);
        transactionModel.insert(new Transaction(0, userId, category.getId(), thousands * 1000,
                category.getType(), note, c.getTimeInMillis()));
    }
}
