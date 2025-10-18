package com.javainstitute.techmobiles.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.javainstitute.techmobiles.R;
import com.javainstitute.techmobiles.model.User;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.HashMap;

public class ManageUsersAdapter extends RecyclerView.Adapter<ManageUsersAdapter.ManageUsersViewHolder> {

    ArrayList<User> usersArrayList;
    Context context;

    public ManageUsersAdapter(Context context, ArrayList<User> usersArrayList) {
        this.usersArrayList = usersArrayList;
        this.context = context;
    }

    @NonNull
    @Override
    public ManageUsersAdapter.ManageUsersViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View view = layoutInflater.inflate(R.layout.user_item, parent, false);
        ManageUsersAdapter.ManageUsersViewHolder manageUsersViewHolder = new ManageUsersAdapter.ManageUsersViewHolder(view);
        return manageUsersViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull ManageUsersViewHolder holder, int position) {
        User user = usersArrayList.get(position);
        String imageUrl = user.getImageUrl();

        holder.textViewManageUserName.setText(user.getName());
        holder.textViewManageUserEmail.setText(user.getEmail());
        holder.textViewManageUserMobile.setText(user.getMobile());

        if (!imageUrl.isEmpty()) {
            Picasso.get().load(user.getImageUrl()).into(holder.imageViewManageUser);
        }

        if (user.getAddress_line_1().isEmpty()) {
            holder.textViewManageUserAddressLine1.setText("");
            holder.textViewManageUserAddressLine2.setText("");
            holder.textViewManageUserCity.setText("");
            holder.textViewManageUserPostalCode.setText("");
        } else {
            holder.textViewManageUserAddressLine1.setText(user.getAddress_line_1());
            holder.textViewManageUserAddressLine2.setText(user.getAddress_line_2());
            holder.textViewManageUserCity.setText(user.getCity());
            holder.textViewManageUserPostalCode.setText(user.getPostal_code());
        }

        if (user.getStatus().equals("active")) {
            holder.buttonUnblockUser.setEnabled(false);
            holder.buttonBlockUser.setEnabled(true);
        } else if (user.getStatus().equals("not active")) {
            holder.buttonUnblockUser.setEnabled(true);
            holder.buttonBlockUser.setEnabled(false);
        }

        holder.buttonBlockUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseFirestore firestore = FirebaseFirestore.getInstance();

                HashMap<String, Object> document = new HashMap<>();
                document.put("status", "not active");

                firestore.collection("user").document(user.getId()).update(document).addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        Toast.makeText(context, user.getName() + " is blocked", Toast.LENGTH_LONG).show();
                    }
                });
            }
        });

        holder.buttonUnblockUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseFirestore firestore = FirebaseFirestore.getInstance();

                HashMap<String, Object> document = new HashMap<>();
                document.put("status", "active");

                firestore.collection("user").document(user.getId()).update(document).addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        Toast.makeText(context, user.getName() + " is Unblocked", Toast.LENGTH_LONG).show();
                    }
                });
            }
        });

    }

    @Override
    public int getItemCount() {
        return usersArrayList.size();
    }

    static class ManageUsersViewHolder extends RecyclerView.ViewHolder {


        ImageView imageViewManageUser;
        TextView textViewManageUserName;
        TextView textViewManageUserEmail;
        TextView textViewManageUserMobile;
        TextView textViewManageUserAddressLine1;
        TextView textViewManageUserAddressLine2;
        TextView textViewManageUserCity;
        TextView textViewManageUserPostalCode;

        Button buttonBlockUser;
        Button buttonUnblockUser;

        public ManageUsersViewHolder(@NonNull View itemView) {
            super(itemView);

            textViewManageUserName = itemView.findViewById(R.id.textViewManageUserName);
            textViewManageUserEmail = itemView.findViewById(R.id.textViewManageUserEmail);
            textViewManageUserMobile = itemView.findViewById(R.id.textViewManageUserMobile);
            textViewManageUserAddressLine1 = itemView.findViewById(R.id.textViewManageUserAddressLine1);
            textViewManageUserAddressLine2 = itemView.findViewById(R.id.textViewManageUserAddressLine2);
            textViewManageUserCity = itemView.findViewById(R.id.textViewManageUserCity);
            textViewManageUserPostalCode = itemView.findViewById(R.id.textViewManageUserPostalCode);
            imageViewManageUser = itemView.findViewById(R.id.imageViewManageUser);

            buttonBlockUser = itemView.findViewById(R.id.buttonBlockUser);
            buttonUnblockUser = itemView.findViewById(R.id.buttonUnblockUser);

        }
    }
}
