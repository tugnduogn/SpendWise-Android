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
import com.example.spendwise.util.DateUtils;
import com.example.spendwise.util.MoneyFormat;
import com.example.spendwise.view.home.MainActivity;

import java.util.List;

public class TransactionAdapter extends BaseAdapter {
    private MainActivity context;
    private int layout;
    private List<Transaction> listTransaction;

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
        return null;
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    private class ViewHolder {
        TextView lblName, lblNote, lblValue;
        ImageView imgEdit, imgDelete;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        ViewHolder holder;

        if (view == null) {
            holder = new ViewHolder();
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            view = inflater.inflate(layout, null);
            holder.lblName = view.findViewById(R.id.lblName);
            holder.lblNote = view.findViewById(R.id.lblNote);
            holder.lblValue = view.findViewById(R.id.lblValue);
            holder.imgEdit = view.findViewById(R.id.imgEdit);
            holder.imgDelete = view.findViewById(R.id.imgDelete);
            view.setTag(holder);
        } else {
            holder = (ViewHolder) view.getTag();
        }

        //thiet lap gia tri cho item tren list
        Transaction transaction = listTransaction.get(i);
        String name = context.getCategoryName(transaction.getCategoryId());
        String date = DateUtils.format(transaction.getDate());
        boolean income = transaction.getType() == Category.TYPE_INCOME;

        holder.lblName.setText(name);
        holder.lblNote.setText(transaction.getNote().isEmpty()
                ? date : date + " - " + transaction.getNote());
        holder.lblValue.setText((income ? "+" : "-") + MoneyFormat.format(transaction.getAmount()));
        holder.lblValue.setTextColor(context.getColor(income ? R.color.sw_income : R.color.sw_expense));

        //xu ly event cho Image Edit cho tung dong
        holder.imgEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                context.displayDialogCapNhat(transaction);
            }
        });

        //xu ly event cho Image Delete cho tung dong
        holder.imgDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                context.displayDialogXoa(transaction.getId(), name);
            }
        });

        return view;
    }
}
