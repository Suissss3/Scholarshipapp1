package com.example.scholarshipapp1;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;


public class ApplicationFormsActivity extends AppCompatActivity {

    Button btnUploadTOR, btnUploadGoodMoral, btnUploadRecommendation, btnUploadITR, btnSubmit;
    TextView txtTOR, txtGoodMoral, txtRecommendation, txtITR;

    String base64TOR, base64GoodMoral, base64Recommendation, base64ITR;

    FirebaseAuth auth;
    DatabaseReference db;

    String scholarshipId = ""; // will be set from intent

    private final int PICK_TOR = 1, PICK_GOODMORAL = 2, PICK_RECOMMENDATION = 3, PICK_ITR = 4;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_application_forms);

        auth = FirebaseAuth.getInstance();
        db = FirebaseDatabase.getInstance().getReference("applications");

        // Retrieve scholarshipId from intent
        scholarshipId = getIntent().getStringExtra("scholarshipId");
        Log.d("ScholarshipID", "Received scholarshipId: " + scholarshipId);

        if (scholarshipId == null || scholarshipId.isEmpty()) {
            Toast.makeText(this, "Error: Missing scholarship ID", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Bind UI
        btnUploadTOR = findViewById(R.id.btnUploadTOR);
        btnUploadGoodMoral = findViewById(R.id.btnUploadGoodMoral);
        btnUploadRecommendation = findViewById(R.id.btnUploadRecommendation);
        btnUploadITR = findViewById(R.id.btnUploadITR);
        btnSubmit = findViewById(R.id.btnSubmitApplication);

        txtTOR = findViewById(R.id.txtTORFile);
        txtGoodMoral = findViewById(R.id.txtGoodMoralFile);
        txtRecommendation = findViewById(R.id.txtRecommendationFile);
        txtITR = findViewById(R.id.txtITRFile);

        btnUploadTOR.setOnClickListener(v -> pickFile(PICK_TOR));
        btnUploadGoodMoral.setOnClickListener(v -> pickFile(PICK_GOODMORAL));
        btnUploadRecommendation.setOnClickListener(v -> pickFile(PICK_RECOMMENDATION));
        btnUploadITR.setOnClickListener(v -> pickFile(PICK_ITR));

        // Before submitting, check for duplicates
        btnSubmit.setOnClickListener(v -> checkDuplicateAndSubmit());
    }

    // File picker
    private void pickFile(int requestCode) {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.setType("*/*");
        startActivityForResult(Intent.createChooser(i, "Select File"), requestCode);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK && data != null) {
            Uri fileUri = data.getData();
            try {
                InputStream is = getContentResolver().openInputStream(fileUri);
                byte[] bytes = new byte[is.available()];
                is.read(bytes);
                String base64 = Base64.encodeToString(bytes, Base64.DEFAULT);

                switch(requestCode){
                    case PICK_TOR:
                        base64TOR = base64;
                        txtTOR.setText(fileUri.getLastPathSegment());
                        break;
                    case PICK_GOODMORAL:
                        base64GoodMoral = base64;
                        txtGoodMoral.setText(fileUri.getLastPathSegment());
                        break;
                    case PICK_RECOMMENDATION:
                        base64Recommendation = base64;
                        txtRecommendation.setText(fileUri.getLastPathSegment());
                        break;
                    case PICK_ITR:
                        base64ITR = base64;
                        txtITR.setText(fileUri.getLastPathSegment());
                        break;
                }

            } catch (Exception e){
                Toast.makeText(this, "File error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Check if user already applied
    private void checkDuplicateAndSubmit() {
        if(base64TOR == null || base64GoodMoral == null || base64Recommendation == null || base64ITR == null){
            Toast.makeText(this, "Please upload all required documents", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = auth.getCurrentUser().getUid();
        db.child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean alreadyApplied = false;
                for (DataSnapshot appSnapshot : snapshot.getChildren()) {
                    String appliedScholarshipId = appSnapshot.child("scholarshipId").getValue(String.class);
                    if (scholarshipId.equals(appliedScholarshipId)) {
                        alreadyApplied = true;
                        break;
                    }
                }
                if (alreadyApplied) {
                    Toast.makeText(ApplicationFormsActivity.this,
                            "You have already applied for this scholarship.", Toast.LENGTH_LONG).show();
                } else {
                    submitApplication();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ApplicationFormsActivity.this,
                        "Error checking existing applications: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // Submit new application
    private void submitApplication() {
        String uid = auth.getCurrentUser().getUid();
        String appId = db.push().getKey();

        if (appId == null) {
            Toast.makeText(this, "Error: Unable to generate application ID", Toast.LENGTH_LONG).show();
            return;
        }

        Map<String, Object> files = new HashMap<>();
        files.put("tor", base64TOR);
        files.put("goodMoral", base64GoodMoral);
        files.put("recommendation", base64Recommendation);
        files.put("itr", base64ITR);

        Map<String, Object> application = new HashMap<>();
        application.put("applicationId", appId);
        application.put("scholarshipId", scholarshipId);
        application.put("files", files);
        application.put("status", "submitted");
        application.put("timestamp", System.currentTimeMillis());

        db.child(uid).child(appId).setValue(application).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "Application submitted successfully!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(ApplicationFormsActivity.this, ScholarshipList.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
