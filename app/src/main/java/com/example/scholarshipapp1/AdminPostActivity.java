package com.example.scholarshipapp1;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class AdminPostActivity extends AppCompatActivity {

    ImageView imgPreview;
    Button btnChooseImage, btnPost;
    EditText etName, etDescription, etDeadline, etBenefits, etRequirements;

    Uri imageUri;
    DatabaseReference db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_post);

        imgPreview = findViewById(R.id.imgPreview);
        btnChooseImage = findViewById(R.id.btnChooseImage);
        btnPost = findViewById(R.id.btnPost);

        etName = findViewById(R.id.etName);
        etDescription = findViewById(R.id.etDescription);
        etDeadline = findViewById(R.id.etDeadline);
        etBenefits = findViewById(R.id.etBenefits);
        etRequirements = findViewById(R.id.etRequirements);

        db = FirebaseDatabase.getInstance().getReference("scholarships");

        btnChooseImage.setOnClickListener(v -> pickImage());
        btnPost.setOnClickListener(v -> uploadScholarship());
    }

    private void pickImage() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, 100);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            imageUri = data.getData();
            imgPreview.setImageURI(imageUri);
        }
    }

    private String convertImageToBase64(Uri uri) {
        try {
            InputStream is = getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(is);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos); // Compress quality 80%
            byte[] bytes = baos.toByteArray();

            return Base64.encodeToString(bytes, Base64.DEFAULT);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void uploadScholarship() {
        if (imageUri == null) {
            Toast.makeText(this, "Please choose an image", Toast.LENGTH_SHORT).show();
            return;
        }

        ProgressDialog pd = new ProgressDialog(this);
        pd.setMessage("Uploading...");
        pd.setCancelable(false);
        pd.show();

        String base64Image = convertImageToBase64(imageUri);
        if (base64Image == null) {
            pd.dismiss();
            Toast.makeText(this, "Failed to convert image", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = db.push().getKey();

        Map<String, Object> scholarship = new HashMap<>();
        scholarship.put("name", etName.getText().toString());
        scholarship.put("description", etDescription.getText().toString());
        scholarship.put("deadline", etDeadline.getText().toString());
        scholarship.put("benefits", etBenefits.getText().toString());
        scholarship.put("requirements", etRequirements.getText().toString());
        scholarship.put("imageBase64", base64Image);

        db.child(id).setValue(scholarship)
                .addOnCompleteListener(task -> {
                    pd.dismiss();
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Scholarship Posted!", Toast.LENGTH_SHORT).show();
                        finish(); // go back
                    } else {
                        Toast.makeText(this, "Failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
