package com.example.scholarshipapp1;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ScholarshipList extends AppCompatActivity {

    private RecyclerView recyclerScholarships;
    private ScholarshipAdapter scholarshipAdapter;
    private List<Scholarship> scholarshipList;

    private RecyclerView recyclerNotifications;
    private NotificationAdapter notificationAdapter;
    private List<NotificationItem> notificationList;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private ActionBarDrawerToggle toggle;

    private DatabaseReference dbScholarships, dbApplications;
    private String currentUserId;

    // Map scholarshipId -> scholarshipName
    private final Map<String, String> scholarshipMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scholarship_list);

        currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // --- Toolbar ---
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // --- Drawer ---
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.drawer_open, R.string.drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                startActivity(new Intent(this, StudentDashboardActivity.class));
                finish();
            } else if (id == R.id.nav_notifications) {
                startActivity(new Intent(this, NotificationActivity.class));
            } else if (id == R.id.nav_support) {
                startActivity(new Intent(this, SupportActivity.class));
            } else if (id == R.id.nav_logout) {
                FirebaseAuth.getInstance().signOut();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            } else if (id == R.id.nav_profile) {
                String uid = FirebaseAuth.getInstance().getCurrentUser() != null ?
                        FirebaseAuth.getInstance().getCurrentUser().getUid() : null;
                if (uid != null) {
                    Intent intent = new Intent(this, ProfileActivity.class);
                    intent.putExtra("uid", uid);
                    startActivity(intent);
                } else {
                    Toast.makeText(this, "No student UID detected", Toast.LENGTH_SHORT).show();
                }
            }
            drawerLayout.closeDrawers();
            return true;
        });

        // --- RecyclerView for Notifications ---
        recyclerNotifications = findViewById(R.id.recyclerNotifications);
        recyclerNotifications.setLayoutManager(new LinearLayoutManager(this));
        notificationList = new ArrayList<>();
        notificationAdapter = new NotificationAdapter(notificationList);
        recyclerNotifications.setAdapter(notificationAdapter);

        // --- RecyclerView for Scholarships ---
        recyclerScholarships = findViewById(R.id.recyclerScholarships);
        recyclerScholarships.setLayoutManager(new LinearLayoutManager(this));
        scholarshipList = new ArrayList<>();
        scholarshipAdapter = new ScholarshipAdapter(this, scholarshipList);
        recyclerScholarships.setAdapter(scholarshipAdapter);

        // --- Firebase ---
        dbScholarships = FirebaseDatabase.getInstance().getReference("scholarships");
        dbApplications = FirebaseDatabase.getInstance().getReference("applications");

        // Load scholarships first, then load recent notification
        loadScholarships(this::loadRecentNotification);
    }

    // --- Load Scholarships ---
    private void loadScholarships(Runnable onComplete) {
        dbScholarships.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                scholarshipList.clear();
                scholarshipMap.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    String id = ds.getKey();
                    String name = ds.child("name").getValue(String.class);
                    String description = ds.child("description").getValue(String.class);
                    String deadline = ds.child("deadline").getValue(String.class);
                    String benefits = ds.child("benefits").getValue(String.class);
                    String requirements = ds.child("requirements").getValue(String.class);
                    String imageBase64 = ds.child("imageBase64").getValue(String.class);

                    Scholarship s = new Scholarship(id, name, description, deadline, benefits, requirements, imageBase64);
                    scholarshipList.add(s);

                    // Populate map for notification messages
                    scholarshipMap.put(id, name != null ? name : "Unknown Scholarship");
                }
                scholarshipAdapter.notifyDataSetChanged();
                if (onComplete != null) onComplete.run();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ScholarshipList.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                if (onComplete != null) onComplete.run();
            }
        });
    }

    // --- Load 1 most recent notification for current user ---
    private void loadRecentNotification() {
        dbApplications.child(currentUserId)
                .orderByChild("timestamp")
                .limitToLast(1)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        notificationList.clear();
                        for (DataSnapshot appNode : task.getResult().getChildren()) {
                            Application app = appNode.getValue(Application.class);
                            if (app != null) {
                                // Replace scholarshipId with scholarship name
                                String scholarshipName = scholarshipMap.getOrDefault(app.scholarshipId, "Unknown Scholarship");
                                String message = "Your application for \"" + scholarshipName + "\" has been " + app.status;
                                notificationList.add(new NotificationItem("Application Update", message, app.timestamp));
                            }
                        }
                        notificationAdapter.notifyDataSetChanged();
                    }
                });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (toggle.onOptionsItemSelected(item)) return true;
        return super.onOptionsItemSelected(item);
    }

    // --- Scholarship Adapter ---
    public class ScholarshipAdapter extends RecyclerView.Adapter<ScholarshipAdapter.ViewHolder> {
        private final Context context;
        private final List<Scholarship> scholarships;

        public ScholarshipAdapter(Context context, List<Scholarship> scholarships) {
            this.context = context;
            this.scholarships = scholarships;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ViewHolder(LayoutInflater.from(context)
                    .inflate(R.layout.scholarship_item, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Scholarship s = scholarships.get(position);
            holder.txtName.setText(s.name);
            holder.txtDescription.setText(s.description);
            holder.txtDeadline.setText("Deadline: " + s.deadline);
            holder.txtBenefits.setText("Benefits: " + s.benefits);
            holder.txtRequirements.setText("Requirements: " + s.requirements);

            // Decode image if available
            if (s.imageBase64 != null && !s.imageBase64.isEmpty()) {
                byte[] decoded = Base64.decode(s.imageBase64, Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(decoded, 0, decoded.length);
                holder.imgScholarship.setImageBitmap(bitmap);
            } else {
                holder.imgScholarship.setImageResource(R.drawable.placeholder_profile);
            }

            // Check if student already applied
            dbApplications.child(currentUserId).child(s.id).get().addOnCompleteListener(task -> {
                if (task.isSuccessful() && task.getResult().exists()) {
                    holder.btnApply.setEnabled(false);
                    holder.btnApply.setText("Already Applied");
                } else {
                    holder.btnApply.setEnabled(true);
                    holder.btnApply.setText("Apply");
                    holder.btnApply.setOnClickListener(v -> {
                        Intent intent = new Intent(context, ApplicationFormsActivity.class);
                        intent.putExtra("scholarshipId", s.id);
                        context.startActivity(intent);
                    });
                }
            });
        }

        @Override
        public int getItemCount() {
            return scholarships.size();
        }

        public class ViewHolder extends RecyclerView.ViewHolder {
            ImageView imgScholarship;
            TextView txtName, txtDescription, txtDeadline, txtBenefits, txtRequirements;
            Button btnApply;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                imgScholarship = itemView.findViewById(R.id.imgScholarship);
                txtName = itemView.findViewById(R.id.txtName);
                txtDescription = itemView.findViewById(R.id.txtDescription);
                txtDeadline = itemView.findViewById(R.id.txtDeadline);
                txtBenefits = itemView.findViewById(R.id.txtBenefits);
                txtRequirements = itemView.findViewById(R.id.txtRequirements);
                btnApply = itemView.findViewById(R.id.btnApply);
            }
        }
    }

    // --- Notification Adapter ---
    public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {
        private final List<NotificationItem> notifications;

        public NotificationAdapter(List<NotificationItem> notifications) {
            this.notifications = notifications;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ViewHolder(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_notification, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            NotificationItem n = notifications.get(position);
            holder.txtTitle.setText(n.title);
            holder.txtMessage.setText(n.message);
            holder.txtDate.setText(android.text.format.DateFormat.format("MMM dd, yyyy HH:mm", n.timestamp));
        }

        @Override
        public int getItemCount() {
            return notifications.size();
        }

        public class ViewHolder extends RecyclerView.ViewHolder {
            TextView txtTitle, txtMessage, txtDate;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                txtTitle = itemView.findViewById(R.id.txtNotificationTitle);
                txtMessage = itemView.findViewById(R.id.txtNotificationMessage);
                txtDate = itemView.findViewById(R.id.txtNotificationDate);
            }
        }
    }
}
