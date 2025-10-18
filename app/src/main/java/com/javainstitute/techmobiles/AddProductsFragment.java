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
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.gson.Gson;
import com.javainstitute.techmobiles.adapter.BrandAdapter;
import com.javainstitute.techmobiles.model.Brands;
import com.javainstitute.techmobiles.model.User;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AddProductsFragment extends Fragment {
    private static final int PICK_IMAGE_REQUEST = 102;
    private Uri imageUri = null;
    private ImageView imageViewProduct;
    private String imageUrl = "";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_products, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        EditText editTextTitle = getView().findViewById(R.id.editTextTitle1);
        EditText editTextDescription = getView().findViewById(R.id.editTextDescription1);
        EditText editTextQuantity = getView().findViewById(R.id.editTextQuantity1);
        EditText editTextPrice = getView().findViewById(R.id.editTextPrice1);

        Spinner spinnerMemory = getView().findViewById(R.id.spinnerMemory1);
        Spinner spinnerStorage = getView().findViewById(R.id.spinnerStorage1);
        Spinner spinnerCondition = getView().findViewById(R.id.spinnerCondition1);
        Spinner spinnerBrand = getView().findViewById(R.id.spinnerBrand1);

        List<String> memoryArray = new ArrayList<>();
        memoryArray.add("----Select Memory---");

        List<String> storageArray = new ArrayList<>();
        storageArray.add("----Select Storage---");

        List<String> conditionArray = new ArrayList<>();
        conditionArray.add("----Select Condition---");

        ArrayList<Brands> brandArray = new ArrayList<>();
        brandArray.add(new Brands(R.drawable.brand, "---Select Brand---"));

        firestore.collection("memory")
                .orderBy("id", Query.Direction.ASCENDING)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {

                        if (task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                memoryArray.add(document.getString("value"));
                            }
                        }

                    }
                });

        firestore.collection("storage")
                .orderBy("id", Query.Direction.ASCENDING)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {

                        if (task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                storageArray.add(document.getString("value"));
                            }
                        }

                    }
                });

        firestore.collection("condition")
                .orderBy("id", Query.Direction.ASCENDING)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {

                        if (task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                conditionArray.add(document.getString("condition"));
                            }
                        }

                    }
                });

        firestore.collection("brand").whereNotEqualTo("name", "All").orderBy("name", Query.Direction.ASCENDING)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {

                        if (task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                String brandName = document.getString("name");

                                int resourceId = getDrawableResourceIdByName(brandName);
                                brandArray.add(new Brands(resourceId, brandName));
                            }
                        }

                    }
                });

        ArrayAdapter<String> memoryArrayAdapter = new ArrayAdapter<>(
                requireContext(),
                R.layout.custom_spinner_item1,
                memoryArray
        );

        ArrayAdapter<String> storageArrayAdapter = new ArrayAdapter<>(
                requireContext(),
                R.layout.custom_spinner_item1,
                storageArray
        );

        ArrayAdapter<String> conditionArrayAdapter = new ArrayAdapter<>(
                requireContext(),
                R.layout.custom_spinner_item1,
                conditionArray
        );

        BrandAdapter brandArrayAdapter = new BrandAdapter(
                requireContext(),
                R.layout.custom_spinner_item_brand,
                brandArray
        );

        spinnerMemory.setAdapter(memoryArrayAdapter);
        spinnerStorage.setAdapter(storageArrayAdapter);
        spinnerCondition.setAdapter(conditionArrayAdapter);
        spinnerBrand.setAdapter(brandArrayAdapter);


        SharedPreferences sharedPreferences = requireContext().getSharedPreferences(
                "com.javainstitute.techmobiles.data",
                Context.MODE_PRIVATE
        );

        String userJson = sharedPreferences.getString("user", null);

        Gson gson = new Gson();
        User user = gson.fromJson(userJson, User.class);
        String id = user.getId();

        imageViewProduct = getView().findViewById(R.id.imageViewProduct1);
        imageViewProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(intent, PICK_IMAGE_REQUEST);
            }
        });

        Button button6 = getView().findViewById(R.id.button7);
        button6.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Brands selectedBrand = (Brands) spinnerBrand.getSelectedItem();
                String brand = selectedBrand.getName();

                String title = editTextTitle.getText().toString();
                String description = editTextDescription.getText().toString();
                String memory = spinnerMemory.getSelectedItem().toString();
                String storage = spinnerStorage.getSelectedItem().toString();
                String condition = spinnerCondition.getSelectedItem().toString();
                String quantityStr = editTextQuantity.getText().toString().trim();
                String priceStr = editTextPrice.getText().toString().trim();

                if (brand.equals("---Select Brand---")) {
                    Toast.makeText(requireContext(), "Please select product brand", Toast.LENGTH_LONG).show();
                } else if (title.isEmpty()) {
                    Toast.makeText(requireContext(), "Please enter product title", Toast.LENGTH_LONG).show();
                } else if (description.isEmpty()) {
                    Toast.makeText(requireContext(), "Please enter product description", Toast.LENGTH_LONG).show();
                } else if (memory.equals("----Select Memory---")) {
                    Toast.makeText(requireContext(), "Please select product memory", Toast.LENGTH_LONG).show();
                } else if (storage.equals("----Select Storage---")) {
                    Toast.makeText(requireContext(), "Please select product storage", Toast.LENGTH_LONG).show();
                } else if (condition.equals("----Select Condition---")) {
                    Toast.makeText(requireContext(), "Please select product condition", Toast.LENGTH_LONG).show();
                } else if (quantityStr.isEmpty()) {
                    Toast.makeText(requireContext(), "Please enter product quantity", Toast.LENGTH_LONG).show();
                } else if (priceStr.isEmpty()) {
                    Toast.makeText(requireContext(), "Please enter product price", Toast.LENGTH_LONG).show();
                } else if (imageUri == null) {
                    Toast.makeText(requireContext(), "Please select product image", Toast.LENGTH_SHORT).show();
                } else {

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
                                                                    Toast.makeText(requireContext(), "Product Register failed!", Toast.LENGTH_SHORT).show();
                                                                }
                                                            }

                                );
                            }

                            @Override
                            public void onResponse(Call call, Response response) throws IOException {
                                try {
                                    JSONObject jsonObject = new JSONObject(response.body().string());
                                    imageUrl = jsonObject.getJSONObject("data").getString("url");

                                    Date date = new Date();
                                    HashMap<String, Object> document = new HashMap<>();
                                    document.put("userId", id);
                                    document.put("brand", brand);
                                    document.put("title", title);
                                    document.put("description", description);
                                    document.put("memory", memory);
                                    document.put("storage", storage);
                                    document.put("condition", condition);
                                    document.put("quantity", quantityStr);
                                    document.put("status", "Not Approved");
                                    document.put("price", priceStr);
                                    document.put("date", date);
                                    document.put("imageUrl", imageUrl);

                                    firestore.collection("products").add(document).addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                        @Override
                                        public void onSuccess(DocumentReference documentReference) {
                                            getActivity().runOnUiThread(new Runnable() {
                                                                            @Override
                                                                            public void run() {
                                                                                Toast.makeText(requireContext(), "Product registered successful!", Toast.LENGTH_LONG).show();

                                                                                editTextTitle.setText("");
                                                                                editTextDescription.setText("");
                                                                                spinnerBrand.setSelection(0);
                                                                                spinnerMemory.setSelection(0);
                                                                                spinnerStorage.setSelection(0);
                                                                                spinnerCondition.setSelection(0);
                                                                                editTextQuantity.setText("");
                                                                                editTextPrice.setText("");
                                                                                editTextTitle.requestFocus();
                                                                                imageUrl = "";
                                                                                imageUri = null;
                                                                                imageViewProduct.setImageURI(null);
                                                                            }
                                                                        }

                                            );


                                        }
                                    }).addOnFailureListener(new OnFailureListener() {
                                        @Override
                                        public void onFailure(@NonNull Exception e) {
                                            getActivity().runOnUiThread(new Runnable() {
                                                                            @Override
                                                                            public void run() {
                                                                                Toast.makeText(requireContext(), "Something went wong!", Toast.LENGTH_LONG).show();
                                                                            }
                                                                        }

                                            );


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


                }


            }
        });


    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            imageUri = data.getData();
            imageViewProduct.setImageURI(imageUri);
        }
    }

    private int getDrawableResourceIdByName(String brandName) {
        Context context = requireContext();
        int resourceId = context.getResources().getIdentifier(
                brandName.toLowerCase().replace(" ", "_"),
                "drawable",
                context.getPackageName()
        );

        return resourceId != 0 ? resourceId : R.drawable.brand;
    }

}

