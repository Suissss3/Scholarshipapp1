package com.example.scholarshipapp1;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class ProfileActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 101;

    private TextView txtStudentId, txtName, txtEmail, txtDepartment, txtCourse, txtYearLevel,
            txtGPA, txtStanding, txtContact, txtAddress;
    private ImageView imgProfile;
    private Button btnChangePicture;

    private String uidViewing;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        auth = FirebaseAuth.getInstance();

        // Initialize views
        txtStudentId = findViewById(R.id.txtStudentId);
        txtName = findViewById(R.id.txtName);
        txtEmail = findViewById(R.id.txtEmail);
        txtDepartment = findViewById(R.id.txtDepartment);
        txtCourse = findViewById(R.id.txtCourse);
        txtYearLevel = findViewById(R.id.txtYearLevel);
        txtGPA = findViewById(R.id.txtGPA);
        txtStanding = findViewById(R.id.txtStanding);
        txtContact = findViewById(R.id.txtContact);
        txtAddress = findViewById(R.id.txtAddress);

        imgProfile = findViewById(R.id.imgProfile);
        btnChangePicture = findViewById(R.id.btnChangePicture);

        uidViewing = getIntent().getStringExtra("uid");
        if (uidViewing == null) {
            Toast.makeText(this, "No student UID provided", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadProfile(uidViewing);

        // Only allow change picture if the logged-in user is viewing their own profile
        if (!uidViewing.equals(auth.getCurrentUser().getUid())) {
            btnChangePicture.setVisibility(Button.GONE);
        } else {
            btnChangePicture.setOnClickListener(v -> openGallery());
        }
    }

    private void openGallery() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Profile Picture"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                imgProfile.setImageBitmap(bitmap);

                // Convert to Base64
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
                byte[] imageBytes = baos.toByteArray();
                String base64Image = Base64.encodeToString(imageBytes, Base64.DEFAULT);

                // Upload to Firebase
                DatabaseReference dbStudent = FirebaseDatabase.getInstance().getReference("Students").child(uidViewing);
                dbStudent.child("profilePic").setValue(base64Image)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Toast.makeText(ProfileActivity.this, "Profile picture updated", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(ProfileActivity.this, "Upload failed: " + task.getException(), Toast.LENGTH_LONG).show();
                            }
                        });

            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void loadProfile(String uid) {
        DatabaseReference dbStudent = FirebaseDatabase.getInstance()
                .getReference("Students")
                .child(uid);

        dbStudent.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Toast.makeText(ProfileActivity.this, "Student not found", Toast.LENGTH_SHORT).show();
                    return;
                }

                txtStudentId.setText(getSafeString(snapshot, "studentId"));
                txtName.setText(getSafeString(snapshot, "name"));
                txtEmail.setText(getSafeString(snapshot, "email"));
                txtDepartment.setText(getSafeString(snapshot, "department"));
                txtCourse.setText(getSafeString(snapshot, "course"));
                txtStanding.setText(getSafeString(snapshot, "standing"));
                txtContact.setText(getSafeString(snapshot, "contact"));
                txtAddress.setText(getSafeString(snapshot, "address"));

                // YearLevel: handle numeric safely
                Object yearObj = snapshot.child("yearLevel").getValue();
                int yearLevel = 0;
                if (yearObj != null) {
                    if (yearObj instanceof Long) {
                        yearLevel = ((Long) yearObj).intValue();
                    } else if (yearObj instanceof String) {
                        try { yearLevel = Integer.parseInt((String) yearObj); } catch (NumberFormatException ignored) {}
                    }
                }
                txtYearLevel.setText(yearLevel > 0 ? String.valueOf(yearLevel) : "N/A");

                // GPA: handle numeric safely
                Object gpaObj = snapshot.child("gpa").getValue();
                double gpa = 0.0;
                if (gpaObj != null) {
                    if (gpaObj instanceof Double) {
                        gpa = (Double) gpaObj;
                    } else if (gpaObj instanceof Long) {
                        gpa = ((Long) gpaObj).doubleValue();
                    } else {
                        try { gpa = Double.parseDouble(gpaObj.toString()); } catch (NumberFormatException ignored) {}
                    }
                }
                txtGPA.setText(String.format("%.2f", gpa));

                // Profile picture
                String profilePicBase64 = snapshot.child("profilePic").getValue(String.class);
                if (profilePicBase64 != null && !profilePicBase64.isEmpty()) {
                    byte[] decodedBytes = Base64.decode(profilePicBase64, Base64.DEFAULT);
                    Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                    imgProfile.setImageBitmap(bitmap);
                } else {
                    imgProfile.setImageResource(R.drawable.placeholder_profile);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(ProfileActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getSafeString(DataSnapshot snapshot, String key) {
        Object obj = snapshot.child(key).getValue();
        return obj != null ? obj.toString() : "";
    }
}
