package com.example.spendwise.model;

import android.database.Cursor;
import android.database.DatabaseUtils;

import com.example.spendwise.util.PasswordUtils;

import java.util.Calendar;

//tai khoan demo de trinh bay: vinh@gmail.com / 12345678, du lieu T7 - T12/2026
public class DemoData {

    //tai khoan moi co san mot so danh muc de dung ngay
    public static void themDanhMucMacDinh(Database database, int userId) {
        String[] expense = {"Ăn uống", "Di chuyển", "Mua sắm", "Hóa đơn", "Giải trí"};
        String[] income = {"Lương", "Làm thêm", "Được cho"};
        for (String name : expense) {
            database.executeSQL("insert into categories(user_id, name, type) values(" + userId + ", '" + name + "', 0)");
        }
        for (String name : income) {
            database.executeSQL("insert into categories(user_id, name, type) values(" + userId + ", '" + name + "', 1)");
        }
    }

    //chi tao khi chua co tai khoan demo
    public static void create(Database database) {
        String email = "vinh@gmail.com";
        if (timId(database, "select id from users where email = '" + email + "'") != 0) {
            return;
        }
        database.executeSQL("insert into users(email, full_name, password_hash) values('" + email + "', " +
                "'Nguyễn Thành Vinh', '" + PasswordUtils.hash("12345678") + "')");
        int userId = timId(database, "select id from users where email = '" + email + "'");
        themDanhMucMacDinh(database, userId);

        //thang 7 -> 10: tong thu, tong chi theo nghin dong
        int[][] months = {{7, 8200, 5100}, {8, 8000, 6300}, {9, 8500, 4800}, {10, 9000, 7200}};
        for (int[] m : months) {
            them(database, userId, "Lương", "Lương tháng", m[1], m[0], 5, 9);
            them(database, userId, "Ăn uống", "Tiền ăn", m[2] * 4 / 10, m[0], 10, 12);
            them(database, userId, "Hóa đơn", "Tiền nhà, điện nước", m[2] * 3 / 10, m[0], 12, 8);
            them(database, userId, "Mua sắm", "Đồ dùng", m[2] * 3 / 10, m[0], 18, 19);
        }
        //thang 11: chi vuot thu 600.000
        them(database, userId, "Lương", "Lương tháng", 8000, 11, 5, 9);
        them(database, userId, "Ăn uống", "Tiền ăn", 2000, 11, 10, 12);
        them(database, userId, "Hóa đơn", "Tiền nhà, điện nước", 1490, 11, 12, 8);
        them(database, userId, "Giải trí", "Du lịch cuối tuần", 1000, 11, 15, 8);
        them(database, userId, "Ăn uống", "Lẩu với bạn", 320, 11, 29, 19);
        them(database, userId, "Mua sắm", "Áo khoác", 890, 11, 30, 10);
        them(database, userId, "Di chuyển", "Vé máy bay về Tết", 2900, 11, 30, 20);
        //thang 12: thu 9.500.000, chi 4.300.000
        them(database, userId, "Lương", "Lương tháng", 6000, 12, 5, 9);
        them(database, userId, "Làm thêm", "Gia sư", 3300, 12, 10, 18);
        them(database, userId, "Hóa đơn", "Tiền nhà, điện nước", 980, 12, 8, 8);
        them(database, userId, "Ăn uống", "Tiền ăn", 1595, 12, 12, 12);
        them(database, userId, "Di chuyển", "Đổ xăng", 288, 12, 14, 7);
        them(database, userId, "Mua sắm", "Đồ dùng", 500, 12, 16, 17);
        them(database, userId, "Giải trí", "Xem phim", 210, 12, 18, 20);
        them(database, userId, "Được cho", "Mẹ cho", 200, 12, 21, 8);
        them(database, userId, "Mua sắm", "Mua giày", 650, 12, 21, 18);
        them(database, userId, "Di chuyển", "Grab đi học", 32, 12, 22, 7);
        them(database, userId, "Ăn uống", "Ăn trưa", 45, 12, 22, 12);

        //ngan sach thang 12
        database.executeSQL("insert into budget_month(user_id, amount_limit, month, year) values(" +
                userId + ", 6000000, 12, 2026)");
        datHanMuc(database, userId, "Ăn uống", 2000000);
        datHanMuc(database, userId, "Di chuyển", 500000);
        datHanMuc(database, userId, "Mua sắm", 1000000);
        datHanMuc(database, userId, "Hóa đơn", 1200000);
        datHanMuc(database, userId, "Giải trí", 500000);
    }

    //tra ve cot id cua dong dau tien, 0 neu khong co
    private static int timId(Database database, String sql) {
        Cursor rs = database.retrieveData(sql);
        int id = 0;
        if (rs.moveToNext()) {
            id = rs.getInt(0);
        }
        rs.close();
        return id;
    }

    private static int timDanhMuc(Database database, int userId, String name) {
        return timId(database, "select id from categories where user_id = " + userId +
                " and name = " + DatabaseUtils.sqlEscapeString(name));
    }

    private static void datHanMuc(Database database, int userId, String name, long amount) {
        database.executeSQL("insert into budgets(user_id, category_id, amount_limit, month, year) values(" +
                userId + ", " + timDanhMuc(database, userId, name) + ", " + amount + ", 12, 2026)");
    }

    //thousands: so tien tinh theo nghin dong, nam 2026
    private static void them(Database database, int userId, String categoryName, String note,
                             long thousands, int month, int day, int hour) {
        int categoryId = timDanhMuc(database, userId, categoryName);
        int type = categoryName.equals("Lương") || categoryName.equals("Làm thêm")
                || categoryName.equals("Được cho") ? 1 : 0;
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(2026, month - 1, day, hour, 0);
        database.executeSQL("insert into transactions(user_id, category_id, amount, type, note, date) values(" +
                userId + ", " + categoryId + ", " + thousands * 1000 + ", " + type + ", '" + note + "', " +
                c.getTimeInMillis() + ")");
    }
}
