package com.javainstitute.techmobiles;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.javainstitute.techmobiles.adapter.CartItemsAdapter;
import com.javainstitute.techmobiles.model.EmailRequest;
import com.javainstitute.techmobiles.model.EmailResponse;
import com.javainstitute.techmobiles.model.EmailService;
import com.javainstitute.techmobiles.model.Order;
import com.javainstitute.techmobiles.model.OrderItem;
import com.javainstitute.techmobiles.model.RetrofitClient;
import com.javainstitute.techmobiles.model.SQLiteHelper;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.gson.Gson;
import com.javainstitute.techmobiles.adapter.CartAdapter;
import com.javainstitute.techmobiles.adapter.HomeBrandAdapter;
import com.javainstitute.techmobiles.model.Brands;
import com.javainstitute.techmobiles.model.Cart;
import com.javainstitute.techmobiles.model.User;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import lk.payhere.androidsdk.PHConfigs;
import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHMainActivity;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.model.InitRequest;
import lk.payhere.androidsdk.model.Item;
import lk.payhere.androidsdk.model.StatusResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CartActivity extends AppCompatActivity {
    private TextView textViewCartSubtotal, textViewDeliveryFee, textViewCartTotal;
    private ArrayList<Cart> cartArrayList = new ArrayList<>();
    private static final String TAG = "PayHereDemo";
    private SQLiteHelper sqLiteHelper = new SQLiteHelper(CartActivity.this);

    private RecyclerView recyclerView6;
    private int orderId;
    private User user;
    private double total;

    private CartItemsAdapter cartAdapter;

    private EditText editTextCartFullName;
    private EditText editTextCartMobile;
    private EditText editTextCartAddressLine1;
    private EditText editTextCartAddressLine2;
    private EditText editTextCartCity;
    private EditText editTextCartPostalCode;
    private OrderItem orderItem;

    private final FirebaseFirestore firestore = FirebaseFirestore.getInstance();

    private final ActivityResultLauncher<Intent> payHereLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    if (data.hasExtra(PHConstants.INTENT_EXTRA_RESULT)) {
                        Serializable serializable = data.getSerializableExtra(PHConstants.INTENT_EXTRA_RESULT);
                        if (serializable instanceof PHResponse) {
                            PHResponse<StatusResponse> response = (PHResponse<StatusResponse>) serializable;
                            String msg = response.isSuccess() ? "Payment Success: " + response.getData() : "Payment Failed: " + response;
                            Log.d(TAG, msg);

                            Date date = new Date();
                            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MM dd,yyyy");
                            String dateStr = simpleDateFormat.format(date);

                            Order order = new Order();
                            order.setOrderId(orderId);
                            order.setUserId(user.getId());
                            order.setName(String.valueOf(editTextCartFullName.getText()));
                            order.setMobile(String.valueOf(editTextCartMobile.getText()));
                            order.setAddressLine1(String.valueOf(editTextCartAddressLine1.getText()));
                            order.setAddressLine2(String.valueOf(editTextCartAddressLine2.getText()));
                            order.setCity(String.valueOf(editTextCartCity.getText()));
                            order.setPostalCode(String.valueOf(editTextCartPostalCode.getText()));
                            order.setTotal(Double.parseDouble(String.valueOf(total)));
                            order.setStatus("processing");
                            order.setDate(date);
                            SQLiteDatabase sqLiteWritableDatabase = sqLiteHelper.getWritableDatabase();
                            firestore.collection("orders").add(order).addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                @Override
                                public void onSuccess(DocumentReference documentReference) {
                                    Toast.makeText(CartActivity.this, "We have now received your order!", Toast.LENGTH_LONG).show();
                                    StringBuilder orderItemsHtml = new StringBuilder();

                                    Double subTotal = 0.0;
                                    for (Cart cart : cartArrayList) {
                                        orderItem = new OrderItem();
                                        orderItem.setOrderId(String.valueOf(orderId));
                                        orderItem.setProduct_name(cart.getTitle());
                                        orderItem.setQty(cart.getQty());
                                        orderItem.setPrice(cart.getPrice());
                                        firestore.collection("order_items").add(orderItem).addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                            @Override
                                            public void onSuccess(DocumentReference documentReference) {
                                                sqLiteWritableDatabase.delete(
                                                        "cart",
                                                        "id = ?",
                                                        new String[]{String.valueOf(cart.getId())}
                                                );

                                                Intent intent1 = new Intent("com.javainstitute.techmobiles.UPDATE_CART_COUNT");
                                                CartActivity.this.sendBroadcast(intent1);

                                                firestore.collection("products").document(cart.getProductId()).get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                                                    @Override
                                                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                                                        if (task.isSuccessful()) {
                                                            DocumentSnapshot document = task.getResult();

                                                            if (document.exists()) {
                                                                int currentQuantity = Integer.parseInt(String.valueOf(document.get("quantity")));

                                                                if (currentQuantity != 0) {
                                                                    int newQuantity = currentQuantity - cart.getQty();

                                                                    firestore.collection("products").document(cart.getProductId()).update("quantity", newQuantity);
                                                                }
                                                            }
                                                        }
                                                    }
                                                });

                                            }

                                        });

                                        Double itemTotal = cart.getQty() * cart.getPrice();
                                        subTotal += itemTotal;

                                        orderItemsHtml.append("<tr>")
                                                .append("<td>").append(cart.getTitle()).append("</td>")
                                                .append("<td>").append(cart.getQty()).append("</td>")
                                                .append("<td>").append("Rs. " + cart.getPrice() + "0").append("</td>")
                                                .append("<td>").append("Rs. " + itemTotal + "0").append("</td>")
                                                .append("</tr>");

                                    }
                                    sendInvoiceEmail("#" + String.valueOf(orderId), dateStr, total, orderItemsHtml.toString(), subTotal);
                                }

                            });

                            NotificationManager notificationManager = getSystemService(NotificationManager.class);

                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

                                NotificationChannel notificationChannel = new NotificationChannel(
                                        "C1",
                                        "Channel1",
                                        NotificationManager.IMPORTANCE_DEFAULT
                                );

                                notificationManager.createNotificationChannel(notificationChannel);
                            }

                            Intent intent = new Intent(CartActivity.this, MyOrdersFragment.class);
                            PendingIntent pendingIntent = PendingIntent.getActivity(
                                    CartActivity.this,
                                    100,
                                    intent,
                                    PendingIntent.FLAG_IMMUTABLE
                            );

                            NotificationCompat.Action action = new NotificationCompat.Action.Builder(
                                    R.drawable.logo,
                                    "View",
                                    pendingIntent
                            ).build();

                            Notification notification = new NotificationCompat.Builder(CartActivity.this, "C1")
                                    .setContentTitle("Tech Mobiles")
                                    .setContentText("We have now received your order. Your order no is #" + orderId)
                                    .setSmallIcon(R.drawable.logo)
                                    .addAction(action)
                                    .build();

                            notificationManager.notify(1, notification);


                            finish();

                        }
                    }
                } else if (result.getResultCode() == Activity.RESULT_CANCELED) {
                    Toast.makeText(CartActivity.this, "Something went wrong!", Toast.LENGTH_LONG).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cart);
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
        user = gson.fromJson(userJson, User.class);

        textViewCartSubtotal = findViewById(R.id.textViewCartSubtotal);
        textViewDeliveryFee = findViewById(R.id.textViewDeliveryFee);
        textViewCartTotal = findViewById(R.id.textViewCartTotal);

        CheckBox checkBox = findViewById(R.id.checkBox);
        editTextCartFullName = findViewById(R.id.editTextCartFullName);
        editTextCartMobile = findViewById(R.id.editTextCartMobile);
        editTextCartAddressLine1 = findViewById(R.id.editTextCartAddressLine1);
        editTextCartAddressLine2 = findViewById(R.id.editTextCartAddressLine2);
        editTextCartCity = findViewById(R.id.editTextCartCity);
        editTextCartPostalCode = findViewById(R.id.editTextCartPostalCode);
        Button buttonPlaceOrder = findViewById(R.id.buttonPlaceOrder);


        recyclerView6 = findViewById(R.id.recyclerView6);

        if (user != null && user.getName() != null && !user.getName().isEmpty()) {

            new Thread(new Runnable() {
                @Override
                public void run() {

                    SQLiteDatabase sqLiteReadableDatabase = sqLiteHelper.getReadableDatabase();
                    String projection[] = new String[]{"id", "user_id", "product_id", "title", "price", "qty", "imageUrl"};
                    String selection = "user_id=?";
                    String selectionArgs[] = new String[]{user.getId()};

                    Cursor cursor = sqLiteReadableDatabase.query(
                            "cart",
                            projection,
                            selection,
                            selectionArgs,
                            null,
                            null,
                            null
                    );

                    while (cursor.moveToNext()) {
                        cartArrayList.add(new Cart(

                                cursor.getInt(0),
                                cursor.getString(1),
                                cursor.getString(2),
                                cursor.getString(3),
                                Double.parseDouble(cursor.getString(4)),
                                Integer.parseInt(cursor.getString(5)),
                                cursor.getString(6)
                        ));



                    }
                    cursor.close();
                    sqLiteReadableDatabase.close();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            updateTotals();
                        }
                    });

                }

            }).start();

        } else {

            new Thread(new Runnable() {
                @Override
                public void run() {

                    SQLiteDatabase sqLiteReadableDatabase = sqLiteHelper.getReadableDatabase();
                    String projection[] = new String[]{"id", "user_id", "product_id", "title", "price", "qty", "imageUrl"};
                    String selection = "user_id=?";
                    String selectionArgs[] = new String[]{"1"};

                    Cursor cursor = sqLiteReadableDatabase.query(
                            "cart",
                            projection,
                            selection,
                            selectionArgs,
                            null,
                            null,
                            null
                    );

                    while (cursor.moveToNext()) {
                        cartArrayList.add(new Cart(
                                cursor.getInt(0),
                                cursor.getString(1),
                                cursor.getString(2),
                                cursor.getString(3),
                                Double.parseDouble(cursor.getString(4)),
                                Integer.parseInt(cursor.getString(5)),
                                cursor.getString(6)
                        ));
                    }
                    cursor.close();
                    sqLiteReadableDatabase.close();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            updateTotals();
                        }
                    });

                }
            }).start();

        }


        cartAdapter = new CartItemsAdapter(this, cartArrayList, this::updateTotals);
        recyclerView6.setAdapter(cartAdapter);
        recyclerView6.setLayoutManager(new LinearLayoutManager(this));


        checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (user != null && user.getName() != null && !user.getName().isEmpty()) {
                    if (isChecked) {
                        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
                        firestore.collection("user").document(user.getId()).get()
                                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                                    @Override
                                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                                        if (documentSnapshot.exists()) {

                                            String name = documentSnapshot.getString("name");
                                            String mobile = documentSnapshot.getString("mobile");
                                            String addressLine1 = documentSnapshot.getString("address line 1");
                                            String addressLine2 = documentSnapshot.getString("address line 2");
                                            String city = documentSnapshot.getString("city");
                                            String postalCode = documentSnapshot.getString("postal code");

                                            if (addressLine1 != null && !addressLine1.isEmpty()) {
                                                editTextCartFullName.setText(name);
                                                editTextCartMobile.setText(mobile);
                                                editTextCartAddressLine1.setText(addressLine1);
                                                editTextCartAddressLine2.setText(addressLine2);
                                                editTextCartCity.setText(city);
                                                editTextCartPostalCode.setText(postalCode);
                                            } else {
                                                Toast.makeText(CartActivity.this, "Address is not found!", Toast.LENGTH_SHORT).show();
                                                checkBox.setChecked(false);
                                            }
                                        }
                                    }
                                })
                                .addOnFailureListener(new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {
                                        Toast.makeText(CartActivity.this, "Something went wrong!", Toast.LENGTH_SHORT).show();
                                        checkBox.setChecked(false);
                                    }
                                });
                    } else {
                        editTextCartFullName.setText("");
                        editTextCartMobile.setText("");
                        editTextCartAddressLine1.setText("");
                        editTextCartAddressLine2.setText("");
                        editTextCartCity.setText("");
                        editTextCartPostalCode.setText("");
                    }
                } else {
                    checkBox.setChecked(false);
                }

            }
        });

        buttonPlaceOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (user != null && user.getName() != null && !user.getName().isEmpty()) {
                    Map<String, Integer> productStockMap = new HashMap<>();

                    for (Cart cart : cartArrayList) {
                        String productId = cart.getProductId();
                        int requiredQty = cart.getQty();

                        firestore.collection("products").document(productId)
                                .get()
                                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                                    @Override
                                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                                        if (task.isSuccessful()) {
                                            DocumentSnapshot document = task.getResult();
                                            if (document.exists()) {

                                                int availableQty = Integer.parseInt(String.valueOf(document.get("quantity")));

                                                productStockMap.put(productId, availableQty);

                                                if (productStockMap.size() == cartArrayList.size()) {
                                                    boolean canProceed = true;

                                                    for (Cart c : cartArrayList) {
                                                        long available = productStockMap.getOrDefault(c.getProductId(), 0);
                                                        if (c.getQty() > available) {
                                                            canProceed = false;
                                                            Toast.makeText(CartActivity.this, c.getTitle() + " Only have " + available + " items in Stock!", Toast.LENGTH_LONG).show();
                                                            break;
                                                        }
                                                    }

                                                    if (canProceed) {
                                                        placeOrder();
                                                    }
                                                }
                                            }
                                        }

                                    }
                                });
                    }
                } else {
                    Toast.makeText(CartActivity.this, "Please sign in first", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(CartActivity.this, SignInActivity.class);
                    startActivity(intent);
                }

            }
        });

    }

    public void placeOrder() {
        String name = String.valueOf(editTextCartFullName.getText());
        String mobile = String.valueOf(editTextCartMobile.getText());
        String addressLine1 = String.valueOf(editTextCartAddressLine1.getText());
        String addressLine2 = String.valueOf(editTextCartAddressLine2.getText());
        String city = String.valueOf(editTextCartCity.getText());
        String postalCode = String.valueOf(editTextCartPostalCode.getText());

        if (!name.isEmpty() && !mobile.isEmpty() && !addressLine1.isEmpty() && !addressLine2.isEmpty() && !city.isEmpty() && !postalCode.isEmpty()) {

            firestore.collection("orders").orderBy("orderId", Query.Direction.DESCENDING).limit(1).get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                @Override
                public void onComplete(@NonNull Task<QuerySnapshot> task) {
                    if (task.isSuccessful()) {
                        QuerySnapshot querySnapshot = task.getResult();
                        if (!querySnapshot.isEmpty()) {

                            for (DocumentSnapshot document : querySnapshot) {
                                orderId = Integer.parseInt(String.valueOf(document.get("orderId"))) + 1;
                            }

                        } else {
                            orderId = 10001;
                        }
                    }
                }
            });

            initiatePayment(orderId,
                    user.getName(),
                    user.getEmail(),
                    user.getMobile(), user.getAddress_line_1(),
                    user.getAddress_line_2(),
                    user.getCity(),
                    addressLine1,
                    addressLine2,
                    city);

        } else {
            Toast.makeText(CartActivity.this, "Please enter your shipping details", Toast.LENGTH_LONG).show();
        }
    }

    public void updateTotals() {
        double subtotal = 0;
        for (Cart cart : cartArrayList) {
            subtotal += cart.getPrice() * cart.getQty();
        }

        textViewCartSubtotal.setText("Rs. " + subtotal + "0");

        double deliveryFee = (cartArrayList.size() > 0) ? 500 : 0;
        textViewDeliveryFee.setText("Rs. " + deliveryFee + "0");

        total = subtotal + deliveryFee;
        textViewCartTotal.setText("Rs. " + total + "0");


    }

    private void initiatePayment(int orderId, String name, String email, String mobile, String addressLine1, String addressLine2, String city, String DAL1, String DAL2, String DCity) {
        InitRequest req = new InitRequest();
        req.setMerchantId("1228178");       // Merchant ID
        req.setCurrency("LKR");             // Currency code LKR/USD/GBP/EUR/AUD
        req.setAmount(400.00);             // Final Amount to be charged
        req.setOrderId(String.valueOf(orderId));        // Unique Reference ID
        req.setItemsDescription("Door bell wireless");  // Item description title
        req.setCustom1("This is the custom message 1");
        req.setCustom2("This is the custom message 2");

        req.getCustomer().setFirstName(name);
        req.getCustomer().setLastName("");
        req.getCustomer().setEmail(email);
        req.getCustomer().setPhone(mobile);
        req.getCustomer().getAddress().setAddress(addressLine1 != null ? addressLine1 + "," + addressLine2 : "");
        req.getCustomer().getAddress().setCity(city != null ? city : "");
        req.getCustomer().getAddress().setCountry("Sri Lanka");

//Optional Param
        req.setNotifyUrl("https://your-callback-url.com");
        req.getCustomer().getDeliveryAddress().setAddress(DAL1 + "," + DAL2);
        req.getCustomer().getDeliveryAddress().setCity(DCity);
        req.getCustomer().getDeliveryAddress().setCountry("Sri Lanka");
        req.getItems().add(new Item(null, "Door bell wireless", 1, 1000.0));

        req.setNotifyUrl("https://your-callback-url.com");

        Intent intent = new Intent(this, PHMainActivity.class);
        intent.putExtra(PHConstants.INTENT_EXTRA_DATA, req);

        PHConfigs.setBaseUrl(PHConfigs.SANDBOX_URL);
        payHereLauncher.launch(intent);
    }

    private void sendInvoiceEmail(String orderId, String date, double totalAmount, String orderItemsHtml, double subTotal) {
        String to = user.getEmail();
        String subject = "Tech Mobiles - Invoice";

        String text = "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n" +
                "    <title>Invoice</title>\n" +
                "    <style>\n" +
                "        body { font-family: Arial, sans-serif; }\n" +
                "        .invoice-container { max-width: 600px; margin: auto; padding: 20px; border: 1px solid #ddd; }\n" +
                "        h1, h2, h3 { color: #333; }\n" +
                "        table { width: 100%; border-collapse: collapse; margin-top: 20px; }\n" +
                "        table, th, td { border: 1px solid #ddd; padding: 10px; text-align: left; }\n" +
                "        .total { text-align: right; font-weight: bold; }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class=\"invoice-container\">\n" +
                "        <h1>Tech Mobiles</h1>\n" +
                "        <h2>Invoice</h2>\n" +
                "        <p><strong>Order ID:</strong> " + orderId + "</p>\n" +
                "        <p><strong>Date:</strong> " + date + "</p>\n" +
                "        <p><strong>Name:</strong> " + editTextCartFullName.getText().toString() + "</p>\n" +
                "        <p><strong>Mobile:</strong> " + editTextCartMobile.getText().toString() + "</p>\n" +
                "        <p><strong>Address:</strong> " + editTextCartAddressLine1.getText().toString() + ", " + editTextCartAddressLine2.getText().toString() + ", " + editTextCartCity.getText().toString() + ", " + editTextCartPostalCode.getText().toString() + "</p>\n" +
                "        <h3>Order Summary</h3>\n" +
                "        <table>\n" +
                "            <thead>\n" +
                "                <tr>\n" +
                "                    <th>Product Name</th>\n" +
                "                    <th>Quantity</th>\n" +
                "                    <th>Price</th>\n" +
                "                    <th>Total</th>\n" +
                "                </tr>\n" +
                "            </thead>\n" +
                "            <tbody>\n" +
                "                " + orderItemsHtml + "\n" +
                "            </tbody>\n" +
                "        </table>\n" +
                "        <p class=\"total\">Sub Total : <strong>Rs. " + subTotal + "0</strong></p>\n" +
                "        <p class=\"total\">Delivery fee : <strong>Rs. 500.00</strong></p>\n" +
                "        <p class=\"total\">Grand Total : <strong>Rs. " + totalAmount + "0</strong></p>\n" +
                "    </div>\n" +
                "</body>\n" +
                "</html>";

        EmailService emailService = RetrofitClient.getInstance().create(EmailService.class);
        EmailRequest request = new EmailRequest(to, subject, text);

        emailService.sendEmail(request).enqueue(new Callback<EmailResponse>() {
            @Override
            public void onResponse(Call<EmailResponse> call, Response<EmailResponse> response) {
                Toast.makeText(CartActivity.this, "Invoice Email Sent!", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(Call<EmailResponse> call, Throwable t) {
                Toast.makeText(CartActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

}





