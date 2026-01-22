package com.example.scholarshipapp1;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.*;

public class RegisterActivity extends AppCompatActivity {

    private EditText etStudentId, etEmail, etPassword, etName, etDepartment, etCourse,
            etGPA, etStanding, etContact, etAddress;
    private Spinner spinnerYearLevel;
    private Button btnRegister, btnGoLogin;

    private FirebaseAuth auth;
    private DatabaseReference db;
    private ProgressDialog loading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        auth = FirebaseAuth.getInstance();
        db = FirebaseDatabase.getInstance().getReference("Students");

        loading = new ProgressDialog(this);
        loading.setMessage("Registering...");
        loading.setCancelable(false);

        // Bind views
        etStudentId = findViewById(R.id.etStudentId);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etName = findViewById(R.id.etName);
        etDepartment = findViewById(R.id.etDepartment);
        etCourse = findViewById(R.id.etCourse);
        spinnerYearLevel = findViewById(R.id.spinnerYearLevel);
        etGPA = findViewById(R.id.etGPA);
        etStanding = findViewById(R.id.etStanding);
        etContact = findViewById(R.id.etContact);
        etAddress = findViewById(R.id.etAddress);
        btnRegister = findViewById(R.id.btnRegister);
        btnGoLogin = findViewById(R.id.btnGoLogin);

        // Setup spinner with hint
        List<String> yearLevels = new ArrayList<>();
        yearLevels.add("Select Year Level");
        yearLevels.add("1");
        yearLevels.add("2");
        yearLevels.add("3");
        yearLevels.add("4");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                yearLevels
        );
        spinnerYearLevel.setAdapter(adapter);

        btnRegister.setOnClickListener(v -> registerStudent());

        btnGoLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void registerStudent() {
        String studentId = etStudentId.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String name = etName.getText().toString().trim();
        String department = etDepartment.getText().toString().trim();
        String course = etCourse.getText().toString().trim();
        String yearLevelStr = spinnerYearLevel.getSelectedItem().toString();
        String gpaStr = etGPA.getText().toString().trim();
        String standing = etStanding.getText().toString().trim();
        String contact = etContact.getText().toString().trim();
        String address = etAddress.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(studentId) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)
                || TextUtils.isEmpty(name) || TextUtils.isEmpty(department)
                || TextUtils.isEmpty(course) || TextUtils.isEmpty(gpaStr)
                || TextUtils.isEmpty(standing) || TextUtils.isEmpty(contact)
                || TextUtils.isEmpty(address)) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (yearLevelStr.equals("Select Year Level")) {
            Toast.makeText(this, "Please select a valid year level", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            return;
        }

        int yearLevel;
        double gpa;
        try {
            yearLevel = Integer.parseInt(yearLevelStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid year level", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            gpa = Double.parseDouble(gpaStr);
        } catch (NumberFormatException e) {
            etGPA.setError("Enter a valid GPA");
            return;
        }

        if (contact.length() < 10) {
            etContact.setError("Enter a valid contact number");
            return;
        }

        loading.show();

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String uid = auth.getCurrentUser().getUid();

                        Map<String, Object> student = new HashMap<>();
                        student.put("studentId", studentId);
                        student.put("name", name);
                        student.put("department", department);
                        student.put("course", course);
                        student.put("yearLevel", yearLevel);
                        student.put("gpa", gpa);
                        student.put("standing", standing);
                        student.put("contact", contact);
                        student.put("address", address);
                        student.put("email", email);
                        student.put("uid", uid);
                        student.put("role", "user");

                        db.child(uid).setValue(student).addOnCompleteListener(writeTask -> {
                            loading.dismiss();
                            if (writeTask.isSuccessful()) {
                                Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(this, LoginActivity.class));
                                finish();
                            } else {
                                Toast.makeText(this, "Database Error: " + writeTask.getException(), Toast.LENGTH_LONG).show();
                            }
                        });

                    } else {
                        loading.dismiss();
                        Toast.makeText(this, "Auth Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}