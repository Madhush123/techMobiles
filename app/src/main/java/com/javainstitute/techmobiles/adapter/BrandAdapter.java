package com.javainstitute.techmobiles.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.javainstitute.techmobiles.R;
import com.javainstitute.techmobiles.model.Brands;

import java.util.List;

public class BrandAdapter extends ArrayAdapter<Brands> {

    List<Brands> brandDataArrayList;
    int layout;

    public BrandAdapter(@NonNull Context context, int resource, @NonNull List<Brands> objects) {
        super(context, resource, objects);
        brandDataArrayList = objects;
        layout = resource;
    }

    @Override
    public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {

        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View view = layoutInflater.inflate(layout, parent, false);
        ImageView imageView = view.findViewById(R.id.imageView7);
        TextView textView = view.findViewById(R.id.textView9);

        Brands brandData = brandDataArrayList.get(position);
        imageView.setImageResource(brandData.getBrandResourceId());
        textView.setText(brandData.getName());

        return view;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        return getDropDownView(position, convertView, parent);
    }

}
