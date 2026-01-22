package com.example.scholarshipapp1;

import android.os.Bundle;
import android.util.Base64;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.github.barteksc.pdfviewer.PDFView;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

public class PdfViewerActivity extends AppCompatActivity {

    public static final String EXTRA_PDF_BASE64 = "pdf_base64";

    PDFView pdfView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pdf_viewer);

        pdfView = findViewById(R.id.pdfView);

        String base64Data = getIntent().getStringExtra(EXTRA_PDF_BASE64);
        if (base64Data != null && !base64Data.isEmpty()) {
            displayPdf(base64Data);
        } else {
            Toast.makeText(this, "No PDF data provided", Toast.LENGTH_SHORT).show();
        }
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
                    .load();

        } catch (Exception e) {
            Toast.makeText(this, "Error displaying PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
