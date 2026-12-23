package com.example.spendwise.view.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.ListView;

//ListView cao bang tat ca cac dong, dat trong ScrollView de cuon cung trang
public class FullListView extends ListView {

    public FullListView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int height = MeasureSpec.makeMeasureSpec(Integer.MAX_VALUE >> 2, MeasureSpec.AT_MOST);
        super.onMeasure(widthMeasureSpec, height);
    }
}
