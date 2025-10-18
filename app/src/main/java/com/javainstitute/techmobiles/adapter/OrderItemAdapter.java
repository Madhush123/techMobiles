package com.javainstitute.techmobiles.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.javainstitute.techmobiles.R;
import com.javainstitute.techmobiles.model.OrderItem;

import java.util.ArrayList;

public class OrderItemAdapter extends RecyclerView.Adapter<OrderItemAdapter.OrderItemsViewHolder> {
    ArrayList<OrderItem> orderItemArrayList;
    Context context;

    public OrderItemAdapter(Context context, ArrayList<OrderItem> orderItemArrayList) {
        this.orderItemArrayList = orderItemArrayList;
        this.context = context;
    }

    @NonNull
    @Override
    public OrderItemsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View view = layoutInflater.inflate(R.layout.order_item, parent, false);
        OrderItemAdapter.OrderItemsViewHolder orderItemsViewHolder = new OrderItemAdapter.OrderItemsViewHolder(view);
        return orderItemsViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull OrderItemsViewHolder holder, int position) {
        OrderItem orderItem = orderItemArrayList.get(position);
        String productName = orderItem.getProduct_name();

        int qty = orderItem.getQty();
        double price = orderItem.getPrice() * qty;

        holder.textView59.setText(productName + " x " + qty);
        holder.textView60.setText("Rs. " + price + "0");
    }

    @Override
    public int getItemCount() {
        return orderItemArrayList.size();

    }

    static class OrderItemsViewHolder extends RecyclerView.ViewHolder {

        TextView textView59;
        TextView textView60;

        public OrderItemsViewHolder(@NonNull View itemView) {
            super(itemView);

            textView59 = itemView.findViewById(R.id.textView59);
            textView60 = itemView.findViewById(R.id.textView60);

        }
    }


}
