package com.example.scholarshipapp1;

public class ScholarshipReport {
    public String scholarshipId;
    public String scholarshipName;
    public int totalApplicants;
    public int approved;
    public int pending;
    public int interview;
    public int rejected;

    // Default constructor for Firebase
    public ScholarshipReport() {}

    // Constructor
    public ScholarshipReport(String scholarshipId, String scholarshipName,
                             int totalApplicants, int approved, int pending, int interview, int rejected) {
        this.scholarshipId = scholarshipId;
        this.scholarshipName = scholarshipName;
        this.totalApplicants = totalApplicants;
        this.approved = approved;
        this.pending = pending;
        this.interview = interview;
        this.rejected = rejected;
    }
}
