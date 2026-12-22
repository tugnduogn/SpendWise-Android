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
import com.example.spendwise.view.budget.BudgetActivity;

import java.util.List;

public class BudgetAdapter extends BaseAdapter {
    private final BudgetActivity context;
    private final int layout;
    private final List<CategorySpending> list;

    public BudgetAdapter(BudgetActivity context, int layout, List<CategorySpending> list) {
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
            view.setTag(holder);
        } else {
            holder = (ViewHolder) view.getTag();
        }
        ViewUtils.setRowBackground(view, i, getCount());

        CategorySpending item = list.get(i);
        long limit = item.getAmountLimit();
        long spent = item.getSpent();
        boolean over = limit > 0 && spent > limit;
        int percent = limit > 0 ? (int) Math.round(spent * 100.0 / limit) : 0;
        int color = context.getColor(over ? R.color.sw_danger : R.color.sw_income);

        holder.lblName.setText(item.getName());
        if (limit == 0) {
            holder.lblPercent.setText("Đặt hạn mức");
            holder.lblDetail.setText("Đã chi " + MoneyFormat.format(spent));
        } else {
            holder.lblPercent.setText(over ? "Vượt " + MoneyFormat.format(spent - limit) : percent + "%");
            holder.lblDetail.setText("Đã chi " + MoneyFormat.format(spent) + " / " + MoneyFormat.format(limit));
        }
        holder.lblPercent.setTextColor(limit == 0 ? context.getColor(R.color.sw_primary) : color);
        holder.prgSpent.setProgressTintList(ColorStateList.valueOf(color));
        holder.prgSpent.setProgress(Math.min(percent, 100));

        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                context.displayDialogHanMuc(item);
            }
        });
        return view;
    }
}
