package com.javainstitute.techmobiles.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.javainstitute.techmobiles.R;
import com.javainstitute.techmobiles.model.Cart;
import com.javainstitute.techmobiles.model.SQLiteHelper;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class MyCartAdapter extends RecyclerView.Adapter<MyCartAdapter.CartViewHolder> {

    private final ArrayList<Cart> cartArrayList;
    private final Context context;
    private final SQLiteHelper sqLiteHelper;

    public MyCartAdapter(Context context, ArrayList<Cart> cartArrayList) {
        this.context = context;
        this.cartArrayList = cartArrayList;
        this.sqLiteHelper = new SQLiteHelper(context);
    }

    @NonNull
    @Override
    public MyCartAdapter.CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View view = layoutInflater.inflate(R.layout.cart_item, parent, false);
        MyCartAdapter.CartViewHolder cartViewHolder = new MyCartAdapter.CartViewHolder(view);
        return cartViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
      //  Cart cart = cartArrayList.get(position);

        //double price = cart.getPrice();
       // int quantity = cart.getQty();
       // double subTotal = price * quantity;

holder.textViewCartItemTitle.setText("cart.getTitle()");
        holder.textViewCartItemPrice.setText("Rs0");
        holder.textViewCartItemQuantity.setText("dcss");
        holder.textViewCartItemSubTotal.setText("cds");
       // Picasso.get().load(cart.getImageUrl()).into(holder.imageViewCartItem);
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
}
