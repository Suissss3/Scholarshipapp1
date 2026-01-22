package com.example.scholarshipapp1;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class AdminScholarshipAdapter extends RecyclerView.Adapter<AdminScholarshipAdapter.ViewHolder> {

    private List<Scholarship> scholarshipList;
    private Context context;
    private DatabaseReference dbRef;

    public AdminScholarshipAdapter(Context context, List<Scholarship> scholarshipList) {
        this.context = context;
        this.scholarshipList = scholarshipList;
        dbRef = FirebaseDatabase.getInstance().getReference("scholarships");
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.scholarship_item_admin, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Scholarship s = scholarshipList.get(position);

        holder.txtName.setText(s.name);
        holder.txtDescription.setText(s.description);
        holder.txtDeadline.setText("Deadline: " + s.deadline);
        holder.txtBenefits.setText("Benefits: " + s.benefits);
        holder.txtRequirements.setText("Requirements: " + s.requirements);

        // Edit button
        holder.btnEdit.setOnClickListener(v -> {
            Intent i = new Intent(context, EditScholarshipActivity.class);
            i.putExtra("scholarshipId", s.id);
            context.startActivity(i);
        });

        // Delete button
        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Scholarship")
                    .setMessage("Are you sure you want to delete this scholarship?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        dbRef.child(s.id).removeValue();
                        scholarshipList.remove(position);
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, scholarshipList.size());
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return scholarshipList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtDescription, txtDeadline, txtBenefits, txtRequirements;
        Button btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            txtName = itemView.findViewById(R.id.txtName);
            txtDescription = itemView.findViewById(R.id.txtDescription);
            txtDeadline = itemView.findViewById(R.id.txtDeadline);
            txtBenefits = itemView.findViewById(R.id.txtBenefits);
            txtRequirements = itemView.findViewById(R.id.txtRequirements);

            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
