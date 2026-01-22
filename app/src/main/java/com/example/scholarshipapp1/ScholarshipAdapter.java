package com.example.scholarshipapp1;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ScholarshipAdapter extends RecyclerView.Adapter<ScholarshipAdapter.ViewHolder> {

    private final Context context;
    private final List<Scholarship> scholarships;
    private final String currentUserId;
    private final DatabaseReference dbApplications;

    // Cache to avoid multiple Firebase calls for the same scholarship
    private final Map<String, Boolean> appliedMap = new HashMap<>();

    public ScholarshipAdapter(Context context, List<Scholarship> scholarships) {
        this.context = context;
        this.scholarships = scholarships;
        this.currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        this.dbApplications = FirebaseDatabase.getInstance().getReference("applications");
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

        holder.txtName.setText(s.name != null ? s.name : "N/A");
        holder.txtDescription.setText(s.description != null ? s.description : "No description");
        holder.txtBenefits.setText("Benefits: " + (s.benefits != null ? s.benefits : "N/A"));
        holder.txtRequirements.setText("Requirements: " + (s.requirements != null ? s.requirements : "N/A"));
        holder.txtDeadline.setText("Deadline: " + (s.deadline != null ? s.deadline : "N/A"));

        // Decode image or use placeholder
        if (s.imageBase64 != null && !s.imageBase64.isEmpty()) {
            byte[] decoded = Base64.decode(s.imageBase64, Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(decoded, 0, decoded.length);
            holder.imgScholarship.setImageBitmap(bitmap);
        } else {
            holder.imgScholarship.setImageResource(R.drawable.placeholder_profile);
        }

        // Check applied status
        if (appliedMap.containsKey(s.id)) {
            boolean applied = appliedMap.get(s.id);
            holder.btnApply.setEnabled(!applied);
            holder.btnApply.setText(applied ? "Already Applied" : "Apply");
            if (!applied) setApplyClick(holder, s);
        } else {
            holder.btnApply.setEnabled(false);
            holder.btnApply.setText("Checking...");
            dbApplications.child(currentUserId).orderByChild("scholarshipId")
                    .equalTo(s.id)
                    .get()
                    .addOnSuccessListener(snapshot -> {
                        boolean applied = snapshot.exists();
                        appliedMap.put(s.id, applied);

                        holder.btnApply.setEnabled(!applied);
                        holder.btnApply.setText(applied ? "Already Applied" : "Apply");

                        if (!applied) setApplyClick(holder, s);
                    })
                    .addOnFailureListener(e -> {
                        holder.btnApply.setEnabled(true);
                        holder.btnApply.setText("Apply");
                        setApplyClick(holder, s);
                    });
        }
    }

    private void setApplyClick(ViewHolder holder, Scholarship s) {
        holder.btnApply.setOnClickListener(v -> {
            Intent intent = new Intent(context, ApplicationFormsActivity.class);
            intent.putExtra("scholarshipId", s.id);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return scholarships.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgScholarship;
        TextView txtName, txtDescription, txtBenefits, txtRequirements, txtDeadline;
        Button btnApply;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgScholarship = itemView.findViewById(R.id.imgScholarship);
            txtName = itemView.findViewById(R.id.txtName);
            txtDescription = itemView.findViewById(R.id.txtDescription);
            txtBenefits = itemView.findViewById(R.id.txtBenefits);
            txtRequirements = itemView.findViewById(R.id.txtRequirements);
            txtDeadline = itemView.findViewById(R.id.txtDeadline);
            btnApply = itemView.findViewById(R.id.btnApply);
        }
    }
}
