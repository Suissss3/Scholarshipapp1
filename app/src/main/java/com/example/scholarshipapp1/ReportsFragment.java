package com.example.scholarshipapp1;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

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

public class ReportsFragment extends Fragment {

    private RecyclerView recyclerView;
    private ScholarshipReportAdapter adapter;
    private List<ScholarshipReport> reportList = new ArrayList<>();

    private TextView txtTotalApplicants, txtApproved, txtPending, txtRejected, txtInterview;

    private DatabaseReference dbApplications, dbScholarships;
    private Map<String, String> scholarshipNames = new HashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_reports, container, false);

        recyclerView = view.findViewById(R.id.recyclerReports);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ScholarshipReportAdapter(reportList);
        recyclerView.setAdapter(adapter);

        txtTotalApplicants = view.findViewById(R.id.txtTotalApplicants);
        txtApproved = view.findViewById(R.id.txtApproved);
        txtPending = view.findViewById(R.id.txtPending);
        txtInterview = view.findViewById(R.id.txtInterview);
        txtRejected = view.findViewById(R.id.txtRejected);

        dbApplications = FirebaseDatabase.getInstance().getReference("applications");
        dbScholarships = FirebaseDatabase.getInstance().getReference("scholarships");

        // Load scholarships first
        dbScholarships.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                scholarshipNames.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    String id = ds.getKey();
                    String name = ds.child("name").getValue(String.class);
                    if (name == null) name = "Unknown";
                    scholarshipNames.put(id, name);
                }
                loadApplications(); // load applications once scholarships are loaded
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        return view;
    }

    private void loadApplications() {
        dbApplications.addValueEventListener(new ValueEventListener() { // real-time listener
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                reportList.clear();

                Map<String, Integer> totalMap = new HashMap<>();
                Map<String, Integer> approvedMap = new HashMap<>();
                Map<String, Integer> pendingMap = new HashMap<>();
                Map<String, Integer> rejectedMap = new HashMap<>();
                Map<String, Integer> interviewMap = new HashMap<>();

                int totalApplicants = 0;
                int totalApproved = 0;
                int totalPending = 0;
                int totalInterview = 0;
                int totalRejected = 0;

                for (DataSnapshot studentNode : snapshot.getChildren()) {
                    for (DataSnapshot appNode : studentNode.getChildren()) {

                        String scholarshipId = appNode.child("scholarshipId").getValue(String.class);
                        if (scholarshipId == null) continue;

                        String status = appNode.child("status").getValue(String.class);
                        if (status == null) status = "Pending Review";


                        totalApplicants++;
                        switch (status) {
                            case "Approved":
                                totalApproved++;
                                approvedMap.put(scholarshipId, approvedMap.getOrDefault(scholarshipId,0)+1);
                                break;
                            case "Pending Review":
                                totalPending++;
                                pendingMap.put(scholarshipId, pendingMap.getOrDefault(scholarshipId,0)+1);
                                break;
                            case "For Interview":
                                totalInterview++;
                                interviewMap.put(scholarshipId, interviewMap.getOrDefault(scholarshipId,0)+1);
                                break;
                            case "Rejected":
                                totalRejected++;
                                rejectedMap.put(scholarshipId, rejectedMap.getOrDefault(scholarshipId,0)+1);
                                break;
                        }

                        totalMap.put(scholarshipId, totalMap.getOrDefault(scholarshipId,0)+1);
                    }
                }

                // Update summary TextViews
                txtTotalApplicants.setText("Total Applicants: " + totalApplicants);
                txtApproved.setText("✅ Approved: " + totalApproved);
                txtPending.setText("⏳ Pending: " + totalPending);
                txtInterview.setText("🗣️ Interview:: " + totalInterview);
                txtRejected.setText("❌ Rejected: " + totalRejected);

                // Build report list for RecyclerView
                reportList.clear();
                for (Map.Entry<String, String> entry : scholarshipNames.entrySet()) {
                    String id = entry.getKey();
                    String name = entry.getValue();

                    int total = totalMap.getOrDefault(id,0);
                    int approved = approvedMap.getOrDefault(id,0);
                    int pending = pendingMap.getOrDefault(id,0);
                    int interview = interviewMap.getOrDefault(id,0);
                    int rejected = rejectedMap.getOrDefault(id,0);

                    reportList.add(new ScholarshipReport(id, name, total, approved, pending, interview, rejected));
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
