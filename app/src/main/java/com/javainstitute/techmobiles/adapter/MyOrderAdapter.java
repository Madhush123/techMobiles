package com.javainstitute.techmobiles.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.javainstitute.techmobiles.MyOrderActivity;
import com.javainstitute.techmobiles.R;
import com.javainstitute.techmobiles.WebActivity;
import com.javainstitute.techmobiles.model.Order;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class MyOrderAdapter extends RecyclerView.Adapter<MyOrderAdapter.MyOrderViewHolder> {
    ArrayList<Order> myOrderArrayList;
    Context context;

    public MyOrderAdapter(Context context, ArrayList<Order> myOrderArrayList) {
        this.myOrderArrayList = myOrderArrayList;
        this.context = context;
    }

    @NonNull
    @Override
    public MyOrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View view = layoutInflater.inflate(R.layout.my_order_item, parent, false);
        MyOrderAdapter.MyOrderViewHolder myOrderViewHolder = new MyOrderAdapter.MyOrderViewHolder(view);
        return myOrderViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull MyOrderViewHolder holder, int position) {
        Order order = myOrderArrayList.get(position);
        int orderId = order.getOrderId();
        String userId = order.getUserId();
        String name = order.getName();
        String mobile = order.getMobile();
        String addressLine1 = order.getAddressLine1();
        String addressLine2 = order.getAddressLine2();
        String city = order.getCity();
        String postalCode = order.getPostalCode();
        Double total = order.getTotal();
        String status = order.getStatus();
        Date date = order.getDate();
        String tracking_code = order.getTracking_code();

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MMM dd, yyyy");
        String dateStr = simpleDateFormat.format(date);

        holder.textViewMyOrderId.setText("#" + orderId);
        holder.textViewMyOrderDate.setText(dateStr);
        holder.textViewMyOrderTotal.setText("Rs. " + total + "0");
        holder.textViewMyOrderStatus.setText(status);
        holder.textViewMyOrderTrackingCode.setText(tracking_code);

        if (tracking_code != null && !tracking_code.isEmpty()) {
            holder.buttonTrackOrder.setEnabled(true);
        } else {
            holder.buttonTrackOrder.setEnabled(false);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, MyOrderActivity.class);
                intent.putExtra("orderId", String.valueOf(orderId));
                intent.putExtra("userId", userId);
                intent.putExtra("name", name);
                intent.putExtra("mobile", mobile);
                intent.putExtra("addressLine1", addressLine1);
                intent.putExtra("addressLine2", addressLine2);
                intent.putExtra("city", city);
                intent.putExtra("postalCode", postalCode);
                intent.putExtra("total", String.valueOf(total));
                intent.putExtra("tracking_code", tracking_code);
                context.startActivity(intent);
            }
        });

        holder.buttonTrackOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, WebActivity.class);
                context.startActivity(intent);


            }
        });
    }

    @Override
    public int getItemCount() {
        return myOrderArrayList.size();

    }

    static class MyOrderViewHolder extends RecyclerView.ViewHolder {

        TextView textViewMyOrderId;
        TextView textViewMyOrderDate;
        TextView textViewMyOrderTotal;
        TextView textViewMyOrderStatus;
        TextView textViewMyOrderTrackingCode;

        Button buttonTrackOrder;

        public MyOrderViewHolder(@NonNull View itemView) {
            super(itemView);

            textViewMyOrderId = itemView.findViewById(R.id.textViewMyOrderId);
            textViewMyOrderDate = itemView.findViewById(R.id.textViewMyOrderDate);
            textViewMyOrderTotal = itemView.findViewById(R.id.textViewMyOrderTotal);
            textViewMyOrderStatus = itemView.findViewById(R.id.textViewMyOrderStatus);
            textViewMyOrderTrackingCode = itemView.findViewById(R.id.textViewMyOrderTrackingCode);

            buttonTrackOrder = itemView.findViewById(R.id.buttonTrackOrder);

        }
    }
}
