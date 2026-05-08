package com.example.knowzy_domain_based.ui.result;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.knowzy_domain_based.R;
import com.example.knowzy_domain_based.data.model.BaseDecision;
import com.example.knowzy_domain_based.ui.refine.RefineActivity;

public class ResultActivity extends AppCompatActivity {

    private TextView tvSituation, tvMeaning, tvRisk, tvConfidence, tvError;

    private BaseDecision decision;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        initViews();

        decision = getIntent().getParcelableExtra("decision");

        if (decision == null) {
            showError("No data available");
            return;
        }

        renderData(
                decision.getSituation(),
                decision.getMeaning(),
                decision.getRisk(),
                decision.getConfidence()
        );

        // 🔹 Refine button
        findViewById(R.id.btnRefine).setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, RefineActivity.class);
            intent.putExtra("decision", decision);
            startActivity(intent);
        });
    }

    private void initViews() {
        tvSituation = findViewById(R.id.tvSituation);
        tvMeaning = findViewById(R.id.tvMeaning);
        tvRisk = findViewById(R.id.tvRisk);
        tvConfidence = findViewById(R.id.tvConfidence);
        tvError = findViewById(R.id.tvError);
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(TextView.VISIBLE);
    }

    private void renderData(String situation, String meaning, String risk, double confidence) {

        tvSituation.setText(safe(situation));
        tvMeaning.setText(safe(meaning));

        tvRisk.setText("Risk: " + safe(risk));

        if ("high".equalsIgnoreCase(risk)) {
            tvRisk.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        } else if ("medium".equalsIgnoreCase(risk)) {
            tvRisk.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
        } else {
            tvRisk.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        }

        tvConfidence.setText("Confidence: " + confidence);
    }

    private String safe(String text) {
        return text == null ? "N/A" : text;
    }
}