package com.javainstitute.techmobiles;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Bundle;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Filter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.gson.Gson;
import com.javainstitute.techmobiles.model.User;

public class SignInFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sign_in, container, false);
        Button button2 = view.findViewById(R.id.button2);
        button2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
                transaction.replace(R.id.fragmentContainerView1, new SignUpFragment())
                        .setReorderingAllowed(true)
                        .commit();
            }
        });

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        Button button1 = view.findViewById(R.id.button1);
        button1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                EditText editTextEmailAddress1 = view.findViewById(R.id.editTextEmailAddress1);
                EditText editTexPassword1 = view.findViewById(R.id.editTexPassword1);

                String email = String.valueOf(editTextEmailAddress1.getText());
                String password = String.valueOf(editTexPassword1.getText());

                if (email.isEmpty()) {
                    Toast.makeText(requireContext(), "Please enter your Email", Toast.LENGTH_LONG).show();
                } else if (password.isEmpty()) {
                    Toast.makeText(requireContext(), "Please enter your Password", Toast.LENGTH_LONG).show();
                } else {

                    firestore.collection("user")
                            .where(
                                    Filter.and(
                                            Filter.equalTo("email", email),
                                            Filter.equalTo("password", password),
                                            Filter.equalTo("status", "active")
                                    )

                            )
                            .get()
                            .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                @Override
                                public void onComplete(@NonNull Task<QuerySnapshot> task) {

                                    if (task.isSuccessful()) {
                                        QuerySnapshot querySnapshot = task.getResult();

                                        if (!querySnapshot.isEmpty()) {

                                            for (DocumentSnapshot document : querySnapshot) {
                                                String id = String.valueOf(document.getId());
                                                String name = String.valueOf(document.get("name"));
                                                String mobile = String.valueOf(document.get("mobile"));
                                                String email = String.valueOf(document.get("email"));

                                                User user = new User();
                                                user.setId(id);
                                                user.setName(name);
                                                user.setMobile(mobile);
                                                user.setEmail(email);

                                                Gson gson = new Gson();
                                                String userJson = gson.toJson(user);
                                                Log.i("app-log", userJson);

                                                SharedPreferences sharedPreferences = requireContext().getSharedPreferences(
                                                        "com.javainstitute.techmobiles.data",
                                                        Context.MODE_PRIVATE
                                                );

                                                SharedPreferences.Editor editor = sharedPreferences.edit();
                                                editor.putString("user", userJson)
                                                        .apply();

                                                if (email.equals("madhushan@gmail.com") && mobile.equals("0760436737")) {
                                                    Intent intent1 = new Intent(getContext(), AdminActivity.class);
                                                    intent1.putExtra("name", name);
                                                    startActivity(intent1);
                                                } else {
                                                    SQLiteHelper sqLiteHelper = new SQLiteHelper(requireContext(), "techmobiles.db", null, 1);

                                                    new Thread(() -> {
                                                        SQLiteDatabase db = sqLiteHelper.getWritableDatabase();

                                                        ContentValues values = new ContentValues();
                                                        values.put("user_id", id);
                                                        db.update("cart", values, null, null);

                                                        Cursor cursor = db.rawQuery(
                                                                "SELECT product_id, SUM(qty) AS total_qty, MAX(id) AS max_id FROM cart WHERE user_id = ? GROUP BY product_id",
                                                                new String[]{id}
                                                        );

                                                        while (cursor.moveToNext()) {
                                                            String productId = cursor.getString(0);
                                                            int totalQty = cursor.getInt(1);
                                                            int maxId = cursor.getInt(2);

                                                            ContentValues updateValues = new ContentValues();
                                                            updateValues.put("qty", totalQty);
                                                            db.update("cart", updateValues, "id = ?", new String[]{String.valueOf(maxId)});

                                                            db.delete("cart", "user_id = ? AND product_id = ? AND id != ?", new String[]{id, productId, String.valueOf(maxId)});
                                                        }

                                                        cursor.close();
                                                        db.close();

                                                    }).start();

                                                    Intent intent2 = new Intent(getContext(), MainActivity.class);
                                                    intent2.putExtra("name", name);
                                                    startActivity(intent2);
                                                }


                                            }

                                            editTexPassword1.setText("");
                                            editTextEmailAddress1.setText("");

                                        } else {
                                            Toast.makeText(requireContext(), "Invalid Email or Password!", Toast.LENGTH_LONG).show();
                                        }
                                    }

                                }
                            }).addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    Toast.makeText(requireContext(), "Something went wrong!", Toast.LENGTH_LONG).show();
                                }
                            });

                }

                //getView().findViewById(R.id.)

            }

            class SQLiteHelper extends SQLiteOpenHelper {

                public SQLiteHelper(@Nullable Context context, @Nullable String name, @Nullable SQLiteDatabase.CursorFactory factory, int version) {
                    super(context, name, factory, version);
                }

                @Override
                public void onCreate(SQLiteDatabase db) {

                    db.execSQL("CREATE TABLE `cart` (\n" +
                            "  `id` INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,\n" +
                            "  `user_id` VARCHAR(45) NOT NULL,\n" +
                            "  `product_id` VARCHAR(45) NOT NULL,\n" +
                            "  `title` VARCHAR(45) NOT NULL,\n" +
                            "  `price` VARCHAR(45) NOT NULL,\n" +
                            "  `qty` VARCHAR(45) NOT NULL,\n" +
                            "  `imageUrl` VARCHAR(45) NOT NULL)");
                }

                @Override
                public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

                }
            }
        });

        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Navigate to MainActivity
                Intent intent = new Intent(requireContext(), MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Clears the back stack
                startActivity(intent);
            }
        });

    }


}