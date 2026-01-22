package com.example.scholarshipapp1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class StudentDashboardActivity extends AppCompatActivity {

    RecyclerView recyclerApplications;
    StudentApplicationAdapter applicationAdapter;
    List<ApplicationWithName> applications;

    DatabaseReference dbScholarships, dbApplications;
    String uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        // Back button
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            startActivity(new Intent(StudentDashboardActivity.this, ScholarshipList.class));
            finish();
        });

        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // --- Applications RecyclerView ---
        recyclerApplications = findViewById(R.id.recyclerApplications);
        recyclerApplications.setLayoutManager(new LinearLayoutManager(this));

        applications = new ArrayList<>();
        applicationAdapter = new StudentApplicationAdapter(applications);
        recyclerApplications.setAdapter(applicationAdapter);

        dbScholarships = FirebaseDatabase.getInstance().getReference("scholarships");
        dbApplications = FirebaseDatabase.getInstance().getReference("applications").child(uid);

        trackApplications();
    }

    // Track user applications
    private void trackApplications() {
        dbApplications.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                applications.clear();

                if (!snapshot.exists()) {
                    applicationAdapter.notifyDataSetChanged();
                    return;
                }

                for (DataSnapshot appSnap : snapshot.getChildren()) {
                    Application app = appSnap.getValue(Application.class);
                    if (app == null) continue;

                    // Fetch scholarship name
                    dbScholarships.child(app.scholarshipId).child("name")
                            .get().addOnCompleteListener(task -> {
                                String scholarshipName = task.isSuccessful() && task.getResult().exists()
                                        ? task.getResult().getValue(String.class)
                                        : "Unknown";

                                applications.add(new ApplicationWithName(app, scholarshipName));
                                applicationAdapter.notifyDataSetChanged();
                            });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(StudentDashboardActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
