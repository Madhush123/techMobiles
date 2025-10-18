package com.javainstitute.techmobiles.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.javainstitute.techmobiles.OrderActivity;
import com.javainstitute.techmobiles.R;
import com.javainstitute.techmobiles.model.Order;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class ManageOrderAdapter extends RecyclerView.Adapter<ManageOrderAdapter.ManageOrdersViewHolder> {
    ArrayList<Order> orderArrayList;
    Context context;
    private String newStatus;

    public ManageOrderAdapter(Context context, ArrayList<Order> orderArrayList) {
        this.orderArrayList = orderArrayList;
        this.context = context;
    }

    @NonNull
    @Override
    public ManageOrdersViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View view = layoutInflater.inflate(R.layout.manage_order_item, parent, false);
        ManageOrderAdapter.ManageOrdersViewHolder manageOrdersViewHolder = new ManageOrderAdapter.ManageOrdersViewHolder(view);
        return manageOrdersViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull ManageOrdersViewHolder holder, int position) {
        Order order = orderArrayList.get(position);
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
        String tracking_code = order.getTracking_code() != null ? order.getTracking_code() : "";

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MMM dd, yyyy");
        String dateStr = simpleDateFormat.format(date);

        holder.textViewOrderId.setText("#" + orderId);
        holder.textViewOrderDate.setText(dateStr);
        holder.textViewOrderTotal.setText("Rs. " + String.valueOf(total) + "0");
        holder.editTextTrackingCode.setText(tracking_code);

        if (status.equals("Processing")) {
            holder.radioButtonProcessing.setChecked(true);
            holder.buttonUpdateStatus.setEnabled(false);
        } else if (status.equals("Shipping")) {
            holder.radioButtonShipping.setChecked(true);
            holder.buttonUpdateStatus.setEnabled(false);
        } else if (status.equals("Completed")) {
            holder.radioButtonCompleted.setChecked(true);
            holder.buttonUpdateStatus.setEnabled(false);
        }

        holder.radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if ((checkedId == R.id.radioButtonProcessing && !status.equals("Processing")) ||
                    (checkedId == R.id.radioButtonShipping && !status.equals("Shipping")) ||
                    (checkedId == R.id.radioButtonCompleted && !status.equals("Completed"))) {
                holder.buttonUpdateStatus.setEnabled(true);
            } else {
                holder.buttonUpdateStatus.setEnabled(false);
            }
        });

        holder.buttonUpdateStatus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (holder.radioButtonProcessing.isChecked()) {
                    newStatus = "Processing";
                } else if (holder.radioButtonShipping.isChecked()) {
                    newStatus = "Shipping";
                } else if (holder.radioButtonCompleted.isChecked()) {
                    newStatus = "Completed";
                }

                if (!newStatus.isEmpty()) {
                    FirebaseFirestore firestore = FirebaseFirestore.getInstance();
                    firestore.collection("orders").whereEqualTo("orderId", orderId).limit(1).get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                        @Override
                        public void onComplete(@NonNull Task<QuerySnapshot> task) {
                            QuerySnapshot querySnapshot = task.getResult();
                            if (!querySnapshot.isEmpty()) {

                                for (DocumentSnapshot document : querySnapshot) {
                                    String Id = document.getId();

                                    firestore.collection("orders").document(Id).update("status", newStatus).addOnSuccessListener(new OnSuccessListener<Void>() {
                                        @Override
                                        public void onSuccess(Void unused) {

                                            Toast.makeText(context, "Order status updated", Toast.LENGTH_LONG).show();
                                        }
                                    });
                                }

                            }
                        }
                    });
                }
            }
        });

        holder.buttonUpdateTrackingCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (String.valueOf(holder.editTextTrackingCode.getText()).isEmpty()) {
                    Toast.makeText(context, "Please enter order tracking code!", Toast.LENGTH_LONG).show();
                } else {
                    FirebaseFirestore firestore = FirebaseFirestore.getInstance();
                    firestore.collection("orders").whereEqualTo("orderId", orderId).limit(1).get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                        @Override
                        public void onComplete(@NonNull Task<QuerySnapshot> task) {
                            QuerySnapshot querySnapshot = task.getResult();
                            if (!querySnapshot.isEmpty()) {

                                for (DocumentSnapshot document : querySnapshot) {
                                    String Id = document.getId();

                                    firestore.collection("orders").document(Id).update("tracking_code", String.valueOf(holder.editTextTrackingCode.getText())).addOnSuccessListener(new OnSuccessListener<Void>() {
                                        @Override
                                        public void onSuccess(Void unused) {
                                            Toast.makeText(context, "Order tracking code updated", Toast.LENGTH_LONG).show();
                                        }
                                    });
                                }

                            }
                        }
                    });
                }

            }
        });

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, OrderActivity.class);
                intent.putExtra("orderId", String.valueOf(orderId));
                intent.putExtra("userId", userId);
                intent.putExtra("name", name);
                intent.putExtra("mobile", mobile);
                intent.putExtra("addressLine1", addressLine1);
                intent.putExtra("addressLine2", addressLine2);
                intent.putExtra("city", city);
                intent.putExtra("postalCode", postalCode);
                intent.putExtra("total", String.valueOf(total));
                context.startActivity(intent);
            }
        });

    }

    @Override
    public int getItemCount() {
        return orderArrayList.size();
    }

    static class ManageOrdersViewHolder extends RecyclerView.ViewHolder {

        TextView textViewOrderId;
        TextView textViewOrderDate;
        TextView textViewOrderTotal;
        EditText editTextTrackingCode;
        RadioGroup radioGroup;
        RadioButton radioButtonProcessing;
        RadioButton radioButtonShipping;
        RadioButton radioButtonCompleted;
        Button buttonUpdateStatus;
        Button buttonUpdateTrackingCode;

        public ManageOrdersViewHolder(@NonNull View itemView) {
            super(itemView);

            textViewOrderId = itemView.findViewById(R.id.textViewOrderId);
            textViewOrderDate = itemView.findViewById(R.id.textViewOrderDate);
            textViewOrderTotal = itemView.findViewById(R.id.textViewOrderTotal);

            radioGroup = itemView.findViewById(R.id.radioGroup);
            radioButtonProcessing = itemView.findViewById(R.id.radioButtonProcessing);
            radioButtonShipping = itemView.findViewById(R.id.radioButtonShipping);
            radioButtonCompleted = itemView.findViewById(R.id.radioButtonCompleted);

            editTextTrackingCode = itemView.findViewById(R.id.editTextTrackingCode);

            buttonUpdateStatus = itemView.findViewById(R.id.buttonUpdateStatus);
            buttonUpdateTrackingCode = itemView.findViewById(R.id.buttonUpdateTrackingCode);

        }
    }
}
