package com.example.scholarshipapp1;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ApplicationsFragment extends Fragment {

    private RecyclerView recyclerView;
    private AdminApplicationAdapter adapter;
    private List<AdminApplicationAdapter.ApplicationWithStudent> applications;
    private List<AdminApplicationAdapter.ApplicationWithStudent> allApplications;

    private DatabaseReference dbApplications, dbStudents, dbScholarships;

    private Spinner spinnerFilterScholarship;
    private Button btnApplyFilter, btnApprovedOnly;
    private boolean showingApprovedOnly = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_applications, container, false);

        recyclerView = view.findViewById(R.id.recyclerApplications);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        applications = new ArrayList<>();
        allApplications = new ArrayList<>();
        adapter = new AdminApplicationAdapter(applications);
        recyclerView.setAdapter(adapter);

        spinnerFilterScholarship = view.findViewById(R.id.spinnerFilterScholarship);
        btnApplyFilter = view.findViewById(R.id.btnApplyFilter);
        btnApprovedOnly = view.findViewById(R.id.btnApprovedOnly);

        btnApplyFilter.setEnabled(false);
        btnApprovedOnly.setEnabled(false);

        dbApplications = FirebaseDatabase.getInstance().getReference("applications");
        dbStudents = FirebaseDatabase.getInstance().getReference("Students");
        dbScholarships = FirebaseDatabase.getInstance().getReference("scholarships");

        loadFilterSpinners();
        setupButtons();
        fetchApplicationsWithGPARealtime();

        return view;
    }

    private void loadFilterSpinners() {
        dbScholarships.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<String> names = new ArrayList<>();
                names.add("All Scholarships");
                for (DataSnapshot ds : snapshot.getChildren()) {
                    String name = ds.child("name").getValue(String.class);
                    if (name != null) names.add(name);
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(),
                        android.R.layout.simple_spinner_item, names);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerFilterScholarship.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void setupButtons() {
        btnApplyFilter.setOnClickListener(v -> applyFilter());
        btnApprovedOnly.setOnClickListener(v -> {
            showingApprovedOnly = !showingApprovedOnly;
            if (showingApprovedOnly) {
                btnApprovedOnly.setText("Show All");
                showApprovedOnly();
            } else {
                btnApprovedOnly.setText("Show Approved");
                showAllApplications();
            }
        });
    }

    private void applyFilter() {
        String selectedScholarship = spinnerFilterScholarship.getSelectedItem().toString();

        List<AdminApplicationAdapter.ApplicationWithStudent> filtered = new ArrayList<>();
        for (AdminApplicationAdapter.ApplicationWithStudent app : allApplications) {
            boolean matchScholarship = selectedScholarship.equalsIgnoreCase("All Scholarships")
                    || (app.scholarshipName != null && app.scholarshipName.equalsIgnoreCase(selectedScholarship));
            if (matchScholarship) filtered.add(app);
        }

        applications.clear();
        applications.addAll(filtered);
        adapter.notifyDataSetChanged();
    }

    private void showApprovedOnly() {
        List<AdminApplicationAdapter.ApplicationWithStudent> approvedApps = new ArrayList<>();
        for (AdminApplicationAdapter.ApplicationWithStudent app : allApplications) {
            if ("Approved".equalsIgnoreCase(app.application.status)) {
                approvedApps.add(app);
            }
        }
        applications.clear();
        applications.addAll(approvedApps);
        adapter.notifyDataSetChanged();
    }

    private void showAllApplications() {
        applications.clear();
        applications.addAll(allApplications);
        adapter.notifyDataSetChanged();
    }

    private void fetchApplicationsWithGPARealtime() {
        // Step 1: fetch all students with GPA safely
        dbStudents.get().addOnCompleteListener(studentTask -> {
            Map<String, StudentInfo> studentMap = new HashMap<>();
            if (studentTask.isSuccessful() && studentTask.getResult() != null) {
                for (DataSnapshot ds : studentTask.getResult().getChildren()) {
                    String name = ds.child("name").getValue(String.class);
                    if (name == null) name = "Unknown";

                    // Safe GPA parsing from any type
                    Double gpa = 0.0;
                    Object gpaObj = ds.child("gpa").getValue();
                    if (gpaObj != null) {
                        try {
                            gpa = Double.parseDouble(String.valueOf(gpaObj));
                        } catch (NumberFormatException e) {
                            gpa = 0.0;
                        }
                    }

                    studentMap.put(ds.getKey(), new StudentInfo(name, gpa));
                }
            }

            // Step 2: fetch scholarships
            dbScholarships.get().addOnCompleteListener(schTask -> {
                Map<String, String> scholarshipMap = new HashMap<>();
                if (schTask.isSuccessful() && schTask.getResult() != null) {
                    for (DataSnapshot ds : schTask.getResult().getChildren()) {
                        String name = ds.child("name").getValue(String.class);
                        scholarshipMap.put(ds.getKey(), name != null ? name : "Unknown");
                    }
                }

                // Step 3: fetch applications in realtime
                dbApplications.addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        allApplications.clear();
                        applications.clear();

                        for (DataSnapshot studentNode : snapshot.getChildren()) {
                            String uid = studentNode.getKey();
                            if (uid == null) continue;

                            for (DataSnapshot appNode : studentNode.getChildren()) {
                                Application app = appNode.getValue(Application.class);
                                String appId = appNode.getKey();
                                if (app == null) continue;

                                if (app.status == null) app.status = "Pending";

                                StudentInfo student = studentMap.getOrDefault(uid, new StudentInfo("Unknown", 0.0));
                                String scholarshipName = scholarshipMap.getOrDefault(app.scholarshipId, "Unknown");

                                // Attach GPA from student node
                                app.gpa = student.gpa;

                                AdminApplicationAdapter.ApplicationWithStudent appWithStudent =
                                        new AdminApplicationAdapter.ApplicationWithStudent(
                                                uid, appId, student.name, scholarshipName, app);

                                allApplications.add(appWithStudent);
                            }
                        }

                        applications.addAll(allApplications);
                        adapter.notifyDataSetChanged();
                        btnApplyFilter.setEnabled(true);
                        btnApprovedOnly.setEnabled(true);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
            });
        });
    }

    // Helper class to store student info with GPA
    private static class StudentInfo {
        String name;
        double gpa;
        StudentInfo(String name, double gpa) {
            this.name = name;
            this.gpa = gpa;
        }
    }
}
