package com.javainstitute.techmobiles.adapter;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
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

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
    private final ArrayList<Cart> cartArrayList;
    private final Context context;
    private final SQLiteHelper sqLiteHelper;
    private final OnCartUpdateListener onCartUpdateListener;

    public interface OnCartUpdateListener {
        void onCartUpdated();
    }

    public CartAdapter(Context context, ArrayList<Cart> cartArrayList, OnCartUpdateListener listener) {
        this.context = context;
        this.cartArrayList = cartArrayList;
        this.sqLiteHelper = new SQLiteHelper(context);
        this.onCartUpdateListener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View view = layoutInflater.inflate(R.layout.cart_item, parent, false);
        CartAdapter.CartViewHolder cartViewHolder = new CartAdapter.CartViewHolder(view);
        return cartViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder2, @SuppressLint("RecyclerView") int position) {
        Cart cart = cartArrayList.get(position);

        double price = cart.getPrice();
        int quantity = cart.getQty();
        double subTotal = price * quantity;

        holder2.textViewCartItemTitle.setText(cart.getTitle());
        holder2.textViewCartItemPrice.setText("Rs. " + cart.getPrice() + "0");
        holder2.textViewCartItemQuantity.setText(String.valueOf(cart.getQty()));
        holder2.textViewCartItemSubTotal.setText("Rs. " + subTotal + "0");
        Picasso.get().load(cart.getImageUrl()).into(holder2.imageViewCartItem);

        holder2.imageViewRemove.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                removeItem(cart.getId(), position);
            }
        });

        holder2.textViewMinus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentQty = Integer.parseInt(holder2.textViewCartItemQuantity.getText().toString());
                if (currentQty > 1) {
                    updateCartQuantity(cart, holder2, position, currentQty - 1);
                }
            }
        });

        holder2.textViewPlus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentQty = Integer.parseInt(holder2.textViewCartItemQuantity.getText().toString());
                checkAvailableStock(cart.getProductId(), availableStock -> {
                    if (currentQty < availableStock) {
                        updateCartQuantity(cart, holder2, position, currentQty + 1);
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

    static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewRemove;
        ImageView imageViewCartItem;
        TextView textViewCartItemTitle;
        TextView textViewCartItemPrice;
        TextView textViewCartItemQuantity;
        TextView textViewMinus;
        TextView textViewPlus;
        TextView textViewCartItemSubTotal;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);

            imageViewRemove = itemView.findViewById(R.id.imageViewRemove);
            imageViewCartItem = itemView.findViewById(R.id.imageViewCartItem);
            textViewCartItemTitle = itemView.findViewById(R.id.textViewCartItemTitle);
            textViewCartItemPrice = itemView.findViewById(R.id.textViewCartItemPrice);
            textViewCartItemQuantity = itemView.findViewById(R.id.textViewCartItemQuantity);
            textViewMinus = itemView.findViewById(R.id.textViewMinus);
            textViewPlus = itemView.findViewById(R.id.textViewPlus);
            textViewCartItemQuantity = itemView.findViewById(R.id.textViewCartItemQuantity);
            textViewCartItemSubTotal = itemView.findViewById(R.id.textViewCartItemSubTotal);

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

    private void updateCartQuantity(Cart cart, CartViewHolder holder, int position, int newQuantity) {
        SQLiteDatabase db = sqLiteHelper.getWritableDatabase();
        db.execSQL("UPDATE cart SET qty=? WHERE id= ?", new Object[]{newQuantity, cart.getId()});
        db.close();

        cart.setQty(newQuantity);
        cartArrayList.set(position, cart);

        double updatedSubtotal = newQuantity * cart.getPrice();
        holder.textViewCartItemQuantity.setText(String.valueOf(newQuantity));
        holder.textViewCartItemSubTotal.setText("Rs." + updatedSubtotal + ".00");

        if (onCartUpdateListener != null) {
            onCartUpdateListener.onCartUpdated();
        }
    }

    private void checkAvailableStock(String productId, OnStockCheckListener listener) {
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

    interface OnStockCheckListener {
        void onStockChecked(int availableStock);
    }

}
