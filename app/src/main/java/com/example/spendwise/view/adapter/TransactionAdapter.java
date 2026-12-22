package com.example.spendwise.view.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.spendwise.R;
import com.example.spendwise.entity.Category;
import com.example.spendwise.entity.Transaction;
import com.example.spendwise.util.CategoryIcon;
import com.example.spendwise.util.DateUtils;
import com.example.spendwise.util.MoneyFormat;
import com.example.spendwise.util.ViewUtils;
import com.example.spendwise.view.home.MainActivity;

import java.util.List;

public class TransactionAdapter extends BaseAdapter {
    private final MainActivity context;
    private final int layout;
    private final List<Transaction> listTransaction;

    public TransactionAdapter(MainActivity context, int layout, List<Transaction> listTransaction) {
        this.context = context;
        this.layout = layout;
        this.listTransaction = listTransaction;
    }

    @Override
    public int getCount() {
        return listTransaction.size();
    }

    @Override
    public Object getItem(int i) {
        return listTransaction.get(i);
    }

    @Override
    public long getItemId(int i) {
        return listTransaction.get(i).getId();
    }

    private static class ViewHolder {
        ImageView imgIcon;
        TextView lblName, lblNote, lblValue;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        ViewHolder holder;

        if (view == null) {
            holder = new ViewHolder();
            view = LayoutInflater.from(context).inflate(layout, viewGroup, false);
            holder.imgIcon = view.findViewById(R.id.imgIcon);
            holder.lblName = view.findViewById(R.id.lblName);
            holder.lblNote = view.findViewById(R.id.lblNote);
            holder.lblValue = view.findViewById(R.id.lblValue);
            view.setTag(holder);
        } else {
            holder = (ViewHolder) view.getTag();
        }
        ViewUtils.setRowBackground(view, i, getCount());

        //thiet lap gia tri cho item tren list
        Transaction transaction = listTransaction.get(i);
        String category = context.getCategoryName(transaction.getCategoryId());
        boolean income = transaction.getType() == Category.TYPE_INCOME;

        holder.imgIcon.setImageResource(CategoryIcon.get(category));
        holder.lblName.setText(transaction.getNote().isEmpty() ? category : transaction.getNote());
        holder.lblNote.setText(category + ", " + DateUtils.formatShort(transaction.getDate()));
        holder.lblValue.setText((income ? "+" : "-") + MoneyFormat.format(transaction.getAmount()));
        holder.lblValue.setTextColor(context.getColor(income ? R.color.sw_income : R.color.sw_text));

        //bam vao dong de sua hoac xoa
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                context.displayDialogCapNhat(transaction);
            }
        });

        return view;
    }
}
