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

import java.util.List;

//ti le chi theo tung danh muc
public class ReportAdapter extends BaseAdapter {
    private Context context;
    private int layout;
    private List<CategorySpending> listReport;

    public ReportAdapter(Context context, int layout, List<CategorySpending> listReport) {
        this.context = context;
        this.layout = layout;
        this.listReport = listReport;
    }

    @Override
    public int getCount() {
        return this.listReport.size();
    }

    @Override
    public Object getItem(int i) {
        return null;
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    //dong bao cao khong bam duoc
    @Override
    public boolean isEnabled(int position) {
        return false;
    }

    private class ViewHolder {
        TextView lblName, lblPercent, lblDetail;
        ProgressBar prgSpent;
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
            //dung chung layout voi ngan sach, bao cao khong sua duoc nen an but chi
            view.findViewById(R.id.imgEdit).setVisibility(View.GONE);
            view.setTag(holder);
        } else {
            holder = (ViewHolder) view.getTag();
        }

        long total = 0;
        for (CategorySpending item : listReport) {
            total += item.getSpent();
        }

        //thiet lap gia tri cho item tren list
        CategorySpending item = listReport.get(i);
        int percent = total > 0 ? (int) Math.round(item.getSpent() * 100.0 / total) : 0;

        holder.lblName.setText(item.getName());
        holder.lblPercent.setText(MoneyFormat.format(item.getSpent()));
        holder.lblDetail.setVisibility(View.GONE);
        holder.prgSpent.setProgressTintList(ColorStateList.valueOf(context.getColor(R.color.sw_primary)));
        holder.prgSpent.setProgress(percent);

        return view;
    }
}
