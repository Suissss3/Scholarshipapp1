package com.example.scholarshipapp1;

import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class SupportActivity extends AppCompatActivity {

    private ImageView imgLogo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_support);

        imgLogo = findViewById(R.id.imgLogo);

        // Optionally, you can set the logo programmatically
        // imgLogo.setImageResource(R.drawable.logo_placeholder);
    }
}
