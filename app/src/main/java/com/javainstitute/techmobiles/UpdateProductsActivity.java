package com.javainstitute.techmobiles;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.gson.Gson;
import com.javainstitute.techmobiles.adapter.BrandAdapter;
import com.javainstitute.techmobiles.model.Brands;
import com.javainstitute.techmobiles.model.User;
import com.squareup.picasso.Picasso;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;
import java.io.InputStream;
import java.text.DecimalFormat;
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

public class UpdateProductsActivity extends AppCompatActivity {
    private static final int PICK_IMAGE_REQUEST = 102;
    private Uri imageUri=null;
    private ImageView imageViewProduct;
    private String imageUrl = "";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update_products);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        DecimalFormat df = new DecimalFormat("#");

        Intent intent=getIntent();
        String productId=intent.getStringExtra("productId");
        String brand=intent.getStringExtra("brand");
        String title=intent.getStringExtra("title");
        String description=intent.getStringExtra("description");
        String memory=intent.getStringExtra("memory");
        String storage=intent.getStringExtra("storage");
        String condition=intent.getStringExtra("condition");
        String quantity=intent.getStringExtra("quantity");
        String price = df.format(Double.parseDouble(intent.getStringExtra("price")));
        String imgUrl=intent.getStringExtra("imageUrl");

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        EditText editTextTitle = findViewById(R.id.editTextTitle1);
        EditText editTextDescription =findViewById(R.id.editTextDescription1);
        EditText editTextQuantity =findViewById(R.id.editTextQuantity1);
        EditText editTextPrice =findViewById(R.id.editTextPrice1);
        ImageView imageViewProduct1 =findViewById(R.id.imageViewProduct1);

        editTextTitle.setText(title);
        editTextDescription.setText(description);
        editTextQuantity.setText(quantity);
        editTextPrice.setText(price);


        Spinner spinnerMemory =findViewById(R.id.spinnerMemory1);
        Spinner spinnerStorage =findViewById(R.id.spinnerStorage1);
        Spinner spinnerCondition =findViewById(R.id.spinnerCondition1);
        Spinner spinnerBrand =findViewById(R.id.spinnerBrand1);

        if(!imgUrl.isEmpty()){
            Picasso.get().load(imgUrl).into(imageViewProduct1);
        }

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

                            ArrayAdapter<String> memoryArrayAdapter = new ArrayAdapter<>(
                                    UpdateProductsActivity.this,
                                    R.layout.custom_spinner_item1,
                                    memoryArray
                            );

                            spinnerMemory.setAdapter(memoryArrayAdapter);

                            if (memory != null) {
                                int memoryIndex = memoryArray.indexOf(memory);
                                if (memoryIndex != -1) {
                                    spinnerMemory.setSelection(memoryIndex);
                                }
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

                            ArrayAdapter<String> storageArrayAdapter = new ArrayAdapter<>(
                                    UpdateProductsActivity.this,
                                    R.layout.custom_spinner_item1,
                                    storageArray
                            );

                            spinnerStorage.setAdapter(storageArrayAdapter);

                            if (storage != null) {
                                int storageIndex = storageArray.indexOf(storage);
                                if (storageIndex != -1) {
                                    spinnerStorage.setSelection(storageIndex);
                                }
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

                            ArrayAdapter<String> conditionArrayAdapter = new ArrayAdapter<>(
                                    UpdateProductsActivity.this,
                                    R.layout.custom_spinner_item1,
                                    conditionArray
                            );

                            spinnerCondition.setAdapter(conditionArrayAdapter);

                            if (condition != null) {
                                int conditionIndex = conditionArray.indexOf(condition);
                                if (conditionIndex != -1) {
                                    spinnerCondition.setSelection(conditionIndex);
                                }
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

                        BrandAdapter brandArrayAdapter = new BrandAdapter(
                                UpdateProductsActivity.this,
                                R.layout.custom_spinner_item_brand,
                                brandArray
                        );

                        spinnerBrand.setAdapter(brandArrayAdapter);

                        if (brand != null) {
                            for (int i = 0; i < brandArray.size(); i++) {
                                if (brandArray.get(i).getName().equals(brand)) {
                                    spinnerBrand.setSelection(i);
                                    break;
                                }
                            }
                        }
                        spinnerBrand.setEnabled(false);


                    }
                });



        SharedPreferences sharedPreferences =getSharedPreferences(
                "com.javainstitute.techmobiles.data",
                Context.MODE_PRIVATE
        );

        String userJson = sharedPreferences.getString("user", null);

        Gson gson = new Gson();
        User user = gson.fromJson(userJson, User.class);
        String id = user.getId();

        imageViewProduct =findViewById(R.id.imageViewProduct1);
        imageViewProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(intent, PICK_IMAGE_REQUEST);
            }
        });

        Button button6 =findViewById(R.id.button7);
        button6.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String title = editTextTitle.getText().toString();
                String description = editTextDescription.getText().toString();
                String memory = spinnerMemory.getSelectedItem().toString();
                String storage = spinnerStorage.getSelectedItem().toString();
                String condition = spinnerCondition.getSelectedItem().toString();
                String quantityStr = editTextQuantity.getText().toString().trim();
                String priceStr = editTextPrice.getText().toString().trim();

                 if (title.isEmpty()) {
                    Toast.makeText(UpdateProductsActivity.this, "Please enter product title", Toast.LENGTH_LONG).show();
                } else if (description.isEmpty()) {
                    Toast.makeText(UpdateProductsActivity.this, "Please enter product description", Toast.LENGTH_LONG).show();
                } else if (memory.equals("----Select Memory---")) {
                    Toast.makeText(UpdateProductsActivity.this, "Please select product memory", Toast.LENGTH_LONG).show();
                } else if (storage.equals("----Select Storage---")) {
                    Toast.makeText(UpdateProductsActivity.this, "Please select product storage", Toast.LENGTH_LONG).show();
                } else if (condition.equals("----Select Condition---")) {
                    Toast.makeText(UpdateProductsActivity.this, "Please select product condition", Toast.LENGTH_LONG).show();
                } else if (quantityStr.isEmpty()) {
                    Toast.makeText(UpdateProductsActivity.this, "Please enter product quantity", Toast.LENGTH_LONG).show();
                } else if (priceStr.isEmpty()) {
                    Toast.makeText(UpdateProductsActivity.this, "Please enter product price", Toast.LENGTH_LONG).show();

                } else {

                     if(imageUri!=null){
                         try {
                             InputStream inputStream =getContentResolver().openInputStream(imageUri);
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
                                     runOnUiThread(new Runnable() {
                                                       @Override
                                                       public void run() {
                                                           Toast.makeText(UpdateProductsActivity.this, "Product Update failed!", Toast.LENGTH_SHORT).show();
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
                                         document.put("title",title);
                                         document.put("description",description);
                                         document.put("memory",memory);
                                         document.put("storage",storage);
                                         document.put("condition",condition);
                                         document.put("quantity",quantityStr);
                                         document.put("status","Not Approved");
                                         document.put("price",priceStr);
                                         document.put("date",date);
                                         document.put("imageUrl",imageUrl);

                                         firestore.collection("products").document(productId).update(document).addOnSuccessListener(new OnSuccessListener<Void>() {
                                             @Override
                                             public void onSuccess(Void unused) {
                                                 Toast.makeText(UpdateProductsActivity.this, "Product Update successful!", Toast.LENGTH_LONG).show();

                                                 imageUrl = "";
                                                 imageUri = null;
                                                 finish();
                                             }
                                         }).addOnFailureListener(new OnFailureListener() {
                                             @Override
                                             public void onFailure(@NonNull Exception e) {
                                                 Toast.makeText(UpdateProductsActivity.this, "Something went wrong!", Toast.LENGTH_LONG).show();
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
                     }else{
                         Date date = new Date();
                         HashMap<String, Object> document = new HashMap<>();
                         document.put("title",title);
                         document.put("description",description);
                         document.put("memory",memory);
                         document.put("storage",storage);
                         document.put("condition",condition);
                         document.put("quantity",quantityStr);
                         document.put("status","Not Approved");
                         document.put("price",priceStr);
                         document.put("date",date);

                         firestore.collection("products").document(productId).update(document).addOnSuccessListener(new OnSuccessListener<Void>() {
                             @Override
                             public void onSuccess(Void unused) {
                                 Toast.makeText(UpdateProductsActivity.this, "Product Update successful!", Toast.LENGTH_LONG).show();

                                 imageUrl = "";
                                 imageUri = null;

                                 finish();
                             }
                         }).addOnFailureListener(new OnFailureListener() {
                             @Override
                             public void onFailure(@NonNull Exception e) {
                                 Toast.makeText(UpdateProductsActivity.this, "Something went wrong!", Toast.LENGTH_LONG).show();
                             }
                         });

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
        int resourceId =getResources().getIdentifier(
                brandName.toLowerCase().replace(" ", "_"),
                "drawable",
                getPackageName()
        );

        return resourceId != 0 ? resourceId : R.drawable.brand;
    }


}




