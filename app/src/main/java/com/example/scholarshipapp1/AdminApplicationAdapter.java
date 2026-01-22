package com.example.scholarshipapp1;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class AdminApplicationAdapter extends RecyclerView.Adapter<AdminApplicationAdapter.ViewHolder> {

    public static class ApplicationWithStudent {
        public String uid;
        public String appId;
        public String studentName;
        public String scholarshipName;
        public Application application;

        public ApplicationWithStudent(String uid, String appId, String studentName,
                                      String scholarshipName, Application application) {
            this.uid = uid;
            this.appId = appId;
            this.studentName = studentName;
            this.scholarshipName = scholarshipName;
            this.application = application;
        }
    }

    public final List<ApplicationWithStudent> applications;

    public AdminApplicationAdapter(List<ApplicationWithStudent> applications) {
        this.applications = applications;
    }

    @NonNull
    @Override
    public AdminApplicationAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                                                 int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_application, parent, false);
        return new AdminApplicationAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminApplicationAdapter.ViewHolder holder, int position) {
        ApplicationWithStudent app = applications.get(position);

        // --- Display student info ---
        holder.txtStudentName.setText(app.studentName != null ? app.studentName : "Unknown Student");
        holder.txtScholarshipName.setText(app.scholarshipName != null ? app.scholarshipName : "Unknown Scholarship");
        holder.txtGPA.setText("GPA: " + app.application.gpa);

        // --- Status dropdown ---
        holder.spinnerStatus.setSelection(getStatusIndex(app.application.status));

        holder.spinnerStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                String newStatus = parent.getItemAtPosition(pos).toString();

                if (!newStatus.equals(app.application.status)) {
                    // Update status AND timestamp in Firebase
                    FirebaseDatabase.getInstance()
                            .getReference("applications")
                            .child(app.uid)
                            .child(app.appId)
                            .child("status")
                            .setValue(newStatus);

                    FirebaseDatabase.getInstance()
                            .getReference("applications")
                            .child(app.uid)
                            .child(app.appId)
                            .child("timestamp")
                            .setValue(System.currentTimeMillis()); // <-- live timestamp

                    app.application.status = newStatus;

                    Toast.makeText(holder.itemView.getContext(),
                            "Status updated: " + newStatus, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // --- View Profile ---
        holder.btnViewProfile.setOnClickListener(v -> {
            Intent intent = new Intent(holder.itemView.getContext(), ProfileActivity.class);
            intent.putExtra("uid", app.uid);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            holder.itemView.getContext().startActivity(intent);
        });

        // --- View Form ---
        holder.btnViewForm.setOnClickListener(v -> {
            Intent intent = new Intent(holder.itemView.getContext(), ViewSubmissionActivity.class);
            intent.putExtra("uid", app.uid);
            intent.putExtra("appId", app.appId);
            intent.putExtra("scholarshipId", app.application.scholarshipId);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            holder.itemView.getContext().startActivity(intent);
        });

        // --- Score Application ---
        holder.btnScore.setOnClickListener(v -> {
            Context context = holder.itemView.getContext();
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Score Application");

            EditText input = new EditText(context);
            input.setHint("Enter score (1.0 - 5.0)");
            input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

            builder.setView(input);

            builder.setPositiveButton("Submit", (dialog, which) -> {
                String scoreStr = input.getText().toString().trim();
                if (!scoreStr.isEmpty()) {
                    try {
                        double score = Double.parseDouble(scoreStr);

                        FirebaseDatabase.getInstance()
                                .getReference("applications")
                                .child(app.uid)
                                .child(app.appId)
                                .child("score")
                                .setValue(score);

                        app.application.score = score;

                        Toast.makeText(context, "Score saved: " + score,
                                Toast.LENGTH_SHORT).show();
                    } catch (NumberFormatException e) {
                        Toast.makeText(context, "Invalid score format", Toast.LENGTH_SHORT).show();
                    }
                }
            });

            builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
            builder.show();
        });
    }

    private int getStatusIndex(String status) {
        switch (status) {
            case "Pending Review": return 0;
            case "Approved": return 1;
            case "Rejected": return 2;
            case "For Interview": return 3;
            default: return 0;
        }
    }

    @Override
    public int getItemCount() {
        return applications.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtStudentName, txtScholarshipName, txtGPA;
        Spinner spinnerStatus;
        Button btnViewProfile, btnViewForm, btnScore;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            txtStudentName = itemView.findViewById(R.id.txtStudentName);
            txtScholarshipName = itemView.findViewById(R.id.txtScholarshipName);
            txtGPA = itemView.findViewById(R.id.txtGPA);
            spinnerStatus = itemView.findViewById(R.id.spinnerStatus);
            btnViewProfile = itemView.findViewById(R.id.btnViewProfile);
            btnViewForm = itemView.findViewById(R.id.btnViewForm);
            btnScore = itemView.findViewById(R.id.btnScore);

            ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                    itemView.getContext(),
                    R.array.application_status_array,
                    android.R.layout.simple_spinner_item
            );

            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerStatus.setAdapter(adapter);
        }
    }
}
