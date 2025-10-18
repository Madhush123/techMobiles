package com.javainstitute.techmobiles;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.squareup.picasso.Picasso;

public class MostSoldProductActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_most_sold_product);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();

        TextView textViewMangeMSingleProductTitle = findViewById(R.id.textViewMangeMSingleProductTitle);
        TextView textViewMangeMSingleProductPrice = findViewById(R.id.textViewMangeMSingleProductPrice);
        TextView textViewMangeMSingleProductBrand = findViewById(R.id.textViewMangeMSingleProductBrand);
        TextView textViewMangeMSingleProductMemory = findViewById(R.id.textViewMangeMSingleProductMemory);
        TextView textViewMangeMSingleProductStorage = findViewById(R.id.textViewMangeMSingleProductStorage);
        TextView textViewMangeSingleMProductCondition = findViewById(R.id.textViewMangeSingleMProductCondition);
        TextView textViewMangeMSingleProductDescription = findViewById(R.id.textViewMangeMSingleProductDescription);
        TextView textViewMangeMSingleProductQuantity = findViewById(R.id.textViewMangeMSingleProductQuantity);
        TextView textViewMangeMSingleProductDate = findViewById(R.id.textViewMangeMSingleProductDate);
        ImageView imageViewMangeMSingleProduct = findViewById(R.id.imageViewMangeMSingleProduct);

        TextView textViewMUserName = findViewById(R.id.textViewMUserName);
        TextView textViewMUserEmail = findViewById(R.id.textViewMUserEmail);
        TextView textViewMUserMobile = findViewById(R.id.textViewMUserMobile);

        textViewMangeMSingleProductTitle.setText(intent.getStringExtra("title"));
        textViewMangeMSingleProductPrice.setText("Rs. " + intent.getStringExtra("price") + ".00");
        textViewMangeMSingleProductBrand.setText(intent.getStringExtra("brand"));
        textViewMangeMSingleProductMemory.setText(intent.getStringExtra("memory"));
        textViewMangeMSingleProductStorage.setText(intent.getStringExtra("storage"));
        textViewMangeSingleMProductCondition.setText(intent.getStringExtra("condition"));
        textViewMangeMSingleProductDescription.setText(intent.getStringExtra("description"));
        textViewMangeMSingleProductQuantity.setText(intent.getStringExtra("quantity"));
        textViewMangeMSingleProductDate.setText(intent.getStringExtra("date"));
        Picasso.get().load(intent.getStringExtra("imgUrl")).into(imageViewMangeMSingleProduct);

        textViewMUserName.setText(intent.getStringExtra("name"));
        textViewMUserEmail.setText(intent.getStringExtra("email"));
        textViewMUserMobile.setText(intent.getStringExtra("mobile"));

    }
}