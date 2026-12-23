package com.example.spendwise.view.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.spendwise.R;
import com.example.spendwise.entity.Transaction;
import com.example.spendwise.util.DateUtils;
import com.example.spendwise.util.MoneyFormat;
import com.example.spendwise.view.home.MainActivity;
import com.example.spendwise.view.home.SuaTransactionActivity;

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
        return this.listTransaction.size();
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
            view.setTag(holder);
        } else {
            holder = (ViewHolder) view.getTag();
        }

        //thiet lap gia tri cho item tren list
        Transaction transaction = listTransaction.get(i);

        //lay ve thong tin cua ban ghi
        int id = transaction.getId();
        int categoryId = transaction.getCategoryId();
        long amount = transaction.getAmount();
        int type = transaction.getType();
        String note = transaction.getNote();
        long date = transaction.getDate();
        String category = context.getCategoryName(categoryId);

        holder.lblName.setText(note.equals("") ? category : note);
        holder.lblNote.setText(category + ", " + DateUtils.formatShort(date));
        holder.lblValue.setText((type == 1 ? "+" : "-") + MoneyFormat.format(amount));
        holder.lblValue.setTextColor(context.getColor(type == 1 ? R.color.sw_income : R.color.sw_text));

        //xu ly event khi bam vao tung dong
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //mo man sua giao dich, gui kem thong tin cua dong duoc chon
                Intent it = new Intent(context, SuaTransactionActivity.class);
                it.putExtra("id", id);
                it.putExtra("categoryId", categoryId);
                it.putExtra("amount", amount);
                it.putExtra("type", type);
                it.putExtra("note", note);
                it.putExtra("date", date);
                context.startActivity(it);
            }
        });

        return view;
    }
}
