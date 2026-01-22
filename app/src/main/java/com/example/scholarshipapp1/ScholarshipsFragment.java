package com.example.scholarshipapp1;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.List;

public class ScholarshipsFragment extends Fragment {

    private RecyclerView recyclerView;
    private ScholarshipList.ScholarshipAdapter adapter;
    private List<Scholarship> scholarships;
    private DatabaseReference dbScholarships, dbApplications;
    private String currentUserId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_scholarships, container, false);

        recyclerView = view.findViewById(R.id.recyclerScholarships);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        scholarships = new ArrayList<>();
        currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        dbScholarships = FirebaseDatabase.getInstance().getReference("scholarships");
        dbApplications = FirebaseDatabase.getInstance().getReference("applications");

        adapter = new ScholarshipList().new ScholarshipAdapter(getContext(), scholarships);
        recyclerView.setAdapter(adapter);

        loadScholarships();

        return view;
    }

    private void loadScholarships() {
        dbScholarships.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                scholarships.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    String id = ds.getKey();
                    String name = ds.child("name").getValue(String.class);
                    String description = ds.child("description").getValue(String.class);
                    String deadline = ds.child("deadline").getValue(String.class);
                    String benefits = ds.child("benefits").getValue(String.class);
                    String requirements = ds.child("requirements").getValue(String.class);
                    String imageBase64 = ds.child("imageBase64").getValue(String.class);

                    Scholarship s = new Scholarship(id, name, description, deadline, benefits, requirements, imageBase64);
                    scholarships.add(s);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
