package com.example.scholarshipapp1;

public class ApplicationWithStudent {
    public String uid;
    public String appId;
    public String studentName;
    public String scholarshipName;
    public Application application;

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getScholarshipName() {
        return scholarshipName;
    }

    public void setScholarshipName(String scholarshipName) {
        this.scholarshipName = scholarshipName;
    }

    public Application getApplication() {
        return application;
    }

    public void setApplication(Application application) {
        this.application = application;
    }

    public ApplicationWithStudent() {}

    public ApplicationWithStudent(String uid, String appId, String studentName, String scholarshipName, Application application) {
        this.uid = uid;
        this.appId = appId;
        this.studentName = studentName;
        this.scholarshipName = scholarshipName;
        this.application = application;
    }
}

