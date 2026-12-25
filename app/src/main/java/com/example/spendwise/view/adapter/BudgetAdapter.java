package com.example.spendwise.view.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.example.spendwise.R;
import com.example.spendwise.entity.CategorySpending;
import com.example.spendwise.util.MoneyFormat;
import com.example.spendwise.view.budget.BudgetActivity;

import java.util.List;

public class BudgetAdapter extends BaseAdapter {
    private BudgetActivity context;
    private int layout;
    private List<CategorySpending> listBudget;

    public BudgetAdapter(BudgetActivity context, int layout, List<CategorySpending> listBudget) {
        this.context = context;
        this.layout = layout;
        this.listBudget = listBudget;
    }

    @Override
    public int getCount() {
        return this.listBudget.size();
    }

    @Override
    public Object getItem(int i) {
        return null;
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    private class ViewHolder {
        TextView lblName, lblPercent, lblDetail;
        ProgressBar prgSpent;
        ImageView imgEdit;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        ViewHolder holder;

        if (view == null) {
            holder = new ViewHolder();
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            view = inflater.inflate(layout, null);
            holder.lblName = view.findViewById(R.id.lblName);
            holder.lblPercent = view.findViewById(R.id.lblPercent);
            holder.lblDetail = view.findViewById(R.id.lblDetail);
            holder.prgSpent = view.findViewById(R.id.prgSpent);
            holder.imgEdit = view.findViewById(R.id.imgEdit);
            view.setTag(holder);
        } else {
            holder = (ViewHolder) view.getTag();
        }

        //thiet lap gia tri cho item tren list
        CategorySpending item = listBudget.get(i);

        //lay ve thong tin cua ban ghi
        int categoryId = item.getCategoryId();
        String name = item.getName();
        long limit = item.getAmountLimit();
        long spent = item.getSpent();

        boolean over = limit > 0 && spent > limit;
        int percent = limit > 0 ? (int) Math.round(spent * 100.0 / limit) : 0;
        int color = context.getColor(over ? R.color.sw_danger : R.color.sw_income);

        holder.lblName.setText(name);
        if (limit == 0) {
            holder.lblPercent.setText("Đặt hạn mức");
            holder.lblDetail.setText("Đã chi " + MoneyFormat.format(spent));
        } else {
            holder.lblPercent.setText(over ? "Vượt " + MoneyFormat.format(spent - limit) : "");
            holder.lblDetail.setText("Đã chi " + MoneyFormat.format(spent) + " / " + MoneyFormat.format(limit));
        }
        holder.lblPercent.setTextColor(limit == 0 ? context.getColor(R.color.sw_primary) : color);
        holder.prgSpent.setProgressTintList(ColorStateList.valueOf(color));
        holder.prgSpent.setProgress(Math.min(percent, 100));

        //bam vao but chi hoac ca dong deu sua duoc han muc
        View.OnClickListener suaHanMuc = new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                context.moManHanMuc(categoryId, name, limit);
            }
        };
        holder.imgEdit.setOnClickListener(suaHanMuc);
        view.setOnClickListener(suaHanMuc);

        return view;
    }
}
