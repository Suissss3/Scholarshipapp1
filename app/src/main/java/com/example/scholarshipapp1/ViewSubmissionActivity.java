package com.example.scholarshipapp1;

import android.os.Bundle;
import android.util.Base64;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.github.barteksc.pdfviewer.PDFView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

public class ViewSubmissionActivity extends AppCompatActivity {

    private TextView txtStatus;
    private PDFView pdfView;
    private LinearLayout pdfButtonsLayout;
    private DatabaseReference dbApplications;
    private String uid, appId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_submission);

        // UI references
        txtStatus = findViewById(R.id.txtApplicationStatus);
        pdfView = findViewById(R.id.pdfView);
        pdfButtonsLayout = findViewById(R.id.pdfButtonsLayout);

        // Get extras from intent
        uid = getIntent().getStringExtra("uid");
        appId = getIntent().getStringExtra("appId");

        // Firebase reference
        dbApplications = FirebaseDatabase.getInstance()
                .getReference("applications")
                .child(uid)
                .child(appId);

        fetchApplicationData();
    }

    private void fetchApplicationData() {
        dbApplications.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Show application status
                    String status = snapshot.child("status").getValue(String.class);
                    txtStatus.setText("Status: " + status);

                    // Clear previous buttons
                    pdfButtonsLayout.removeAllViews();

                    // Check uploaded files
                    DataSnapshot filesSnap = snapshot.child("files");
                    String[][] files = {
                            {filesSnap.child("tor").getValue(String.class), "TOR.pdf"},
                            {filesSnap.child("goodMoral").getValue(String.class), "Good Moral.pdf"},
                            {filesSnap.child("recommendation").getValue(String.class), "Recommendation.pdf"},
                            {filesSnap.child("itr").getValue(String.class), "ITR.pdf"}
                    };

                    boolean fileFound = false;

                    for (String[] file : files) {
                        if (file[0] != null && !file[0].isEmpty()) {
                            fileFound = true;

                            // Create button for each PDF
                            Button btn = new Button(ViewSubmissionActivity.this);
                            btn.setText(file[1]);
                            String base64Data = file[0];
                            btn.setOnClickListener(v -> displayPdf(base64Data));

                            pdfButtonsLayout.addView(btn);
                        }
                    }

                    if (!fileFound) {
                        Toast.makeText(ViewSubmissionActivity.this, "No PDF files uploaded yet.", Toast.LENGTH_SHORT).show();
                    } else {
                        // Load first PDF by default
                        for (String[] file : files) {
                            if (file[0] != null && !file[0].isEmpty()) {
                                displayPdf(file[0]);
                                break;
                            }
                        }
                    }

                } else {
                    Toast.makeText(ViewSubmissionActivity.this, "Application data not found.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(ViewSubmissionActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayPdf(String base64Data) {
        try {
            byte[] fileBytes = Base64.decode(base64Data, Base64.DEFAULT);
            InputStream inputStream = new ByteArrayInputStream(fileBytes);

            pdfView.fromStream(inputStream)
                    .enableSwipe(true)
                    .swipeHorizontal(false)
                    .enableDoubletap(true)
                    .defaultPage(0)
                    .enableAnnotationRendering(true)
                    .load();

        } catch (Exception e) {
            Toast.makeText(this, "Error displaying PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
