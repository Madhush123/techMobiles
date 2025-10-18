package com.javainstitute.techmobiles.adapter;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.javainstitute.techmobiles.R;
import com.javainstitute.techmobiles.SingleProductMainActivity;
import com.javainstitute.techmobiles.model.Products;
import com.javainstitute.techmobiles.model.SQLiteHelper;
import com.javainstitute.techmobiles.model.User;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class HomeProductAdapter extends RecyclerView.Adapter<HomeProductAdapter.HomeProductViewHolder> {
    ArrayList<Products> productHomeArrayList;
    Context context;

    public HomeProductAdapter(Context context, ArrayList<Products> productHomeArrayList) {
        this.productHomeArrayList = productHomeArrayList;
        this.context = context;
    }

    @NonNull
    @Override
    public HomeProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View view = layoutInflater.inflate(R.layout.product_item, parent, false);
        HomeProductViewHolder homeProductViewHolder = new HomeProductViewHolder(view);
        return homeProductViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull HomeProductViewHolder holder, int position) {

        Products products = productHomeArrayList.get(position);
        String productName = products.getTitle();

        int qty = products.getQuantity();
        String title = products.getTitle();

        holder.textView26.setText(productName);
        holder.textView27.setText("Rs. " + products.getPrice() + "0");
        Picasso.get().load(products.getImageUrl()).into(holder.imageView6);

        SharedPreferences sharedPreferences = context.getSharedPreferences(
                "com.javainstitute.techmobiles.data",
                Context.MODE_PRIVATE
        );

        String userJson = sharedPreferences.getString("user", null);

        Gson gson = new Gson();
        User user = gson.fromJson(userJson, User.class);

        User finalUser = user;
        holder.buttonAddToCart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (qty <= 0) {
                    Toast.makeText(context, "Product quantity is not available!", Toast.LENGTH_LONG).show();
                } else {
                    SQLiteHelper sqLiteHelper = new SQLiteHelper(context);


                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            SQLiteDatabase sqLiteDatabase = sqLiteHelper.getWritableDatabase();
                            ContentValues values = new ContentValues();

                            String productId = products.getProductId();
                            String userId = (finalUser != null) ? finalUser.getId() : "1";
                            String selection = "product_id = ? AND user_id = ?";
                            String[] selectionArgs = new String[]{productId, userId};

                            Cursor cursor = sqLiteDatabase.query("cart", new String[]{"qty"}, selection, selectionArgs, null, null, null);

                            if (cursor.moveToFirst()) {
                                int currentQty = Integer.parseInt(String.valueOf(cursor.getInt(0)));
                                if (currentQty + 1 <= qty) {
                                    values.put("qty", currentQty + 1);
                                    sqLiteDatabase.update("cart", values, "product_id = ? AND user_id = ?", selectionArgs);

                                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                                        @Override
                                        public void run() {
                                            Toast.makeText(context, "Cart product quantity is updated!", Toast.LENGTH_LONG).show();
                                        }
                                    });
                                } else {
                                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                                        @Override
                                        public void run() {
                                            Toast.makeText(context, title + " Only have " + qty + " items in stock!", Toast.LENGTH_LONG).show();
                                        }
                                    });

                                }
                            } else {

                                values.put("user_id", userId);
                                values.put("product_id", productId);
                                values.put("title", products.getTitle());
                                values.put("price", String.valueOf(products.getPrice()));
                                values.put("qty", 1);
                                values.put("imageUrl", products.getImageUrl());
                                sqLiteDatabase.insert("cart", null, values);

                                new Handler(Looper.getMainLooper()).post(new Runnable() {
                                    @Override
                                    public void run() {
                                        Toast.makeText(context, "Product added to the cart", Toast.LENGTH_LONG).show();
                                        Intent intent = new Intent("com.javainstitute.techmobiles.UPDATE_CART_COUNT");
                                        context.sendBroadcast(intent);
                                    }
                                });

                            }

                            cursor.close();
                            sqLiteDatabase.close();


                        }

                    }).start();

                }
            }


        });

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, SingleProductMainActivity.class);
                intent.putExtra("productId", products.getProductId());
                intent.putExtra("userId", products.getUserId());
                intent.putExtra("title", products.getTitle());
                intent.putExtra("description", products.getDescription());
                intent.putExtra("price", String.valueOf(products.getPrice()));
                intent.putExtra("brand", products.getBrand());
                intent.putExtra("memory", products.getMemory());
                intent.putExtra("storage", products.getStorage());
                intent.putExtra("condition", products.getCondition());
                intent.putExtra("quantity", String.valueOf(products.getQuantity()));
                intent.putExtra("imageUrl", products.getImageUrl());
                context.startActivity(intent);
            }
        });

    }

    @Override
    public int getItemCount() {
        return productHomeArrayList.size();
    }

    public void updateList(ArrayList<Products> filteredProductList) {
        productHomeArrayList.clear();
        productHomeArrayList.addAll(filteredProductList);
        notifyDataSetChanged();
    }

    static class HomeProductViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView6;
        TextView textView26;
        TextView textView27;
        Button buttonAddToCart;

        public HomeProductViewHolder(@NonNull View itemView) {
            super(itemView);

            imageView6 = itemView.findViewById(R.id.imageView10);
            textView26 = itemView.findViewById(R.id.textView30);
            textView27 = itemView.findViewById(R.id.textView31);
            buttonAddToCart = itemView.findViewById(R.id.buttonAddToCart);

        }
    }
}

