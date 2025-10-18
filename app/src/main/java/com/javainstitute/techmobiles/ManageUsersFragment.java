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
import com.google.firebase.firestore.QuerySnapshot;
import com.javainstitute.techmobiles.adapter.ManageUsersAdapter;
import com.javainstitute.techmobiles.model.User;
import java.util.ArrayList;

public class ManageUsersFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_manage_users, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView5 = getView().findViewById(R.id.recyclerView5);

        ArrayList<User> usersArrayList = new ArrayList<>();

        ManageUsersAdapter manageUsersAdapter = new ManageUsersAdapter(requireContext(), usersArrayList);

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();


        firestore.collection("user").whereNotEqualTo("email", "madhushan@gmail.com")

                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot queryDocumentSnapshots, @Nullable FirebaseFirestoreException error) {

                        if (queryDocumentSnapshots != null && !queryDocumentSnapshots.isEmpty()) {
                            usersArrayList.clear();

                            for (DocumentSnapshot document : queryDocumentSnapshots) {

                                usersArrayList.add(

                                        new User(
                                                document.getId(),
                                                String.valueOf(document.get("name")),
                                                String.valueOf(document.get("mobile")),
                                                String.valueOf(document.get("email")),
                                                String.valueOf(document.get("status")),
                                                document.getString("address line 1") != null ? document.getString("address line 1") : "",
                                                document.getString("address line 2") != null ? document.getString("address line 2") : "",
                                                document.getString("city") != null ? document.getString("city") : "",
                                                document.getString("postal code") != null ? document.getString("postal code") : "",
                                                document.getString("imageUrl") != null ? document.getString("imageUrl") : ""

                                        )
                                );


                            }
                            manageUsersAdapter.notifyDataSetChanged();

                        }


                    }
                });

        recyclerView5.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView5.setAdapter(manageUsersAdapter);

    }
}