package com.javainstitute.techmobiles.adapter;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.javainstitute.techmobiles.R;
import com.javainstitute.techmobiles.model.Cart;
import com.javainstitute.techmobiles.model.SQLiteHelper;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class CartItemsAdapter extends RecyclerView.Adapter<CartItemsAdapter.CartItemsViewHolder>{



    private final ArrayList<Cart> cartArrayList;
    private final Context context;
    private final SQLiteHelper sqLiteHelper;
    private final CartAdapter.OnCartUpdateListener onCartUpdateListener;

    public interface OnCartUpdateListener {
        void onCartUpdated();
    }

    public CartItemsAdapter(Context context, ArrayList<Cart> cartArrayList, CartAdapter.OnCartUpdateListener listener) {
        this.context = context;
        this.cartArrayList = cartArrayList;
        this.sqLiteHelper = new SQLiteHelper(context);
        this.onCartUpdateListener = listener;
    }

    @NonNull
    @Override
    public CartItemsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View view = layoutInflater.inflate(R.layout.cart, parent, false);
        CartItemsAdapter.CartItemsViewHolder cartItemsViewHolder = new CartItemsAdapter.CartItemsViewHolder(view);
        return cartItemsViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull CartItemsViewHolder holder, @SuppressLint("RecyclerView") int position) {
        Cart cart = cartArrayList.get(position);

        double price = cart.getPrice();
        int quantity = cart.getQty();
        double subTotal = price * quantity;

        holder.textView77.setText(cart.getTitle());
        holder.textView79.setText("Rs. " + cart.getPrice() + "0");
        holder.textView95.setText("Rs. " + subTotal + "0");
        holder.textView92.setText(String.valueOf(cart.getQty()));
        Picasso.get().load(cart.getImageUrl()).into(holder.imageView14);

        holder.imageView15.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                removeItem(cart.getId(), position);
            }
        });

        holder.textView94.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentQty = Integer.parseInt(holder.textView92.getText().toString());
                if (currentQty > 1) {
                    updateCartQuantity(cart, holder, position, currentQty - 1);
                }
            }
        });

        holder.textView93.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentQty = Integer.parseInt(holder.textView92.getText().toString());
                checkAvailableStock(cart.getProductId(), availableStock -> {
                    if (currentQty < availableStock) {
                        updateCartQuantity(cart, holder, position, currentQty + 1);
                    } else {
                        Toast.makeText(context, cart.getTitle() + " Only have " + availableStock + " items in stock!", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

    }

    @Override
    public int getItemCount() {
        return cartArrayList.size();
    }

    static class CartItemsViewHolder extends RecyclerView.ViewHolder {

        ImageView imageView14;
        TextView textView77;
        TextView textView79;
        TextView textView95;
        TextView textView92;
        TextView textView94;
        TextView textView93;
        ImageView imageView15;

        public CartItemsViewHolder(@NonNull View itemView) {
            super(itemView);


            textView77 = itemView.findViewById(R.id.textView77);
            textView79 = itemView.findViewById(R.id.textView79);
            textView95 = itemView.findViewById(R.id.textView95);
            textView92 = itemView.findViewById(R.id.textView92);
            textView94 = itemView.findViewById(R.id.textView94);
            textView93 = itemView.findViewById(R.id.textView93);
            imageView14 = itemView.findViewById(R.id.imageView14);
            imageView15 = itemView.findViewById(R.id.imageView15);
        }
    }

    private void removeItem(int cartId, int position) {
        SQLiteDatabase db = sqLiteHelper.getWritableDatabase();
        int deletedRows = db.delete("cart", "id=?", new String[]{String.valueOf(cartId)});
        db.close();

        if (deletedRows > 0) {
            cartArrayList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, cartArrayList.size());

            if (onCartUpdateListener != null) {
                onCartUpdateListener.onCartUpdated();
            }

            Toast.makeText(context, "Item removed from cart", Toast.LENGTH_SHORT).show();

            if (cartArrayList.isEmpty()) {
                ((Activity) context).finish();
            }
        } else {
            Toast.makeText(context, "Failed to remove item", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateCartQuantity(Cart cart, CartItemsViewHolder holder, int position, int newQuantity) {
        SQLiteDatabase db = sqLiteHelper.getWritableDatabase();
        db.execSQL("UPDATE cart SET qty=? WHERE id= ?", new Object[]{newQuantity, cart.getId()});
        db.close();

        cart.setQty(newQuantity);
        cartArrayList.set(position, cart);

        double updatedSubtotal = newQuantity * cart.getPrice();
        holder.textView92.setText(String.valueOf(newQuantity));
        holder.textView95.setText("Rs." + updatedSubtotal + ".00");

        if (onCartUpdateListener != null) {
            onCartUpdateListener.onCartUpdated();
        }
    }

    private void checkAvailableStock(String productId, CartAdapter.OnStockCheckListener listener) {
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        firestore.collection("products").document(productId).get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot documentSnapshot) {
                if (documentSnapshot.exists()) {
                    int availableStock = Integer.parseInt(String.valueOf(documentSnapshot.get("quantity")));
                    listener.onStockChecked(availableStock);
                } else {
                    listener.onStockChecked(0);
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                listener.onStockChecked(0);
            }
        });
    }

    private interface OnStockCheckListener {
        void onStockChecked(int availableStock);
    }
}
