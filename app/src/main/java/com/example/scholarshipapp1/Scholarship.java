package com.example.scholarshipapp1;

public class Scholarship {
    public String id; // Firebase key
    public String name;
    public String description;
    public String deadline;
    public String benefits;
    public String requirements;
    public String imageBase64; // new field

    public Scholarship() {}

    public Scholarship(String id, String name, String description, String deadline,
                       String benefits, String requirements, String imageBase64) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.deadline = deadline;
        this.benefits = benefits;
        this.requirements = requirements;
        this.imageBase64 = imageBase64;
    }
}
