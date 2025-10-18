package com.javainstitute.techmobiles.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.javainstitute.techmobiles.R;
import com.javainstitute.techmobiles.model.Brands;

import java.util.ArrayList;

public class HomeBrandAdapter extends RecyclerView.Adapter<HomeBrandAdapter.BrandViewHolder> {
    ArrayList<Brands> brandHomeArrayList;
    private OnBrandClickListener onBrandClickListener;

    public HomeBrandAdapter(ArrayList<Brands> brandHomeArrayList, OnBrandClickListener listener) {
        this.brandHomeArrayList = brandHomeArrayList;
        this.onBrandClickListener = listener;
    }

    @NonNull
    @Override
    public BrandViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View view = layoutInflater.inflate(R.layout.brand_item, parent, false);
        HomeBrandAdapter.BrandViewHolder brandViewHolder = new BrandViewHolder(view);
        return brandViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull BrandViewHolder holder, int position) {
        Brands brands = brandHomeArrayList.get(position);
        String brand = brands.getName();

        holder.textView29.setText(brand);

        if (brand.equals("Nokia")) {
            holder.imageView9.setImageResource(R.drawable.nokia);
        } else if (brand.equals("Apple")) {
            holder.imageView9.setImageResource(R.drawable.apple);
        } else if (brand.equals("Xiaomi")) {
            holder.imageView9.setImageResource(R.drawable.xiaomi);
        } else if (brand.equals("LG")) {
            holder.imageView9.setImageResource(R.drawable.lg);
        } else if (brand.equals("Samsung")) {
            holder.imageView9.setImageResource(R.drawable.samsung);
        } else if (brand.equals("Oppo")) {
            holder.imageView9.setImageResource(R.drawable.oppo);
        } else if (brand.equals("Huawei")) {
            holder.imageView9.setImageResource(R.drawable.huawei);
        } else if (brand.equals("Vivo")) {
            holder.imageView9.setImageResource(R.drawable.vivo);
        } else if (brand.equals("Google")) {
            holder.imageView9.setImageResource(R.drawable.google);
        } else if (brand.equals("All")) {
            holder.imageView9.setImageResource(R.drawable.smartphone);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                if (onBrandClickListener != null) {
                    if (brands.getName().equals("All")) {
                        onBrandClickListener.onBrandClick("All");
                    } else {
                        onBrandClickListener.onBrandClick(brands.getName());

                    }
                }
            }
        });

    }

    @Override
    public int getItemCount() {
        return brandHomeArrayList.size();
    }

    public interface OnBrandClickListener {
        void onBrandClick(String brandName);
    }

    static class BrandViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView9;
        TextView textView29;

        public BrandViewHolder(@NonNull View itemView) {
            super(itemView);

            imageView9 = itemView.findViewById(R.id.imageView9);
            textView29 = itemView.findViewById(R.id.textView29);

        }
    }
}
