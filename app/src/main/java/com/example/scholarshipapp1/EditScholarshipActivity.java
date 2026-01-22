package com.example.scholarshipapp1;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class EditScholarshipActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 100;

    EditText etName, etDescription, etDeadline, etBenefits, etRequirements;
    ImageView imgScholarship;
    Button btnUpdate, btnSelectImage;

    DatabaseReference dbRef;
    String scholarshipId;
    String imageBase64; // store the Base64 image

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_scholarship);

        etName = findViewById(R.id.etName);
        etDescription = findViewById(R.id.etDescription);
        etDeadline = findViewById(R.id.etDeadline);
        etBenefits = findViewById(R.id.etBenefits);
        etRequirements = findViewById(R.id.etRequirements);
        imgScholarship = findViewById(R.id.imgScholarship);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnSelectImage = findViewById(R.id.btnSelectImage);

        scholarshipId = getIntent().getStringExtra("scholarshipId");
        if (scholarshipId == null || scholarshipId.isEmpty()) {
            Toast.makeText(this, "Missing scholarship ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dbRef = FirebaseDatabase.getInstance().getReference("scholarships").child(scholarshipId);
        loadScholarshipDetails();

        btnSelectImage.setOnClickListener(v -> selectImageFromGallery());
        btnUpdate.setOnClickListener(v -> updateScholarship());
    }

    private void loadScholarshipDetails() {
        dbRef.addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Scholarship s = snapshot.getValue(Scholarship.class);
                if (s != null) {
                    etName.setText(s.name);
                    etDescription.setText(s.description);
                    etDeadline.setText(s.deadline);
                    etBenefits.setText(s.benefits);
                    etRequirements.setText(s.requirements);

                    imageBase64 = s.imageBase64;
                    if (imageBase64 != null && !imageBase64.isEmpty()) {
                        byte[] decodedBytes = Base64.decode(imageBase64, Base64.DEFAULT);
                        Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                        imgScholarship.setImageBitmap(bitmap);
                    }
                } else {
                    Toast.makeText(EditScholarshipActivity.this, "Scholarship not found", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(EditScholarshipActivity.this, "Failed to load data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void selectImageFromGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Select Image"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            try {
                Uri imageUri = data.getData();
                InputStream is = getContentResolver().openInputStream(imageUri);
                Bitmap bitmap = BitmapFactory.decodeStream(is);
                imgScholarship.setImageBitmap(bitmap);

                // Convert to Base64
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
                byte[] bytes = baos.toByteArray();
                imageBase64 = Base64.encodeToString(bytes, Base64.DEFAULT);

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Failed to select image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void updateScholarship() {
        String name = etName.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        String deadline = etDeadline.getText().toString().trim();
        String benefits = etBenefits.getText().toString().trim();
        String requirements = etRequirements.getText().toString().trim();

        if (name.isEmpty() || desc.isEmpty() || deadline.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Scholarship updated = new Scholarship(
                scholarshipId, name, desc, deadline, benefits, requirements, imageBase64
        );

        dbRef.setValue(updated)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Updated Successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
