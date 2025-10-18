package com.javainstitute.techmobiles;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.javainstitute.techmobiles.model.SQLiteHelper;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.gson.Gson;
import com.javainstitute.techmobiles.model.User;
import com.squareup.picasso.Picasso;

public class SingleProductMainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_single_product_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SharedPreferences sharedPreferences = getSharedPreferences(
                "com.javainstitute.techmobiles.data",
                Context.MODE_PRIVATE
        );

        String userJson = sharedPreferences.getString("user", null);

        Gson gson = new Gson();
        User user = gson.fromJson(userJson, User.class);

        Intent intent=getIntent();
        String title=intent.getStringExtra("title");

        TextView textViewSingleProductTitle=findViewById(R.id.textViewSingleProductTitle);
        TextView textViewSingleProductPrice=findViewById(R.id.textViewSingleProductPrice);
        TextView textViewSingleProductDescription=findViewById(R.id.textViewSingleProductDescription);
        TextView textViewSingleProductBrand=findViewById(R.id.textViewSingleProductBrand);
        TextView textViewSingleProductMemory=findViewById(R.id.textViewSingleProductMemory);
        TextView textViewSingleProductStorage=findViewById(R.id.textViewSingleProductStorage);
        TextView textViewSingleProductCondition=findViewById(R.id.textViewSingleProductCondition);
        TextView textViewSingleProductQuantity=findViewById(R.id.textViewSingleProductQuantity);
        ImageView imageViewSingleProduct=findViewById(R.id.imageViewSingleProduct);

        textViewSingleProductTitle.setText(title);
        textViewSingleProductPrice.setText("Rs. "+intent.getStringExtra("price")+"0");
        textViewSingleProductDescription.setText(intent.getStringExtra("description"));
        textViewSingleProductBrand.setText(intent.getStringExtra("brand"));
        textViewSingleProductMemory.setText(intent.getStringExtra("memory"));
        textViewSingleProductStorage.setText(intent.getStringExtra("storage"));
        textViewSingleProductCondition.setText(intent.getStringExtra("condition"));
        textViewSingleProductQuantity.setText(intent.getStringExtra("quantity"));
        Picasso.get().load(intent.getStringExtra("imageUrl")).into(imageViewSingleProduct);

        int qty=Integer.parseInt(intent.getStringExtra("quantity"));


     Button buttonBuyNow= findViewById(R.id.buttonBuyNow);

     buttonBuyNow.setOnClickListener(new View.OnClickListener() {
         @Override
         public void onClick(View v) {
             if(qty<=0){
                 Toast.makeText(SingleProductMainActivity.this,title+" is not available in stock!",Toast.LENGTH_LONG).show();
             }else{
                 SQLiteHelper sqLiteHelper=new SQLiteHelper(SingleProductMainActivity.this);


                 new Thread(new Runnable() {
                     @Override
                     public void run() {
                         SQLiteDatabase sqLiteDatabase = sqLiteHelper.getWritableDatabase();
                         ContentValues values = new ContentValues();

                         String productId = intent.getStringExtra("productId");
                         String userId = (user != null) ? user.getId() : "1";
                         String selection = "product_id = ? AND user_id = ?";
                         String[] selectionArgs = new String[]{productId, userId};

                         Cursor cursor = sqLiteDatabase.query("cart", new String[]{"qty"}, selection, selectionArgs, null, null, null);

                         if (cursor.moveToFirst()) {
                             int currentQty = cursor.getInt(0);
                             if (currentQty + 1 <= qty) {
                                 values.put("qty", currentQty + 1);
                                 sqLiteDatabase.update("cart", values, "product_id = ? AND user_id = ?", selectionArgs);

                                 runOnUiThread(new Runnable() {
                                     @Override
                                     public void run() {
                                         Toast.makeText(SingleProductMainActivity.this, "Cart product quantity is updated!", Toast.LENGTH_LONG).show();
                                     }
                                 });
                             } else {

                                 runOnUiThread(new Runnable() {
                                     @Override
                                     public void run() {
                                        Toast.makeText(SingleProductMainActivity.this, title+" Only have "+qty+" items in stock!", Toast.LENGTH_LONG).show();
                                     }
                                 });


                             }
                         } else {

                                 values.put("user_id", userId);
                                 values.put("product_id", productId);
                                 values.put("title", intent.getStringExtra("title"));
                                 values.put("price", intent.getStringExtra("price"));
                                 values.put("qty", 1);
                                 values.put("imageUrl", intent.getStringExtra("imageUrl"));
                                 sqLiteDatabase.insert("cart", null, values);

                             runOnUiThread(new Runnable() {
                                 @Override
                                 public void run() {
                                     Toast.makeText(SingleProductMainActivity.this, "Product added to the cart", Toast.LENGTH_LONG).show();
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

    }
}

