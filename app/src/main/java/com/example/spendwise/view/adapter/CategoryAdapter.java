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
import com.example.spendwise.view.category.CategoryActivity;

import java.util.List;

public class CategoryAdapter extends BaseAdapter {
    private CategoryActivity context;
    private int layout;
    private List<Category> listCategory;

    public CategoryAdapter(CategoryActivity context, int layout, List<Category> listCategory) {
        this.context = context;
        this.layout = layout;
        this.listCategory = listCategory;
    }

    @Override
    public int getCount() {
        return listCategory.size();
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
        TextView lblName, lblType;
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
            holder.lblType = view.findViewById(R.id.lblType);
            holder.imgEdit = view.findViewById(R.id.imgEdit);
            holder.imgDelete = view.findViewById(R.id.imgDelete);
            view.setTag(holder);
        } else {
            holder = (ViewHolder) view.getTag();
        }

        //thiet lap gia tri cho item tren list
        Category category = listCategory.get(i);
        holder.lblName.setText(category.getName());
        boolean income = category.getType() == Category.TYPE_INCOME;
        holder.lblType.setText(income ? "Thu nhập" : "Chi tiêu");
        holder.lblType.setTextColor(context.getColor(income ? R.color.sw_income : R.color.sw_expense));

        //xu ly event cho Image Edit cho tung dong
        holder.imgEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                context.displayDialogCapNhat(category);
            }
        });

        //xu ly event cho Image Delete cho tung dong
        holder.imgDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                context.displayDialogXoa(category.getId(), category.getName());
            }
        });

        return view;
    }
}
