package com.example.spendwise.util;

import com.example.spendwise.R;

import java.util.Locale;

//chon icon theo ten danh muc
public class CategoryIcon {

    public static int get(String name) {
        String s = name.toLowerCase(new Locale("vi"));
        if (s.contains("ăn")) return R.drawable.ic_food;
        if (s.contains("di chuyển") || s.contains("xe")) return R.drawable.ic_bus;
        if (s.contains("mua")) return R.drawable.ic_bag;
        if (s.contains("hóa đơn")) return R.drawable.ic_bill;
        if (s.contains("giải trí")) return R.drawable.ic_play;
        if (s.contains("cho") || s.contains("thưởng")) return R.drawable.ic_gift;
        if (s.contains("lương") || s.contains("làm thêm")) return R.drawable.ic_money;
        return R.drawable.ic_tag;
    }
}
