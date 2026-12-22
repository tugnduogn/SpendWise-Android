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
import com.example.spendwise.util.CategoryIcon;

import java.util.List;

//o chon danh muc trong form giao dich
public class CategoryGridAdapter extends BaseAdapter {
    private final Context context;
    private final int layout;
    private final List<Category> list;
    private int selectedId;

    public CategoryGridAdapter(Context context, int layout, List<Category> list) {
        this.context = context;
        this.layout = layout;
        this.list = list;
    }

    public int getSelectedId() {
        return selectedId;
    }

    public void setSelectedId(int selectedId) {
        this.selectedId = selectedId;
        notifyDataSetChanged();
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
        return list.get(i).getId();
    }

    private static class ViewHolder {
        ImageView imgIcon;
        TextView lblName;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        ViewHolder holder;
        if (view == null) {
            holder = new ViewHolder();
            view = LayoutInflater.from(context).inflate(layout, viewGroup, false);
            holder.imgIcon = view.findViewById(R.id.imgIcon);
            holder.lblName = view.findViewById(R.id.lblName);
            view.setTag(holder);
        } else {
            holder = (ViewHolder) view.getTag();
        }

        Category category = list.get(i);
        holder.lblName.setText(category.getName());
        holder.imgIcon.setImageResource(CategoryIcon.get(category.getName()));
        view.setActivated(category.getId() == selectedId);
        return view;
    }
}
