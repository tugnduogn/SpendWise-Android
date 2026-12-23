package com.example.spendwise.view.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.GridView;

//GridView hien du tat ca cac o de dat duoc trong ScrollView
public class FullGridView extends GridView {

    public FullGridView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int spec = MeasureSpec.makeMeasureSpec(Integer.MAX_VALUE >> 2, MeasureSpec.AT_MOST);
        super.onMeasure(widthMeasureSpec, spec);
    }
}
