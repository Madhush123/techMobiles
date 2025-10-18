package com.javainstitute.techmobiles;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.gson.Gson;
import com.javainstitute.techmobiles.adapter.MyProductsAdapter;
import com.javainstitute.techmobiles.model.Products;
import com.javainstitute.techmobiles.model.User;
import java.util.ArrayList;

public class MyProductsFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_my_products, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView4 = getView().findViewById(R.id.recyclerView4);
        ArrayList<Products> myProductsArrayList = new ArrayList<>();
        MyProductsAdapter myProductsAdapter = new MyProductsAdapter(requireContext(), myProductsArrayList);
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        SharedPreferences sharedPreferences = getActivity().getSharedPreferences(
                "com.javainstitute.techmobiles.data",
                Context.MODE_PRIVATE
        );

        String userJson = sharedPreferences.getString("user", null);

        Gson gson = new Gson();
        User user = gson.fromJson(userJson, User.class);
        String userId = user.getId();


        firestore.collection("products").whereEqualTo("userId", userId)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot queryDocumentSnapshots, @Nullable FirebaseFirestoreException error) {

                        if (queryDocumentSnapshots != null && !queryDocumentSnapshots.isEmpty()) {
                            myProductsArrayList.clear();

                            for (DocumentSnapshot document : queryDocumentSnapshots) {

                                myProductsArrayList.add(

                                        new Products(
                                                document.getId(),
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

                                        )
                                );


                            }
                            myProductsAdapter.notifyDataSetChanged();

                        } else {
                            myProductsAdapter.notifyDataSetChanged();
                        }


                    }
                });

        recyclerView4.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView4.setAdapter(myProductsAdapter);


    }
}