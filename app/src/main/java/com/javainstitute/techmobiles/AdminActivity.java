package com.javainstitute.techmobiles;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toolbar;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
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

public class AdminActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawerLayout2), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finishAffinity();
            }
        });

        String name = getIntent().getStringExtra("name");

        DrawerLayout drawerLayout2 = findViewById(R.id.drawerLayout2);
        Toolbar toolbar2 = findViewById(R.id.toolbar2);
        NavigationView navigationView2 = findViewById(R.id.navigation_view2);
        View headerView = navigationView2.getHeaderView(0);

        TextView textView15 = headerView.findViewById(R.id.textView15);
        textView15.setText(name);

        navigationView2.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {

                if (item.getItemId() == R.id.menu_item_manage_products) {
                    loadFragment(new ProductsManageFragment());
                }

                if (item.getItemId() == R.id.menu_item_manage_users) {
                    loadFragment(new ManageUsersFragment());
                }

                if (item.getItemId() == R.id.menu_item_manage_orders) {
                    loadFragment(new ManageOrdersFragment());
                }

                if (item.getItemId() == R.id.menu_item_monitoring) {
                    loadFragment(new MonitoringFragment());
                }

                if (item.getItemId() == R.id.menu_item_logout) {
                    SharedPreferences sharedPreferences = getSharedPreferences(
                            "com.javainstitute.techmobiles.data",
                            Context.MODE_PRIVATE
                    );

                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.remove("user").apply();

                    Intent intent = new Intent(AdminActivity.this, SignInActivity.class);
                    startActivity(intent);


                }

                toolbar2.setSubtitle(item.getTitle());
                drawerLayout2.close();

                return true;
            }
        });
    }

    private void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.fragmentContainerView3, fragment, null)
                .setReorderingAllowed(true)
                .commit();

    }
}