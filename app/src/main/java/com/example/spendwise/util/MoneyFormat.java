package com.example.spendwise.util;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import java.text.NumberFormat;
import java.util.Locale;

public class MoneyFormat {

    //vi du 1500000 -> 1.500.000
    public static String number(long amount) {
        return NumberFormat.getInstance(Locale.forLanguageTag("vi-VN")).format(amount);
    }

    //vi du 1500000 -> 1.500.000 đ
    public static String format(long amount) {
        return number(amount) + " đ";
    }

    //lay so tu chuoi da co dau cham, chuoi rong tra ve 0
    public static long parse(String text) {
        String digits = text.replaceAll("[^0-9]", "");
        return digits.isEmpty() ? 0 : Long.parseLong(digits);
    }

    //tu them dau cham hang nghin khi go so tien
    public static void addSeparator(EditText editText) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                long value = parse(s.toString());
                String formatted = value == 0 ? "" : number(value);
                //chi sua khi khac de khong lap vo han
                if (!formatted.equals(s.toString())) {
                    s.replace(0, s.length(), formatted);
                }
            }
        });
    }
}
