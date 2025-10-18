package com.javainstitute.techmobiles.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.javainstitute.techmobiles.R;
import com.javainstitute.techmobiles.SingleProductManagementActivity;
import com.javainstitute.techmobiles.model.Products;
import com.squareup.picasso.Picasso;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

public class ManageProductAdapter extends RecyclerView.Adapter<ManageProductAdapter.ManageProductViewHolder> {
    ArrayList<Products> manageProductArrayList;
    Context context;

    public ManageProductAdapter(Context context, ArrayList<Products> manageProductArrayList) {
        this.manageProductArrayList = manageProductArrayList;
        this.context = context;
    }

    @NonNull
    @Override
    public ManageProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View view = layoutInflater.inflate(R.layout.manage_product_item, parent, false);
        ManageProductViewHolder manageProductViewHolder = new ManageProductViewHolder(view);
        return manageProductViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull ManageProductViewHolder holder, int position) {

        Products products = manageProductArrayList.get(position);
        String productName = products.getTitle();
        String userId = products.getUserId();
        String status = products.getStatus();
        Date date = products.getDate();

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MMM dd, yyyy");
        String dateStr = simpleDateFormat.format(date);

        holder.textView30.setText(productName);
        holder.textView31.setText("Rs: " + products.getPrice() + "0");
        Picasso.get().load(products.getImageUrl()).into(holder.imageView10);

        if (status.equals("Approved") || status.equals("Enabled")) {
            holder.buttonEnable.setEnabled(false);
            holder.buttonDisable.setEnabled(true);
        } else if (status.equals("Rejected") || status.equals("Not Approved")) {
            holder.buttonEnable.setEnabled(false);
            holder.buttonDisable.setEnabled(false);
        } else if (status.equals("Disabled")) {
            holder.buttonEnable.setEnabled(true);
            holder.buttonDisable.setEnabled(false);
        }

        holder.buttonEnable.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseFirestore firestore = FirebaseFirestore.getInstance();

                HashMap<String, Object> document = new HashMap<>();
                document.put("status", "Enabled");

                firestore.collection("products").document(products.getProductId()).update(document).addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        Toast.makeText(context, products.getTitle() + " is Enabled", Toast.LENGTH_LONG).show();
                    }
                });
            }

        });

        holder.buttonDisable.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseFirestore firestore = FirebaseFirestore.getInstance();

                HashMap<String, Object> document = new HashMap<>();
                document.put("status", "Disabled");

                firestore.collection("products").document(products.getProductId()).update(document).addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        Toast.makeText(context, products.getTitle() + " is Disabled", Toast.LENGTH_LONG).show();
                    }
                });
            }
        });

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        firestore.collection("user").document(userId).get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DocumentSnapshot> task) {

                if (task.isSuccessful()) {
                    DocumentSnapshot querySnapshot = task.getResult();

                    String name = String.valueOf(querySnapshot.get("name"));
                    String email = String.valueOf(querySnapshot.get("email"));
                    String mobile = String.valueOf(querySnapshot.get("mobile"));

                    holder.textView13.setText(name);

                    holder.itemView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            Intent intent = new Intent(context, SingleProductManagementActivity.class);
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
                            intent.putExtra("name", name);
                            intent.putExtra("email", email);
                            intent.putExtra("mobile", mobile);
                            context.startActivity(intent);
                        }
                    });

                }
            }
        });

    }

    @Override
    public int getItemCount() {
        return manageProductArrayList.size();
    }


    static class ManageProductViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView10;
        TextView textView30;
        TextView textView31;
        TextView textView13;
        TextView buttonEnable;
        TextView buttonDisable;

        public ManageProductViewHolder(@NonNull View itemView) {
            super(itemView);

            imageView10 = itemView.findViewById(R.id.imageView10);
            textView30 = itemView.findViewById(R.id.textView30);
            textView31 = itemView.findViewById(R.id.textView31);
            textView13 = itemView.findViewById(R.id.textView13);
            buttonEnable = itemView.findViewById(R.id.buttonEnable);
            buttonDisable = itemView.findViewById(R.id.buttonDisable);

        }
    }

    public void updateList(ArrayList<Products> newList) {
        manageProductArrayList = newList;
        notifyDataSetChanged();
    }
}


