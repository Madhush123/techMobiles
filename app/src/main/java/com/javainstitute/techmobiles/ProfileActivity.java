package com.javainstitute.techmobiles;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toolbar;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.google.android.material.navigation.NavigationView;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawerLayout1), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        String name = getIntent().getStringExtra("name");

        DrawerLayout drawerLayout1 = findViewById(R.id.drawerLayout1);
        Toolbar toolbar1 = findViewById(R.id.toolbar1);
        NavigationView navigationView1 = findViewById(R.id.navigation_view1);
        View headerView = navigationView1.getHeaderView(0);

        TextView textView8 = headerView.findViewById(R.id.textView8);
        textView8.setText(name);


        navigationView1.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {


                if (item.getItemId() == R.id.menu_item_my_profile) {
                    loadFragment(new ProfileFragment());
                }

                if (item.getItemId() == R.id.menu_item_add_products) {
                    loadFragment(new AddProductsFragment());
                }

                if (item.getItemId() == R.id.menu_item_my_products) {
                    loadFragment(new MyProductsFragment());
                }

                if (item.getItemId() == R.id.menu_item_my_orders) {
                    loadFragment(new MyOrdersFragment());
                }

                if (item.getItemId() == R.id.menu_item_logout) {
                    SharedPreferences sharedPreferences = getSharedPreferences(
                            "com.javainstitute.techmobiles.data",
                            Context.MODE_PRIVATE
                    );

                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.remove("user").apply();


                    Intent intent = new Intent(ProfileActivity.this, SignInActivity.class);
                    startActivity(intent);


                }

                toolbar1.setSubtitle(item.getTitle());
                drawerLayout1.close();

                return true;
            }
        });

    }

    private void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.fragmentContainerView2, fragment, null)
                .setReorderingAllowed(true)
                .commit();

    }

}