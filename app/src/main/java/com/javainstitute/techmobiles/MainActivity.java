package com.javainstitute.techmobiles;

import android.annotation.SuppressLint;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Typeface;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.SearchView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.Filter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.gson.Gson;
import com.javainstitute.techmobiles.adapter.HomeBrandAdapter;
import com.javainstitute.techmobiles.adapter.HomeProductAdapter;
import com.javainstitute.techmobiles.model.Brands;
import com.javainstitute.techmobiles.model.Products;
import com.javainstitute.techmobiles.model.SQLiteHelper;
import com.javainstitute.techmobiles.model.User;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private FirebaseFirestore firestore;
    private HomeProductAdapter homeProductAdapter;
    private ArrayList<Products> productHomeArrayList;
    private ArrayList<Products> originalProductList; // Store all products
    private RecyclerView recyclerView1;
    private SQLiteHelper sqLiteHelper;
    private TextView textViewCartItems;
    private User user;

    @SuppressLint({"UnspecifiedRegisterReceiverFlag", "ResourceAsColor"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        IntentFilter filter = new IntentFilter("com.javainstitute.techmobiles.UPDATE_CART_COUNT");
        registerReceiver(cartUpdateReceiver, filter);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SearchView searchView = findViewById(R.id.searchView);
        searchView.setQueryHint("Search products...");
        searchView.setIconifiedByDefault(false);

        EditText searchEditText = searchView.findViewById(androidx.appcompat.R.id.search_src_text);
        Typeface customFont = ResourcesCompat.getFont(MainActivity.this, R.font.montserrat_regular);

        searchEditText.setTextSize(16f);
        searchEditText.setTypeface(customFont);
        searchEditText.setHintTextColor(R.color.color6);
        searchEditText.setTextColor(getResources().getColor(R.color.black));

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterProducts(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterProducts(newText);
                return false;
            }
        });

        Intent receivedIntent = getIntent();
        String receivedName = receivedIntent.getStringExtra("name");

        textViewCartItems = findViewById(R.id.textViewCartItems);

        SharedPreferences sharedPreferences = getSharedPreferences(
                "com.javainstitute.techmobiles.data",
                Context.MODE_PRIVATE
        );

        String userJson = sharedPreferences.getString("user", null);

        Gson gson = new Gson();
        user = gson.fromJson(userJson, User.class);

        sqLiteHelper = new SQLiteHelper(MainActivity.this);

        ImageView profileView = findViewById(R.id.profileView);
        profileView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent2;
                if (receivedName != null && !receivedName.isEmpty()) {
                    intent2 = new Intent(MainActivity.this, ProfileActivity.class);
                    intent2.putExtra("name", receivedName);

                } else {
                    intent2 = new Intent(MainActivity.this, SignInActivity.class);
                }

                startActivity(intent2);
            }
        });

        ImageView cartView = findViewById(R.id.cartView);
        cartView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (user != null && user.getName() != null && !user.getName().isEmpty()) {
                    cartActivity(user.getId());

                } else {
                    cartActivity("1");
                }
            }
        });


        RecyclerView recyclerView2 = findViewById(R.id.recyclerView2);
        ArrayList<Brands> brandHomeArrayList = new ArrayList<>();
        HomeBrandAdapter homeBrandAdapter = new HomeBrandAdapter(brandHomeArrayList, this::filterProductsByBrand);

        firestore = FirebaseFirestore.getInstance();

        firestore.collection("brand").orderBy("name", Query.Direction.ASCENDING)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot documentSnapshots, @Nullable FirebaseFirestoreException error) {
                        if (documentSnapshots != null) {
                            brandHomeArrayList.clear();
                            for (DocumentSnapshot document : documentSnapshots) {

                                brandHomeArrayList.add(

                                        new Brands(
                                                String.valueOf(document.get("name"))

                                        )
                                );

                                homeBrandAdapter.notifyDataSetChanged();

                            }
                        }
                    }
                });

        recyclerView2.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerView2.setAdapter(homeBrandAdapter);

        recyclerView1 = findViewById(R.id.recyclerView1);
        productHomeArrayList = new ArrayList<>();
        originalProductList = new ArrayList<>();
        homeProductAdapter = new HomeProductAdapter(this, productHomeArrayList);
        recyclerView1.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerView1.setAdapter(homeProductAdapter);
        loadProducts();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finishAffinity();
            }
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCartCount();
    }


    public int getCartItemCount(String userId) {
        int count = 0;
        SQLiteDatabase readableDatabase = sqLiteHelper.getReadableDatabase();
        String query = "SELECT * FROM cart WHERE user_id = ?";
        Cursor cursor = readableDatabase.rawQuery(query, new String[]{String.valueOf(userId)});

        if (cursor != null) {
            if (cursor.getCount() > 0) {
                count = cursor.getCount();
            }
        }

        cursor.close();
        readableDatabase.close();
        return count;
    }

    private void updateCartCount() {
        SharedPreferences sharedPreferences = getSharedPreferences("com.javainstitute.techmobiles.data", Context.MODE_PRIVATE);

        String userJson = sharedPreferences.getString("user", null);
        Gson gson = new Gson();
        User user = gson.fromJson(userJson, User.class);
        String userId = (user != null) ? user.getId() : "1";

        int cartCount = getCartItemCount(userId);

        if (cartCount > 0) {
            textViewCartItems.setText(String.valueOf(cartCount));
            textViewCartItems.setVisibility(View.VISIBLE);
        } else {
            textViewCartItems.setVisibility(View.GONE);
        }
    }

    private final BroadcastReceiver cartUpdateReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            updateCartCount();
        }
    };

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(cartUpdateReceiver);
    }

    private void cartActivity(String userId) {
        SQLiteHelper sqLiteHelper = new SQLiteHelper(MainActivity.this);
        SQLiteDatabase db = sqLiteHelper.getReadableDatabase();

        String query = "SELECT * FROM cart WHERE user_id = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        if (cursor != null && cursor.getCount() > 0) {

            cursor.close();
            db.close();

            Intent intent = new Intent(MainActivity.this, CartActivity.class);
            startActivity(intent);
        } else {
            cursor.close();
            db.close();
            Toast.makeText(MainActivity.this, "Your cart is empty!", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadProducts() {
        firestore.collection("products").where(
                        Filter.or(
                                Filter.equalTo("status", "Approved"),
                                Filter.equalTo("status", "Enabled")
                        )
                )

                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot documentSnapshots, @Nullable FirebaseFirestoreException error) {
                        if (documentSnapshots != null) {

                            productHomeArrayList.clear();
                            originalProductList.clear();

                            for (DocumentSnapshot document : documentSnapshots) {


                                Products products = new Products(
                                        (document.getId()),
                                        String.valueOf(document.get("userId")),
                                        String.valueOf(document.get("brand")),
                                        String.valueOf(document.get("title")),
                                        String.valueOf(document.get("description")),
                                        String.valueOf(document.get("memory")),
                                        String.valueOf(document.get("storage")),
                                        String.valueOf(document.get("condition")),
                                        Integer.parseInt(String.valueOf(document.get("quantity"))),
                                        Double.parseDouble(String.valueOf(document.get("price"))),
                                        String.valueOf(document.get("status")),
                                        document.getTimestamp("date").toDate(),
                                        String.valueOf(document.get("imageUrl"))

                                );
                                productHomeArrayList.add(products);

                                originalProductList.add(products);
                            }
                            homeProductAdapter.notifyDataSetChanged();
                        }
                    }
                });
    }


    private void filterProductsByBrand(String brand) {

        productHomeArrayList.clear();

        if (brand.equals("All")) {
            productHomeArrayList.addAll(originalProductList);
        } else {
            for (Products product : originalProductList) {
                if (product.getBrand().equalsIgnoreCase(brand)) {
                    productHomeArrayList.add(product);
                }
            }
        }

        homeProductAdapter.notifyDataSetChanged();
    }

    private void filterProducts(String keyword) {

        ArrayList<Products> filteredProductList = new ArrayList<>();

        for (Products product : originalProductList) { // Always filter from the original list
            if (product.getTitle().toLowerCase().contains(keyword.toLowerCase())) {
                filteredProductList.add(product);
            }
        }

        homeProductAdapter.updateList(filteredProductList);
    }
    
}