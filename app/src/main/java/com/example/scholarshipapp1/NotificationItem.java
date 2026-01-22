package com.example.scholarshipapp1;

public class NotificationItem {
    public String title;
    public String message;
    public long timestamp;
    public String userId; // add this field

    // Empty constructor required for Firebase
    public NotificationItem() {}

    // Old constructor (optional)
    public NotificationItem(String title, String message, long timestamp) {
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
    }

    // New constructor with userId
    public NotificationItem(String title, String message, long timestamp, String userId) {
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
        this.userId = userId;
    }
}
