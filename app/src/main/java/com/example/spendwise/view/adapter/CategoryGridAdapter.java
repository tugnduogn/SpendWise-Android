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
    private Context context;
    private int layout;
    private List<Category> listCategory;
    private int selectedId;

    public CategoryGridAdapter(Context context, int layout, List<Category> listCategory) {
        this.context = context;
        this.layout = layout;
        this.listCategory = listCategory;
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
        return this.listCategory.size();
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
        ImageView imgIcon;
        TextView lblName;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        ViewHolder holder;

        if (view == null) {
            holder = new ViewHolder();
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            view = inflater.inflate(layout, null);
            holder.imgIcon = view.findViewById(R.id.imgIcon);
            holder.lblName = view.findViewById(R.id.lblName);
            view.setTag(holder);
        } else {
            holder = (ViewHolder) view.getTag();
        }

        //thiet lap gia tri cho item tren list
        Category category = listCategory.get(i);
        holder.lblName.setText(category.getName());
        holder.imgIcon.setImageResource(CategoryIcon.get(category.getName()));
        view.setActivated(category.getId() == selectedId);

        return view;
    }
}
