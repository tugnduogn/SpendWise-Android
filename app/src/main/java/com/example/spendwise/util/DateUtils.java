package com.example.spendwise.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DateUtils {

    public static String format(long millis) {
        return format(millis, "dd/MM/yyyy");
    }

    public static String formatShort(long millis) {
        return format(millis, "dd/MM");
    }

    public static String format(long millis, String pattern) {
        return new SimpleDateFormat(pattern, Locale.getDefault()).format(new Date(millis));
    }
}
