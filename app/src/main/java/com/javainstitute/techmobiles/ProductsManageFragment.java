package com.javainstitute.techmobiles;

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
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.javainstitute.techmobiles.adapter.ManageProductAdapter;
import com.javainstitute.techmobiles.model.Products;
import java.util.ArrayList;


public class ProductsManageFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_products_manage, container, false);

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView3 = getView().findViewById(R.id.recyclerView3);

        ArrayList<Products> productHomeArrayList = new ArrayList<>();

        ManageProductAdapter manageProductAdapter = new ManageProductAdapter(requireContext(), productHomeArrayList);

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();


        firestore.collection("products").orderBy("date", Query.Direction.DESCENDING)

                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot queryDocumentSnapshots, @Nullable FirebaseFirestoreException error) {

                        if (queryDocumentSnapshots != null && !queryDocumentSnapshots.isEmpty()) {
                            productHomeArrayList.clear();

                            for (DocumentSnapshot document : queryDocumentSnapshots) {

                                productHomeArrayList.add(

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
                            manageProductAdapter.notifyDataSetChanged();

                        } else {
                            manageProductAdapter.notifyDataSetChanged();
                        }


                    }
                });

        recyclerView3.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView3.setAdapter(manageProductAdapter);


    }


}