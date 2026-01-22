package com.example.scholarshipapp1;

public class ReportItem {
    public String scholarshipName;
    public int total;
    public int approved;
    public int pending;
    public int rejected;
    public int interview;

    public ReportItem(String scholarshipName, int total, int approved, int pending, int rejected, int interview) {
        this.scholarshipName = scholarshipName;
        this.total = total;
        this.approved = approved;
        this.pending = pending;
        this.rejected = rejected;
        this.interview = interview;
    }

}
