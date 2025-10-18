package com.javainstitute.techmobiles;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.squareup.picasso.Picasso;
import java.util.Date;
import java.util.HashMap;

public class SingleProductManagementActivity extends AppCompatActivity {
private Date date;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_single_product_management);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent=getIntent();

        TextView textViewMangeSingleProductTitle=findViewById(R.id.textViewMangeMSingleProductTitle);
        TextView textViewMangeSingleProductPrice=findViewById(R.id.textViewMangeMSingleProductPrice);
        TextView textViewMangeSingleProductBrand=findViewById(R.id.textViewMangeMSingleProductBrand);
        TextView textViewMangeSingleProductMemory=findViewById(R.id.textViewMangeMSingleProductMemory);
        TextView textViewMangeSingleProductStorage=findViewById(R.id.textViewMangeMSingleProductStorage);
        TextView textViewMangeSingleProductCondition=findViewById(R.id.textViewMangeSingleMProductCondition);
        TextView textViewMangeSingleProductDescription=findViewById(R.id.textViewMangeMSingleProductDescription);
        TextView textViewMangeSingleProductQuantity=findViewById(R.id.textViewMangeMSingleProductQuantity);
        TextView textViewMangeSingleProductDate=findViewById(R.id.textViewMangeMSingleProductDate);
        ImageView imageViewSingleProduct=findViewById(R.id.imageViewMangeMSingleProduct);


        TextView textViewUserName=findViewById(R.id.textViewMUserName);
        TextView textViewUserEmail=findViewById(R.id.textViewMUserEmail);
        TextView textViewUserMobile=findViewById(R.id.textViewMUserMobile);

        textViewMangeSingleProductTitle.setText(intent.getStringExtra("title"));
        textViewMangeSingleProductPrice.setText("Rs. "+intent.getStringExtra("price")+"0");
        textViewMangeSingleProductBrand.setText(intent.getStringExtra("brand"));
        textViewMangeSingleProductMemory.setText(intent.getStringExtra("memory"));
        textViewMangeSingleProductStorage.setText(intent.getStringExtra("storage"));
        textViewMangeSingleProductCondition.setText(intent.getStringExtra("condition"));
        textViewMangeSingleProductDescription.setText(intent.getStringExtra("description"));
        textViewMangeSingleProductQuantity.setText(intent.getStringExtra("quantity"));
        textViewMangeSingleProductDate.setText(intent.getStringExtra("date"));
        Picasso.get().load(intent.getStringExtra("imageUrl")).into(imageViewSingleProduct);

        textViewUserName.setText(intent.getStringExtra("name"));
        textViewUserEmail.setText(intent.getStringExtra("email"));
        textViewUserMobile.setText(intent.getStringExtra("mobile"));

        FirebaseFirestore firestore=FirebaseFirestore.getInstance();

        HashMap<String,Object> document1=new HashMap<>();
        document1.put("status","Rejected");

        Button buttonReject=findViewById(R.id.buttonReject);
        buttonReject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                firestore.collection("products").document(intent.getStringExtra("productId")).update(document1).addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        Toast.makeText(SingleProductManagementActivity.this,"Product Rejected",Toast.LENGTH_LONG).show();
                        finish();
                    }
                });

            }
        });

        HashMap<String,Object> document2=new HashMap<>();
        document2.put("status","Approved");

        Button buttonApprove=findViewById(R.id.buttonApprove);
        buttonApprove.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                firestore.collection("products").document(intent.getStringExtra("productId")).update(document2).addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        Toast.makeText(SingleProductManagementActivity.this,"Product Approved",Toast.LENGTH_LONG).show();
                         finish();
                    }
                });

            }
        });

        if(intent.getStringExtra("status").equals("Approved")){
            buttonApprove.setEnabled(false);
            buttonReject.setEnabled(true);
        } else if (intent.getStringExtra("status").equals("Rejected")) {
            buttonApprove.setEnabled(true);
            buttonReject.setEnabled(false);
        }else {
            buttonApprove.setEnabled(true);
            buttonReject.setEnabled(true);
        }


    }
}