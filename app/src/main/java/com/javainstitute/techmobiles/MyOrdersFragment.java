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
import com.javainstitute.techmobiles.adapter.MyOrderAdapter;
import com.javainstitute.techmobiles.model.Order;
import com.javainstitute.techmobiles.model.User;

import java.util.ArrayList;

public class MyOrdersFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_my_orders, container, false);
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
        User user = gson.fromJson(userJson, User.class);

        String id = user.getId();

        RecyclerView recyclerView10 = getView().findViewById(R.id.recyclerView10);

        ArrayList<Order> orderArrayList = new ArrayList<>();

        MyOrderAdapter myOrderAdapter = new MyOrderAdapter(requireContext(), orderArrayList);

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();


        firestore.collection("orders").whereEqualTo("userId", id)

                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot queryDocumentSnapshots, @Nullable FirebaseFirestoreException error) {

                        if (queryDocumentSnapshots != null && !queryDocumentSnapshots.isEmpty()) {
                            orderArrayList.clear();

                            for (DocumentSnapshot document : queryDocumentSnapshots) {

                                orderArrayList.add(

                                        new Order(
                                                Integer.parseInt(String.valueOf(document.get("orderId"))),
                                                String.valueOf(document.get("userId")),
                                                String.valueOf(document.get("name")),
                                                String.valueOf(document.get("mobile")),
                                                String.valueOf(document.get("addressLine1")),
                                                String.valueOf(document.get("addressLine2")),
                                                String.valueOf(document.get("city")),
                                                String.valueOf(document.get("postalCode")),
                                                Double.parseDouble(String.valueOf(document.get("total"))),
                                                String.valueOf(document.get("status")),
                                                document.getTimestamp("date").toDate(),
                                                document.getString("tracking_code") != null ? document.getString("tracking_code") : ""
                                        )
                                );


                            }
                            myOrderAdapter.notifyDataSetChanged();

                        }


                    }
                });

        recyclerView10.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView10.setAdapter(myOrderAdapter);

    }
}