package com.javainstitute.techmobiles;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Filter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.squareup.picasso.Picasso;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;

public class MonitoringFragment extends Fragment {
    private FirebaseFirestore firestore;
    private String title;
    private String price;
    private String description;
    private String memory;
    private String storage;
    private String condition;
    private String quantity;
    private String brand;
    private String imgUrl;
    private String dateStr;
    private String name;
    private String mobile;
    private String email;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_monitoring, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        firestore = FirebaseFirestore.getInstance();

        firestore.collection("order_items")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            QuerySnapshot querySnapshot = task.getResult();
                            Map<String, Integer> productQtyMap = new HashMap<>();
                            for (DocumentSnapshot document : querySnapshot) {
                                String productName = String.valueOf(document.get("product_name"));
                                String price = String.valueOf(document.get("price"));
                                int qty = Integer.parseInt(String.valueOf(document.get("qty")));
                                String key = productName + "_" + price;

                                if (productQtyMap.containsKey(key)) {
                                    productQtyMap.put(key, productQtyMap.get(key) + qty);
                                } else {
                                    productQtyMap.put(key, qty);
                                }

                            }

                            String maxKey = null;
                            int maxQty = 0;
                            for (Map.Entry<String, Integer> entry : productQtyMap.entrySet()) {
                                if (entry.getValue() > maxQty) {
                                    maxQty = entry.getValue();
                                    maxKey = entry.getKey();
                                }
                            }

                            if (maxKey != null) {
                                String[] parts = maxKey.split("_", 2);
                                String maxProductName = parts[0];

                                TextView textViewMSold = view.findViewById(R.id.textViewMSold);

                                firestore.collection("products").where(
                                        Filter.and(
                                                Filter.equalTo("title", maxProductName)
                                        )
                                ).limit(1).get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                    @Override
                                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                                        TextView textViewMTitle = view.findViewById(R.id.textViewMTitle);
                                        TextView textViewMPrice = view.findViewById(R.id.textViewMPrice);
                                        TextView textViewMBrand = view.findViewById(R.id.textViewMBrand);
                                        TextView textViewMMemory = view.findViewById(R.id.textViewMMemory);
                                        TextView textViewMStorage = view.findViewById(R.id.textViewMStorage);
                                        TextView textViewMCondition = view.findViewById(R.id.textViewMCondition);
                                        TextView textViewMInStock = view.findViewById(R.id.textViewMInStock);
                                        ImageView imageViewMProduct = view.findViewById(R.id.imageViewMProduct);


                                        if (task.isSuccessful()) {
                                            QuerySnapshot querySnapshot1 = task.getResult();
                                            for (DocumentSnapshot document1 : querySnapshot1) {
                                                title = String.valueOf(document1.get("title"));
                                                price = String.valueOf(document1.get("price"));
                                                brand = String.valueOf(document1.get("brand"));
                                                memory = String.valueOf(document1.get("memory"));
                                                description = String.valueOf(document1.get("description"));
                                                storage = String.valueOf(document1.get("storage"));
                                                condition = String.valueOf(document1.get("condition"));
                                                quantity = String.valueOf(document1.get("quantity"));
                                                imgUrl = String.valueOf(document1.get("imageUrl"));
                                                Date date = document1.getTimestamp("date").toDate();
                                                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MMM dd, yyyy");
                                                dateStr = simpleDateFormat.format(date);

                                                String userId = String.valueOf(document1.get("userId"));

                                                firestore.collection("user").document(userId).get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                                                    @Override
                                                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                                                        if (task.isSuccessful()) {
                                                            DocumentSnapshot document = task.getResult();
                                                            if (document.exists()) {
                                                                name = String.valueOf(document.get("name"));
                                                                mobile = String.valueOf(document.get("mobile"));
                                                                email = String.valueOf(document.get("email"));

                                                            }
                                                        }
                                                    }
                                                });

                                                textViewMTitle.setText(title);
                                                textViewMPrice.setText("Rs. " + price + ".00");
                                                textViewMBrand.setText(brand);
                                                textViewMMemory.setText(memory);
                                                textViewMStorage.setText(storage);
                                                textViewMCondition.setText(condition);
                                                textViewMInStock.setText(quantity);
                                                Picasso.get().load(imgUrl).into(imageViewMProduct);


                                            }
                                        }
                                    }
                                });

                                textViewMSold.setText(String.valueOf(maxQty));

                            }
                        }
                    }
                });


        firestore.collection("products").where(

                Filter.or(
                        Filter.equalTo("status", "Approved"),
                        Filter.equalTo("status", "Enabled")
                )

        ).get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                if (task.isSuccessful()) {
                    QuerySnapshot querySnapshot = task.getResult();
                    PieChart pieChart = view.findViewById(R.id.pieChart1);
                    ArrayList<PieEntry> pieEntryArrayList = new ArrayList<>();
                    Map<String, Integer> brandQuantityMap = new HashMap<>();
                    Vector<String> vector = new Vector<>();
                    for (DocumentSnapshot document : querySnapshot) {

                        String quantity = String.valueOf(document.get("quantity"));
                        String brand = String.valueOf(document.get("brand"));

                        vector.add(brand);

                        if (brandQuantityMap.containsKey(brand)) {
                            brandQuantityMap.put(brand, brandQuantityMap.get(brand) + Integer.parseInt(quantity));
                        } else {
                            brandQuantityMap.put(brand, Integer.parseInt(quantity));
                        }

                    }
                    for (int x = 1; x < vector.size(); x++) {
                        String brand = vector.get(x);
                        pieEntryArrayList.add(new PieEntry(Integer.parseInt(String.valueOf(brandQuantityMap.get(brand))), brand));
                    }

                    PieDataSet pieDataSet = new PieDataSet(pieEntryArrayList, "Brands");

                    ArrayList<Integer> colors = new ArrayList<>();
                    colors.add(requireContext().getColor(R.color.color1));
                    colors.add(requireContext().getColor(R.color.color9));
                    colors.add(requireContext().getColor(R.color.color10));
                    colors.add(requireContext().getColor(R.color.color3));
                    colors.add(requireContext().getColor(R.color.color11));
                    colors.add(requireContext().getColor(R.color.color8));
                    colors.add(requireContext().getColor(R.color.color13));
                    colors.add(requireContext().getColor(R.color.color14));
                    colors.add(requireContext().getColor(R.color.color12));
                    colors.add(requireContext().getColor(R.color.color2));

                    pieDataSet.setColors(colors);

                    PieData pieData = new PieData();
                    pieData.addDataSet(pieDataSet);
                    pieData.setValueTextSize(14);

                    pieChart.setData(pieData);
                    pieChart.animateY(2000, Easing.EaseInCirc);
                    pieChart.setCenterText("Products");
                    pieChart.setCenterTextColor(requireContext().getColor(R.color.color15));
                    pieChart.setCenterTextSize(24);
                    pieChart.setDescription(null);
                    pieChart.invalidate();


                }
            }
        });

        View constraintLayout2 = view.findViewById(R.id.constraintLayout2);
        constraintLayout2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(requireContext(), MostSoldProductActivity.class);
                intent.putExtra("title", title);
                intent.putExtra("price", price);
                intent.putExtra("memory", memory);
                intent.putExtra("brand", brand);
                intent.putExtra("storage", storage);
                intent.putExtra("condition", condition);
                intent.putExtra("description", description);
                intent.putExtra("quantity", quantity);
                intent.putExtra("imgUrl", imgUrl);
                intent.putExtra("date", dateStr);
                intent.putExtra("name", name);
                intent.putExtra("email", email);
                intent.putExtra("mobile", mobile);
                startActivity(intent);
            }
        });

    }


}