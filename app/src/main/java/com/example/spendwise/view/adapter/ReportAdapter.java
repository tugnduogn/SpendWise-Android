package com.example.spendwise.view.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.example.spendwise.R;
import com.example.spendwise.entity.CategorySpending;
import com.example.spendwise.util.MoneyFormat;
import com.example.spendwise.util.ViewUtils;

import java.util.List;

//ti le chi theo tung danh muc
public class ReportAdapter extends BaseAdapter {
    private final Context context;
    private final int layout;
    private final List<CategorySpending> list;

    public ReportAdapter(Context context, int layout, List<CategorySpending> list) {
        this.context = context;
        this.layout = layout;
        this.list = list;
    }

    @Override
    public int getCount() {
        return list.size();
    }

    @Override
    public Object getItem(int i) {
        return list.get(i);
    }

    @Override
    public long getItemId(int i) {
        return list.get(i).getCategoryId();
    }

    @Override
    public boolean isEnabled(int position) {
        return false;
    }

    private static class ViewHolder {
        TextView lblName, lblPercent, lblDetail;
        ProgressBar prgSpent;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        ViewHolder holder;
        if (view == null) {
            holder = new ViewHolder();
            view = LayoutInflater.from(context).inflate(layout, viewGroup, false);
            holder.lblName = view.findViewById(R.id.lblName);
            holder.lblPercent = view.findViewById(R.id.lblPercent);
            holder.lblDetail = view.findViewById(R.id.lblDetail);
            holder.prgSpent = view.findViewById(R.id.prgSpent);
            holder.lblDetail.setVisibility(View.GONE);
            view.setTag(holder);
        } else {
            holder = (ViewHolder) view.getTag();
        }
        ViewUtils.setRowBackground(view, i, getCount());

        long total = 0;
        for (CategorySpending item : list) {
            total += item.getSpent();
        }
        CategorySpending item = list.get(i);
        int percent = total > 0 ? (int) Math.round(item.getSpent() * 100.0 / total) : 0;

        holder.lblName.setText(item.getName());
        holder.lblPercent.setText(MoneyFormat.format(item.getSpent()) + " (" + percent + "%)");
        holder.prgSpent.setProgressTintList(ColorStateList.valueOf(context.getColor(R.color.sw_primary)));
        holder.prgSpent.setProgress(percent);
        return view;
    }
}
