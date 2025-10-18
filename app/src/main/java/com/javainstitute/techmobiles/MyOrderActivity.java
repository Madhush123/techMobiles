package com.javainstitute.techmobiles;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;
import com.javainstitute.techmobiles.adapter.OrderItemAdapter;
import com.javainstitute.techmobiles.model.OrderItem;
import java.util.ArrayList;

public class MyOrderActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_order);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        String orderId = intent.getStringExtra("orderId");
        String trackingCode = intent.getStringExtra("tracking_code");

        RecyclerView recyclerView8 = findViewById(R.id.recyclerView8);
        ArrayList<OrderItem> orderItemArrayList = new ArrayList<>();
        OrderItemAdapter orderItemAdapter = new OrderItemAdapter(MyOrderActivity.this, orderItemArrayList);
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        firestore.collection("order_items").whereEqualTo("orderId", orderId)

                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot queryDocumentSnapshots, @Nullable FirebaseFirestoreException error) {

                        if (queryDocumentSnapshots != null && !queryDocumentSnapshots.isEmpty()) {
                            orderItemArrayList.clear();

                            for (DocumentSnapshot document : queryDocumentSnapshots) {

                                orderItemArrayList.add(

                                        new OrderItem(
                                                String.valueOf(document.get("orderId")),
                                                String.valueOf(document.get("product_name")),
                                                Double.parseDouble(String.valueOf(document.get("price"))),
                                                Integer.parseInt(String.valueOf(document.get("qty")))

                                        )
                                );


                            }
                            orderItemAdapter.notifyDataSetChanged();

                        }


                    }
                });

        recyclerView8.setLayoutManager(new LinearLayoutManager(MyOrderActivity.this));
        recyclerView8.setAdapter(orderItemAdapter);

        String userId = intent.getStringExtra("userId");
        Double total = Double.parseDouble(intent.getStringExtra("total"));
        Double subTotal = total - 500.0;

        TextView textViewMyOrderId2 = findViewById(R.id.textViewMyOrderId2);
        TextView textViewMyOrderSubtotal = findViewById(R.id.textViewMyOrderSubtotal);
        TextView textViewMyOrderShipping = findViewById(R.id.textViewMyOrderShipping);
        TextView textViewMyOrderTotal2 = findViewById(R.id.textViewMyOrderTotal2);
        TextView textViewBName = findViewById(R.id.textViewBName);
        TextView textViewBMobile = findViewById(R.id.textViewBMobile);
        TextView textViewBEmail = findViewById(R.id.textViewBEmail);
        TextView textViewBAddress1 = findViewById(R.id.textViewBAddress1);
        TextView textViewBAddress2 = findViewById(R.id.textViewBAddress2);
        TextView textViewBPostalCode = findViewById(R.id.textViewBPostalCode);
        TextView textViewSName = findViewById(R.id.textViewSName);
        TextView textViewSMobile = findViewById(R.id.textViewSMobile);
        TextView textViewSAddress2 = findViewById(R.id.textViewSAddress2);
        TextView textViewSCity2 = findViewById(R.id.textViewSCity2);
        TextView textViewBCity = findViewById(R.id.textViewBCity);
        TextView textViewSPostalCode = findViewById(R.id.textViewSPostalCode);
        TextView textViewSAddress1 = findViewById(R.id.textViewSAddress1);

        TextView textViewTrackingInfo = findViewById(R.id.textViewTrackingInfo);
        TextView textViewDetail1 = findViewById(R.id.textViewDetail1);
        TextView textViewDetail2 = findViewById(R.id.textViewDetail2);
        TextView textViewTrackingCode = findViewById(R.id.textViewTrackingCode);

        if (trackingCode != null && !trackingCode.isEmpty()) {
            textViewTrackingInfo.setText("Tracking Info");
            textViewDetail1.setText("Your order can now be tracked live via Prompt Express courier service.");
            textViewDetail2.setText("Your tracking code is : ");
            textViewTrackingCode.setText(trackingCode);
        }

        textViewMyOrderId2.setText("Order #" + orderId);
        textViewMyOrderShipping.setText("Rs. 500.00");
        textViewMyOrderSubtotal.setText("Rs. " + subTotal + "0");
        textViewMyOrderTotal2.setText("Rs. " + total + "0");
        textViewSName.setText(intent.getStringExtra("name"));
        textViewSAddress1.setText(intent.getStringExtra("addressLine1"));
        textViewSAddress2.setText(intent.getStringExtra("addressLine2"));
        textViewSCity2.setText(intent.getStringExtra("city"));
        textViewSPostalCode.setText(intent.getStringExtra("postalCode"));
        textViewSMobile.setText(intent.getStringExtra("mobile"));

        firestore.collection("user").document(userId).get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                if (task.isSuccessful()) {
                    DocumentSnapshot document = task.getResult();
                    if (document.exists()) {
                        textViewBName.setText(String.valueOf(document.get("name")));
                        textViewBMobile.setText(String.valueOf(document.get("mobile")));
                        textViewBEmail.setText(String.valueOf(document.get("email")));
                        textViewBAddress1.setText(String.valueOf(document.get("address line 1")) != null ? String.valueOf(document.get("address line 1")) : "");
                        textViewBAddress2.setText(String.valueOf(document.get("address line 2")) != null ? String.valueOf(document.get("address line 2")) : "");
                        textViewBCity.setText(String.valueOf(document.get("city")) != null ? String.valueOf(document.get("city")) : "");
                        textViewBPostalCode.setText(String.valueOf(document.get("postal code")) != null ? String.valueOf(document.get("postal code")) : "");
                    }
                }
            }
        });

    }
}