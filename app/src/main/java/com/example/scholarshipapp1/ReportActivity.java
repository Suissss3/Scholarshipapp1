package com.example.scholarshipapp1;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class ReportActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        // load ReportsFragment into this activity
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.containerReports, new ReportsFragment())
                .commit();
    }
}
