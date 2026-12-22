package com.example.spendwise.util;

import java.text.NumberFormat;
import java.util.Locale;

public class MoneyFormat {

    //vi du 1500000 -> 1.500.000 đ
    public static String format(long amount) {
        return NumberFormat.getInstance(Locale.forLanguageTag("vi-VN")).format(amount) + " đ";
    }
}
