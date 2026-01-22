package com.example.scholarshipapp1;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ScholarshipReportAdapter extends RecyclerView.Adapter<ScholarshipReportAdapter.ViewHolder> {

    private final List<ScholarshipReport> list;

    public ScholarshipReportAdapter(List<ScholarshipReport> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_report_scholarship, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ScholarshipReport report = list.get(position);
        holder.txtScholarshipName.setText("📌 " + report.scholarshipName);
        holder.txtTotal.setText("Total Applicants: " + report.totalApplicants);
        holder.txtApproved.setText("✅ Approved: " + report.approved);
        holder.txtPending.setText("⏳ Pending: " + report.pending);
        holder.txtInterview.setText("🗣️ Interview: " + report.interview);
        holder.txtRejected.setText("❌ Rejected: " + report.rejected);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtScholarshipName, txtTotal, txtApproved, txtPending, txtRejected,txtInterview;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtScholarshipName = itemView.findViewById(R.id.txtScholarshipName);
            txtTotal = itemView.findViewById(R.id.txtTotal);
            txtApproved = itemView.findViewById(R.id.txtApproved);
            txtPending = itemView.findViewById(R.id.txtPending);
            txtInterview = itemView.findViewById(R.id.txtInterview);
            txtRejected = itemView.findViewById(R.id.txtRejected);
        }
    }
}
