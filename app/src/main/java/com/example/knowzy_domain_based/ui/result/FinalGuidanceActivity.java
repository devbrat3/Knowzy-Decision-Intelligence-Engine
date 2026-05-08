package com.example.knowzy_domain_based.ui.result;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.knowzy_domain_based.R;

public class FinalGuidanceActivity extends AppCompatActivity {

    private TextView tvSummary, tvConclusion, tvConfidence;
    private Button btnSave, btnShare, btnDownload;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_final_guidance);

        tvSummary = findViewById(R.id.tvSummary);
        tvConclusion = findViewById(R.id.tvConclusion);
        tvConfidence = findViewById(R.id.tvConfidence);

        btnSave = findViewById(R.id.btnSave);
        btnShare = findViewById(R.id.btnShare);
        btnDownload = findViewById(R.id.btnDownload);

        loadData();
        setupActions();
    }

    private void loadData() {

        Intent intent = getIntent();

        String summary = intent.getStringExtra("summary");
        String conclusion = intent.getStringExtra("conclusion");
        double confidence = intent.getDoubleExtra("confidence", 0.85);

        tvSummary.setText(summary != null ? summary : "No summary");
        tvConclusion.setText(conclusion != null ? conclusion : "No conclusion");

        int percent = (int) (confidence * 100);
        tvConfidence.setText("Confidence: " + percent + "%");
    }

    private void setupActions() {

        btnSave.setOnClickListener(v ->
                Toast.makeText(this, "Case Saved", Toast.LENGTH_SHORT).show()
        );

        btnShare.setOnClickListener(v ->
                Toast.makeText(this, "Sharing...", Toast.LENGTH_SHORT).show()
        );

        btnDownload.setOnClickListener(v ->
                Toast.makeText(this, "Downloading PDF...", Toast.LENGTH_SHORT).show()
        );
    }
}