package com.example.scholarshipapp1;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class StudentApplicationAdapter extends RecyclerView.Adapter<StudentApplicationAdapter.ViewHolder> {

    private final List<ApplicationWithName> applications;

    public StudentApplicationAdapter(List<ApplicationWithName> applications) {
        this.applications = applications;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student_application, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ApplicationWithName app = applications.get(position);
        holder.txtScholarshipName.setText(app.scholarshipName);

        holder.txtStatus.setText("Status: " + app.application.status);

        // Color code status
        switch (app.application.status) {
            case "Pending":
                holder.txtStatus.setTextColor(Color.parseColor("#FBC02D")); // yellow
                break;
            case "Approved":
                holder.txtStatus.setTextColor(Color.parseColor("#388E3C")); // green
                break;
            case "Rejected":
                holder.txtStatus.setTextColor(Color.parseColor("#D32F2F")); // red
                break;
            case "For Interview":
                holder.txtStatus.setTextColor(Color.parseColor("#1976D2")); // blue
                break;
            default:
                holder.txtStatus.setTextColor(Color.BLACK);
        }
    }

    @Override
    public int getItemCount() {
        return applications.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtScholarshipName, txtStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtScholarshipName = itemView.findViewById(R.id.txtScholarshipName);
            txtStatus = itemView.findViewById(R.id.txtStatus);
        }
    }
}
