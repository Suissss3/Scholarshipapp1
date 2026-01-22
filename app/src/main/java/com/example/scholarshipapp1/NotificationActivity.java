package com.example.scholarshipapp1;

import android.os.Bundle;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NotificationActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NotificationAdapter adapter;
    private final List<NotificationItem> notifications = new ArrayList<>();

    private DatabaseReference dbApplications, dbScholarships, dbUsers;
    private String currentUserId;
    private static final String TAG = "NotificationActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        Toolbar toolbar = findViewById(R.id.toolbarNotifications);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("My Notifications");
        }

        recyclerView = findViewById(R.id.recyclerAllNotifications);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotificationAdapter(notifications);
        recyclerView.setAdapter(adapter);

        dbScholarships = FirebaseDatabase.getInstance().getReference("scholarships");
        dbApplications = FirebaseDatabase.getInstance().getReference("applications");
        dbUsers = FirebaseDatabase.getInstance().getReference("users"); // Assuming student profiles are stored here

        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            currentUserId = auth.getCurrentUser().getUid();
            loadUserNameAndNotifications();
        } else {
            Log.e(TAG, "User not authenticated.");
        }
    }

    private void loadUserNameAndNotifications() {
        // Fetch current user name
        dbUsers.child(currentUserId).child("name").get().addOnSuccessListener(nameSnapshot -> {
            String studentName = nameSnapshot.getValue(String.class);
            if (studentName == null) studentName = "Student";

            loadUserNotifications(studentName);
        }).addOnFailureListener(e -> {
            Log.e(TAG, "Failed to fetch student name: " + e.getMessage());
            loadUserNotifications("Student");
        });
    }

    private void loadUserNotifications(String studentName) {
        dbScholarships.get().addOnCompleteListener(task -> {
            if (!task.isSuccessful() || task.getResult() == null) {
                Log.e(TAG, "Failed to fetch scholarships: " + task.getException());
                return;
            }

            Map<String, String> scholarshipMap = new HashMap<>();
            for (DataSnapshot ds : task.getResult().getChildren()) {
                String id = ds.getKey();
                String name = ds.child("name").getValue(String.class);
                if (id != null && name != null) {
                    scholarshipMap.put(id, name);
                }
            }

            dbApplications.child(currentUserId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    notifications.clear();

                    for (DataSnapshot appNode : snapshot.getChildren()) {
                        Application app = appNode.getValue(Application.class);
                        if (app == null || app.timestamp == 0 || app.scholarshipId == null || app.status == null) continue;

                        String scholarshipName = scholarshipMap.getOrDefault(app.scholarshipId, "Unknown");
                        String message = studentName + ", your application for \"" + scholarshipName + "\" has been " + app.status;

                        notifications.add(new NotificationItem("Application Update", message, app.timestamp));
                    }

                    notifications.sort((a, b) -> Long.compare(b.timestamp, a.timestamp));
                    adapter.notifyDataSetChanged();
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "Failed to fetch applications: " + error.getMessage());
                }
            });
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
