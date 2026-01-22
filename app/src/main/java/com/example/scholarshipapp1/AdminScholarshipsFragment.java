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

import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class AdminScholarshipsFragment extends Fragment {

    private RecyclerView recyclerView;
    private AdminScholarshipAdapter adapter;
    private List<Scholarship> scholarships;
    private DatabaseReference dbScholarships;

    private ValueEventListener scholarshipListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_scholarships, container, false);

        recyclerView = view.findViewById(R.id.recyclerScholarships);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        scholarships = new ArrayList<>();
        adapter = new AdminScholarshipAdapter(getContext(), scholarships);
        recyclerView.setAdapter(adapter);

        dbScholarships = FirebaseDatabase.getInstance().getReference("scholarships");

        loadScholarshipsRealtime();

        return view;
    }

    private void loadScholarshipsRealtime() {
        scholarshipListener = dbScholarships.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                scholarships.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Scholarship s = ds.getValue(Scholarship.class);
                    if (s != null) {
                        s.id = ds.getKey(); // important for Edit/Delete
                        scholarships.add(s);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (scholarshipListener != null) {
            dbScholarships.removeEventListener(scholarshipListener);
        }
    }
}
