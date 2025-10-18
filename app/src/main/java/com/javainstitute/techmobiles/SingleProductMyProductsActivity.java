package com.javainstitute.techmobiles;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.squareup.picasso.Picasso;
import java.util.Date;

public class SingleProductMyProductsActivity extends AppCompatActivity {
private Date date;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_single_product_my_products);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent=getIntent();

        String productId=intent.getStringExtra("productId");
        String title=intent.getStringExtra("title");
        String description=intent.getStringExtra("description");
        String price=intent.getStringExtra("price");
        String brand=intent.getStringExtra("brand");
        String memory=intent.getStringExtra("memory");
        String storage=intent.getStringExtra("storage");
        String condition=intent.getStringExtra("condition");
        String quantity=intent.getStringExtra("quantity");
        String status=intent.getStringExtra("status");
        String imageUrl=intent.getStringExtra("imageUrl");

        TextView textViewMySingleProductTitle=findViewById(R.id.textViewMySingleProductTitle);
        TextView textViewMySingleProductDescription=findViewById(R.id.textViewMySingleProductDescription);
        TextView textViewMySingleProductPrice=findViewById(R.id.textViewMySingleProductPrice);
        TextView textViewMySingleProductBrand=findViewById(R.id.textViewMySingleProductBrand);
        TextView textViewMySingleProductMemory=findViewById(R.id.textViewMySingleProductMemory);
        TextView textViewMySingleProductStorage=findViewById(R.id.textViewMySingleProductStorage);
        TextView textViewMySingleProductCondition=findViewById(R.id.textViewMySingleProductCondition);
        TextView textViewMySingleProductQuantity=findViewById(R.id.textViewMySingleProductQuantity);
        TextView textViewMySingleProductStatus=findViewById(R.id.textViewMySingleProductStatus);
        TextView textViewMySingleProductDate=findViewById(R.id.textViewMySingleProductDate);
        ImageView imageViewMySingleProduct=findViewById(R.id.imageViewMySingleProduct);

        textViewMySingleProductTitle.setText(title);
        textViewMySingleProductPrice.setText("Rs. "+price+"0");
        textViewMySingleProductDescription.setText(description);
        textViewMySingleProductBrand.setText(brand);
        textViewMySingleProductMemory.setText(memory);
        textViewMySingleProductStorage.setText(storage);
        textViewMySingleProductCondition.setText(condition);
        textViewMySingleProductQuantity.setText(quantity);


        if(status.equals("Approved")||status.equals("Disabled")||status.equals("Enabled")){
            textViewMySingleProductStatus.setText("Approved");
        }else if(status.equals("Not Approved")){
            textViewMySingleProductStatus.setText("Not Approved");
        }else {
            textViewMySingleProductStatus.setText("Rejected");
        }

        textViewMySingleProductDate.setText(intent.getStringExtra("date"));

        Picasso.get().load(imageUrl).into(imageViewMySingleProduct);

        Button updateProduct=findViewById(R.id.updateProduct);
        updateProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

              Intent intent=new Intent(SingleProductMyProductsActivity.this,UpdateProductsActivity.class);
              intent.putExtra("productId",productId);
              intent.putExtra("brand",brand);
              intent.putExtra("title",title);
              intent.putExtra("description",description);
              intent.putExtra("memory",memory);
              intent.putExtra("storage",storage);
              intent.putExtra("condition",condition);
              intent.putExtra("quantity",quantity);
              intent.putExtra("price",price);
              intent.putExtra("imageUrl",imageUrl);
              startActivity(intent);
              finish();
            }
        });

    }
}