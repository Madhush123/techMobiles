package com.javainstitute.techmobiles.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.javainstitute.techmobiles.R;
import com.javainstitute.techmobiles.SingleProductMyProductsActivity;
import com.javainstitute.techmobiles.model.Products;
import com.squareup.picasso.Picasso;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class MyProductsAdapter extends RecyclerView.Adapter<MyProductsAdapter.MyProductsViewHolder> {
    ArrayList<Products> myProductsArrayList;
    Context context;

    public MyProductsAdapter(Context context, ArrayList<Products> myProductsArrayList) {
        this.myProductsArrayList = myProductsArrayList;
        this.context = context;
    }

    @NonNull
    @Override
    public MyProductsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View view = layoutInflater.inflate(R.layout.my_products_item, parent, false);
        MyProductsAdapter.MyProductsViewHolder myProductsViewHolder = new MyProductsAdapter.MyProductsViewHolder(view);
        return myProductsViewHolder;
    }


    @Override
    public void onBindViewHolder(@NonNull MyProductsViewHolder holder, int position) {
        Products products = myProductsArrayList.get(position);
        String productName = products.getTitle();
        String status = products.getStatus();
        Date date = products.getDate();

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MMM dd, yyyy");
        String dateStr = simpleDateFormat.format(date);

        holder.textViewMyProductTitle.setText(productName);
        holder.textViewMyProductPrice.setText("Rs: " + products.getPrice() + "0");

        if (status.equals("Approved") || status.equals("Disabled") || status.equals("Enabled")) {
            holder.textViewMyProductStatus.setText("Approved");
            holder.textViewMyProductStatus.setTextColor(context.getResources().getColor(R.color.color1));
        } else if (status.equals("Not Approved")) {
            holder.textViewMyProductStatus.setText("Not Approved");
            holder.textViewMyProductStatus.setTextColor(context.getResources().getColor(R.color.color6));
        } else {
            holder.textViewMyProductStatus.setText("Rejected");
            holder.textViewMyProductStatus.setTextColor(context.getResources().getColor(R.color.color3));
        }

        Picasso.get().load(products.getImageUrl()).into(holder.imageViewMyProducts);

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, SingleProductMyProductsActivity.class);
                intent.putExtra("productId", products.getProductId());
                intent.putExtra("title", products.getTitle());
                intent.putExtra("description", products.getDescription());
                intent.putExtra("price", String.valueOf(products.getPrice()));
                intent.putExtra("brand", products.getBrand());
                intent.putExtra("memory", products.getMemory());
                intent.putExtra("storage", products.getStorage());
                intent.putExtra("condition", products.getCondition());
                intent.putExtra("quantity", String.valueOf(products.getQuantity()));
                intent.putExtra("status", products.getStatus());
                intent.putExtra("date", dateStr);
                intent.putExtra("imageUrl", products.getImageUrl());
                context.startActivity(intent);
            }
        });

    }

    @Override
    public int getItemCount() {
        return myProductsArrayList.size();
    }

    static class MyProductsViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewMyProducts;
        TextView textViewMyProductPrice;
        TextView textViewMyProductTitle;
        TextView textViewMyProductStatus;

        public MyProductsViewHolder(@NonNull View itemView) {
            super(itemView);

            textViewMyProductTitle = itemView.findViewById(R.id.textViewMyProductTitle);
            textViewMyProductPrice = itemView.findViewById(R.id.textViewMyProductPrice);
            textViewMyProductStatus = itemView.findViewById(R.id.textViewMyProductStatus);
            imageViewMyProducts = itemView.findViewById(R.id.imageViewMyProducts);

        }
    }


}
