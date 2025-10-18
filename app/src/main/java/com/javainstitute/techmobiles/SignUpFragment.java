package com.javainstitute.techmobiles;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.Filter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SignUpFragment extends Fragment {

    private static final int PICK_IMAGE_REQUEST = 102;
    private Uri imageUri = null;
    private ImageView imageView2;
    private String imageUrl = "";
    private FirebaseFirestore firestore;
    private EditText editTextName;
    private EditText editTextMobile;
    private EditText editTextEmail;
    private EditText editTextPassword;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sign_up, container, false);
        Button button3 = view.findViewById(R.id.button3);
        button3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
                transaction.replace(R.id.fragmentContainerView1, new SignInFragment())
                        .setReorderingAllowed(true)
                        .commit();
            }
        });
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        imageView2 = getView().findViewById(R.id.imageView2);
        imageView2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(intent, PICK_IMAGE_REQUEST);
            }
        });

        firestore = FirebaseFirestore.getInstance();


        Button button4 = view.findViewById(R.id.button4);
        button4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                editTextName = view.findViewById(R.id.editTextName1);
                editTextMobile = view.findViewById(R.id.editTextPhone1);
                editTextEmail = view.findViewById(R.id.editTextEmailAddress2);
                editTextPassword = view.findViewById(R.id.editTextPassword2);

                String name = String.valueOf(editTextName.getText());
                String mobile = String.valueOf(editTextMobile.getText());
                String email = String.valueOf(editTextEmail.getText());
                String password = String.valueOf(editTextPassword.getText());

                if (name.isEmpty()) {
                    Toast.makeText(requireContext(), "Please enter your Name", Toast.LENGTH_LONG).show();
                } else if (mobile.isEmpty()) {
                    Toast.makeText(requireContext(), "Please enter your Mobile Number", Toast.LENGTH_LONG).show();
                } else if (!mobile.matches("^07[01245678]{1}[0-9]{7}$")) {
                    Toast.makeText(requireContext(), "Please enter a valid Mobile Number", Toast.LENGTH_LONG).show();
                } else if (email.isEmpty()) {
                    Toast.makeText(requireContext(), "Please Enter Your Email", Toast.LENGTH_LONG).show();
                } else if (!email.matches("^[a-zA-Z0-9_!#$%&’*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$")) {
                    Toast.makeText(requireContext(), "Please enter a valid Email", Toast.LENGTH_LONG).show();
                } else if (password.isEmpty()) {
                    Toast.makeText(requireContext(), "Please Enter Your Password", Toast.LENGTH_LONG).show();

                } else {
                    HashMap<String, Object> document = new HashMap<>();
                    document.put("name", name);
                    document.put("mobile", mobile);
                    document.put("email", email);
                    document.put("password", password);
                    document.put("status", "active");
                    document.put("imageUrl", imageUrl);


                    firestore.collection("user").get()
                            .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                @Override
                                public void onComplete(@NonNull Task<QuerySnapshot> task) {

                                    firestore.collection("user")
                                            .where(
                                                    Filter.or(
                                                            Filter.equalTo("mobile", mobile),
                                                            Filter.equalTo("email", email)
                                                    )
                                            ).get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                                @Override
                                                public void onComplete(@NonNull Task<QuerySnapshot> task) {

                                                    if (task.isSuccessful()) {
                                                        QuerySnapshot querySnapshot = task.getResult();
                                                        if (!querySnapshot.isEmpty()) {

                                                            Toast.makeText(getContext(), "Mobile number or Email already exists!", Toast.LENGTH_SHORT).show();

                                                        } else {

                                                            if (imageUri != null) {
                                                                try {
                                                                    InputStream inputStream = requireContext().getContentResolver().openInputStream(imageUri);
                                                                    byte[] imageData = new byte[inputStream.available()];
                                                                    inputStream.read(imageData);
                                                                    inputStream.close();

                                                                    String base64Image = Base64.encodeToString(imageData, Base64.DEFAULT);
                                                                    OkHttpClient client = new OkHttpClient();
                                                                    RequestBody requestBody = new FormBody.Builder()
                                                                            .add("key", "e9a46848294498735da51354e6f80b92")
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
                                                                                    Toast.makeText(requireContext(), "User registration failed!", Toast.LENGTH_SHORT).show();
                                                                                }
                                                                            });
                                                                        }

                                                                        @Override
                                                                        public void onResponse(Call call, Response response) throws IOException {
                                                                            try {
                                                                                JSONObject jsonObject = new JSONObject(response.body().string());
                                                                                imageUrl = jsonObject.getJSONObject("data").getString("url");

                                                                                document.put("imageUrl", imageUrl);

                                                                                registerUser(document);
                                                                            } catch (JSONException e) {
                                                                                e.printStackTrace();
                                                                            }
                                                                        }
                                                                    });

                                                                } catch (Exception e) {
                                                                    e.printStackTrace();
                                                                }
                                                            } else {
                                                                document.put("imageUrl", "");
                                                                registerUser(document);
                                                            }

                                                        }

                                                    }

                                                }
                                            });

                                }
                            }).addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    Toast.makeText(requireContext(), "Something went wrong!", Toast.LENGTH_LONG).show();
                                }
                            });

                }


            }
        });


    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            imageUri = data.getData();
            imageView2.setImageURI(imageUri);
        }
    }

    private void registerUser(HashMap<String, Object> document) {
        firestore.collection("user").add(document)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference documentReference) {
                        getActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(requireContext(), "Account created successfully!", Toast.LENGTH_LONG).show();

                                editTextName.setText("");
                                editTextMobile.setText("");
                                editTextEmail.setText("");
                                editTextPassword.setText("");
                                editTextName.requestFocus();
                                imageUrl = "";
                                imageUri = null;
                                imageView2.setImageResource(R.drawable.profile);
                            }
                        });


                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {

                        Toast.makeText(requireContext(), "Something went wrong!", Toast.LENGTH_LONG).show();
                    }
                });

    }
}