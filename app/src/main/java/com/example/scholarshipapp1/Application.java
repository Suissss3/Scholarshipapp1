package com.example.scholarshipapp1;

import java.util.Map;

public class Application {
    public String scholarshipId;
    public String status;
    public long timestamp;
    public Map<String, String> files;
    public Double gpa;       // Student's GPA
    public Double score;     // Admin-assigned score (nullable)
    public int yearLevel;    // Optional, for filtering

    // Required empty constructor for Firebase
    public Application() {}

    // Constructor
    public Application(String scholarshipId, String status, long timestamp, Map<String, String> files,
                       Object gpaObj, int yearLevel) {
        this.scholarshipId = scholarshipId;
        this.status = status;
        this.timestamp = timestamp;
        this.files = files;
        this.gpa = convertToDouble(gpaObj);
        this.score = null;
        this.yearLevel = yearLevel;
    }

    // Helper to safely convert GPA
    private Double convertToDouble(Object obj) {
        if (obj instanceof Number) {
            return ((Number) obj).doubleValue();
        }
        return 0.0;
    }
}
