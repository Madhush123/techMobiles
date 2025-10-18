package com.javainstitute.techmobiles;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.FlingAnimation;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.Gson;
import com.javainstitute.techmobiles.model.FlashlightService;
import com.javainstitute.techmobiles.model.User;

public class StarterActivity extends AppCompatActivity  {
    private Handler handler = new Handler();
    private Runnable checkInternetRunnable;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_starter);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent serviceIntent = new Intent(this, FlashlightService.class);
        startService(serviceIntent);

        ConstraintLayout constraintLayout=findViewById(R.id.constraintLayout);

        SpringAnimation springAnimation1=new SpringAnimation(constraintLayout, DynamicAnimation.TRANSLATION_Y);

        SpringForce springForce1=new SpringForce();
        springForce1.setStiffness(SpringForce.STIFFNESS_VERY_LOW);
        springForce1.setDampingRatio(SpringForce.DAMPING_RATIO_HIGH_BOUNCY);
        springForce1.setFinalPosition(800f);

        springAnimation1.setSpring(springForce1);
        springAnimation1.start();

        new Handler().postDelayed(()->{

            FlingAnimation flingAnimation=new FlingAnimation(constraintLayout,DynamicAnimation.TRANSLATION_X);
            flingAnimation.start();


        },3000);

        checkInternetRunnable = new Runnable() {
            @Override
            public void run() {
                if (isInternetAvailable()) {
                    SharedPreferences sharedPreferences = getSharedPreferences(
                            "com.javainstitute.techmobiles.data",
                            Context.MODE_PRIVATE
                    );
                    String userJson = sharedPreferences.getString("user", null);

                    Gson gson = new Gson();
                    User user = gson.fromJson(userJson, User.class);

                            Intent intent;
                            if (user != null && user.getName() != null && !user.getName().isEmpty()) {

                                FirebaseFirestore firestore=FirebaseFirestore.getInstance();

                                firestore.collection("user").document(user.getId()).get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                                    @Override
                                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                                        if(task.isSuccessful()){
                                            DocumentSnapshot document=task.getResult();

                                            String status = document.getString("status");

                                            Intent intent;

                                            if(status.equals("active")){
                                                if(user.getEmail().equals("madhushan@gmail.com")&& user.getMobile().equals("0760436737")){
                                                    intent = new Intent(StarterActivity.this, AdminActivity.class);
                                                    intent.putExtra("name",user.getName());
                                                }else{

                                                    intent = new Intent(StarterActivity.this, MainActivity.class);
                                                    intent.putExtra("name",user.getName());
                                                }
                                            }else {
                                                intent = new Intent(StarterActivity.this, MainActivity.class);
                                            }

                                            startActivity(intent);
                                            finish();


                                        }
                                    }
                                });

                            } else {
                                intent = new Intent(StarterActivity.this, MainActivity.class);
                                startActivity(intent);
                                finish();

                            }

                } else {
                    Toast.makeText(StarterActivity.this, "Check your network connection...", Toast.LENGTH_SHORT).show();
                    handler.postDelayed(this, 10000);
                }
            }
        };

        handler.postDelayed(checkInternetRunnable, 3000);

    }

    private boolean isInternetAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager != null) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(connectivityManager.getActiveNetwork());
                return capabilities != null && (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR));
            } else {
                NetworkInfo activeNetwork = connectivityManager.getActiveNetworkInfo();
                return activeNetwork != null && activeNetwork.isConnected();
            }
        }
        return false;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(checkInternetRunnable);
    }


}