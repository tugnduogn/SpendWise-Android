package com.example.spendwise.view.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.spendwise.R;
import com.example.spendwise.entity.Category;

import java.util.List;

//o tha xuong chon danh muc trong form giao dich
public class CategorySpinnerAdapter extends BaseAdapter {
    private Context context;
    private int layout;
    private List<Category> listCategory;

    public CategorySpinnerAdapter(Context context, int layout, List<Category> listCategory) {
        this.context = context;
        this.layout = layout;
        this.listCategory = listCategory;
    }

    //id cua danh muc o vi tri position, tra ve 0 neu khong co
    public int getCategoryId(int position) {
        if (position < 0 || position >= listCategory.size()) return 0;
        return listCategory.get(position).getId();
    }

    //vi tri cua danh muc co id cho truoc
    public int getPosition(int categoryId) {
        for (int i = 0; i < listCategory.size(); i++) {
            if (listCategory.get(i).getId() == categoryId) return i;
        }
        return 0;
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
        TextView lblName;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        ViewHolder holder;

        if (view == null) {
            holder = new ViewHolder();
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            view = inflater.inflate(layout, null);
            holder.lblName = view.findViewById(R.id.lblName);
            view.setTag(holder);
        } else {
            holder = (ViewHolder) view.getTag();
        }

        //thiet lap gia tri cho item tren list
        holder.lblName.setText(listCategory.get(i).getName());

        return view;
    }
}
