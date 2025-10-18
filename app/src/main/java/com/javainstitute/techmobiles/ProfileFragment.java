package com.javainstitute.techmobiles;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.provider.MediaStore;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.gson.Gson;
import com.javainstitute.techmobiles.model.User;
import com.squareup.picasso.Picasso;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.HashMap;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ProfileFragment extends Fragment {
    private static final int PICK_IMAGE_REQUEST = 102;
    private Uri imageUri = null;
    private ImageView imageView5;
    private String imageUrl = "";
    private FirebaseFirestore firebaseFirestore;
    private String email;
    private String mobile;
    private String password;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String postalCode;
    private User user;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferences sharedPreferences = requireContext().getSharedPreferences(
                "com.javainstitute.techmobiles.data",
                Context.MODE_PRIVATE
        );

        String userJson = sharedPreferences.getString("user", null);

        Gson gson = new Gson();
        user = gson.fromJson(userJson, User.class);

        String id = user.getId();
        String name = user.getName();

        TextView textView12 = getView().findViewById(R.id.textView12);
        textView12.setText(name);

        TextView editTextEmail3 = getView().findViewById(R.id.editTextEmail3);
        TextView editTextMobile3 = getView().findViewById(R.id.editTextMobile3);
        TextView editTextPassword3 = view.findViewById(R.id.editTextPassword3);

        TextView editTextAddressLine1 = getView().findViewById(R.id.editTextAddressLine1);
        TextView editTextAddressLine2 = getView().findViewById(R.id.editTextAddressLine2);
        TextView editTextCity = getView().findViewById(R.id.editTextCity);
        TextView editTextPostalCode = getView().findViewById(R.id.editTextPostalCode);
        imageView5 = getView().findViewById(R.id.imageView5);

        imageView5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(intent, PICK_IMAGE_REQUEST);
            }
        });

        firebaseFirestore = FirebaseFirestore.getInstance();

        firebaseFirestore.collection("user").document(id).addSnapshotListener(new EventListener<DocumentSnapshot>() {
            @Override
            public void onEvent(@Nullable DocumentSnapshot document, @Nullable FirebaseFirestoreException error) {

                if (document != null) {

                    editTextEmail3.setText(String.valueOf(document.get("email")));
                    editTextMobile3.setText(String.valueOf(document.get("mobile")));
                    editTextPassword3.setText(String.valueOf(document.get("password")));

                    editTextAddressLine1.setText(document.getString("address line 1") != null ? document.getString("address line 1") : "");
                    editTextAddressLine2.setText(document.getString("address line 2") != null ? document.getString("address line 2") : "");
                    editTextCity.setText(document.getString("city") != null ? document.getString("city") : "");
                    editTextPostalCode.setText(document.getString("postal code") != null ? document.getString("postal code") : "");
                    editTextPostalCode.setText(document.getString("postal code") != null ? document.getString("postal code") : "");
                    String imageUrl = document.getString("imageUrl") != null ? document.getString("imageUrl") : "";

                    if (!imageUrl.isEmpty()) {
                        Picasso.get().load(imageUrl).into(imageView5);
                    }

                }
            }
        });


        Button button5 = view.findViewById(R.id.button5);
        button5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                email = String.valueOf(editTextEmail3.getText());
                mobile = String.valueOf(editTextMobile3.getText());
                password = String.valueOf(editTextPassword3.getText());
                addressLine1 = String.valueOf(editTextAddressLine1.getText());
                addressLine2 = String.valueOf(editTextAddressLine2.getText());
                city = String.valueOf(editTextCity.getText());
                postalCode = String.valueOf(editTextPostalCode.getText());

                if (email.isEmpty()) {
                    Toast.makeText(requireContext(), "Please Enter Your Email", Toast.LENGTH_LONG).show();
                } else if (!email.matches("^[a-zA-Z0-9_!#$%&’*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$")) {
                    Toast.makeText(requireContext(), "Please enter a valid Email", Toast.LENGTH_LONG).show();
                } else if (mobile.isEmpty()) {
                    Toast.makeText(requireContext(), "Please enter your Mobile Number", Toast.LENGTH_LONG).show();
                } else if (!mobile.matches("^07[01245678]{1}[0-9]{7}$")) {
                    Toast.makeText(requireContext(), "Please enter a valid Mobile Number", Toast.LENGTH_LONG).show();
                } else if (password.isEmpty()) {
                    Toast.makeText(requireContext(), "Please Enter Your Password", Toast.LENGTH_LONG).show();
                } else if (addressLine1.isEmpty()) {
                    Toast.makeText(requireContext(), "Please fill address line 1", Toast.LENGTH_LONG).show();
                } else if (addressLine2.isEmpty()) {
                    Toast.makeText(requireContext(), "Please fill address line 2", Toast.LENGTH_LONG).show();
                } else if (city.isEmpty()) {
                    Toast.makeText(requireContext(), "Please enter your city", Toast.LENGTH_LONG).show();
                } else if (postalCode.isEmpty()) {
                    Toast.makeText(requireContext(), "Please enter your postal code", Toast.LENGTH_LONG).show();
                } else {

                    if (user.getEmail().equals(email) && user.getMobile().equals(mobile)) {

                        updateProfile();

                    } else {
                        Intent intent = new Intent(requireContext(), SignInActivity.class);

                        if (!user.getEmail().equals(email)) {

                            firebaseFirestore.collection("user").whereEqualTo(
                                    "email", email
                            ).get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                @Override
                                public void onComplete(@NonNull Task<QuerySnapshot> task) {

                                    if (task.isSuccessful()) {
                                        QuerySnapshot querySnapshot = task.getResult();
                                        if (!querySnapshot.isEmpty()) {
                                            Toast.makeText(requireContext(), "Email already exist!", Toast.LENGTH_LONG).show();
                                        } else {

                                            updateProfile();

                                            Toast.makeText(requireContext(), "Please Sign In again!", Toast.LENGTH_LONG).show();

                                            SharedPreferences.Editor editor = sharedPreferences.edit();
                                            editor.remove("user").apply();

                                            startActivity(intent);
                                        }
                                    }

                                }
                            });

                        } else if (!user.getMobile().equals(mobile)) {
                            firebaseFirestore.collection("user").whereEqualTo(
                                    "mobile", mobile
                            ).get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                @Override
                                public void onComplete(@NonNull Task<QuerySnapshot> task) {

                                    if (task.isSuccessful()) {
                                        QuerySnapshot querySnapshot = task.getResult();
                                        if (!querySnapshot.isEmpty()) {
                                            Toast.makeText(requireContext(), "Mobile Number already exist!", Toast.LENGTH_LONG).show();
                                        } else {

                                            updateProfile();

                                            Toast.makeText(requireContext(), "Please Sign In again!", Toast.LENGTH_LONG).show();

                                            SharedPreferences.Editor editor = sharedPreferences.edit();
                                            editor.remove("user").apply();

                                            startActivity(intent);
                                        }
                                    }

                                }
                            });
                        } else {
                            updateProfile();

                            Toast.makeText(requireContext(), "Please Sign In again!", Toast.LENGTH_LONG).show();

                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.remove("user").apply();

                            startActivity(intent);
                        }


                    }

                }


            }


        });
    }

    private void updateProfile() {
        if (imageUri != null) {
            try {
                InputStream inputStream = requireContext().getContentResolver().openInputStream(imageUri);
                byte[] imageData = new byte[inputStream.available()];
                inputStream.read(imageData);
                inputStream.close();

                String base64Image = Base64.encodeToString(imageData, Base64.DEFAULT);

                OkHttpClient client = new OkHttpClient();
                RequestBody requestBody = new FormBody.Builder()
                        .add("key", "e9a46848294498735da51354e6f80b92")  // Replace with your API Key
                        .add("image", base64Image)
                        .build();

                Request request = new Request.Builder()
                        .url("https://api.imgbb.com/1/upload")
                        .post(requestBody)
                        .build();

                client.newCall(request).enqueue(new Callback() {
                    @Override
                    public void onFailure(Call call, IOException e) {
                        getActivity().runOnUiThread(new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            Toast.makeText(requireContext(), "Profile Update failed!", Toast.LENGTH_SHORT).show();
                                                        }
                                                    }

                        );
                    }

                    @Override
                    public void onResponse(Call call, Response response) throws IOException {
                        try {
                            JSONObject jsonObject = new JSONObject(response.body().string());
                            imageUrl = jsonObject.getJSONObject("data").getString("url");

                            HashMap<String, Object> document = new HashMap<>();
                            document.put("email", email);
                            document.put("mobile", mobile);
                            document.put("password", password);
                            document.put("address line 1", addressLine1);
                            document.put("address line 2", addressLine2);
                            document.put("city", city);
                            document.put("postal code", postalCode);
                            document.put("imageUrl", imageUrl);

                            firebaseFirestore.collection("user").document(user.getId()).update(document).addOnSuccessListener(new OnSuccessListener<Void>() {
                                @Override
                                public void onSuccess(Void unused) {
                                    Toast.makeText(requireContext(), "Profile Update successful!", Toast.LENGTH_LONG).show();
                                    imageUrl = "";
                                    imageUri = null;
                                }
                            }).addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    Toast.makeText(requireContext(), "Something went wrong!", Toast.LENGTH_LONG).show();
                                }
                            });

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            HashMap<String, Object> document = new HashMap<>();
            document.put("email", email);
            document.put("mobile", mobile);
            document.put("password", password);
            document.put("address line 1", addressLine1);
            document.put("address line 2", addressLine2);
            document.put("city", city);
            document.put("postal code", postalCode);

            firebaseFirestore.collection("user").document(user.getId()).update(document).addOnSuccessListener(new OnSuccessListener<Void>() {
                @Override
                public void onSuccess(Void unused) {
                    Toast.makeText(requireContext(), "profile Update successful!", Toast.LENGTH_LONG).show();

                    imageUrl = "";
                    imageUri = null;
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    Toast.makeText(requireContext(), "Something went wrong!", Toast.LENGTH_LONG).show();
                }
            });

        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            imageUri = data.getData();
            imageView5.setImageURI(imageUri);
        }
    }
}