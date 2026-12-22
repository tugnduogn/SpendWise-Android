package com.example.spendwise.util;

import android.view.View;

import com.example.spendwise.R;

public class ViewUtils {

    //cac dong lien nhau thanh mot the trang bo goc
    public static void setRowBackground(View view, int position, int count) {
        if (count == 1) {
            view.setBackgroundResource(R.drawable.bg_card);
        } else if (position == 0) {
            view.setBackgroundResource(R.drawable.bg_row_top);
        } else if (position == count - 1) {
            view.setBackgroundResource(R.drawable.bg_row_bottom);
        } else {
            view.setBackgroundResource(R.drawable.bg_row_middle);
        }
    }
}
