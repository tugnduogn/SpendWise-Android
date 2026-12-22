package com.example.spendwise.view.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.spendwise.R;
import com.example.spendwise.entity.Category;
import com.example.spendwise.util.CategoryIcon;
import com.example.spendwise.util.ViewUtils;
import com.example.spendwise.view.category.CategoryActivity;

import java.util.List;

public class CategoryAdapter extends BaseAdapter {
    private final CategoryActivity context;
    private final int layout;
    private final List<Category> listCategory;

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
        return listCategory.get(i);
    }

    @Override
    public long getItemId(int i) {
        return listCategory.get(i).getId();
    }

    private static class ViewHolder {
        TextView lblName;
        ImageView imgIcon, imgEdit, imgDelete;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        ViewHolder holder;

        if (view == null) {
            holder = new ViewHolder();
            view = LayoutInflater.from(context).inflate(layout, viewGroup, false);
            holder.imgIcon = view.findViewById(R.id.imgIcon);
            holder.lblName = view.findViewById(R.id.lblName);
            holder.imgEdit = view.findViewById(R.id.imgEdit);
            holder.imgDelete = view.findViewById(R.id.imgDelete);
            view.setTag(holder);
        } else {
            holder = (ViewHolder) view.getTag();
        }
        ViewUtils.setRowBackground(view, i, getCount());

        //thiet lap gia tri cho item tren list
        Category category = listCategory.get(i);
        holder.lblName.setText(category.getName());
        holder.imgIcon.setImageResource(CategoryIcon.get(category.getName()));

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
