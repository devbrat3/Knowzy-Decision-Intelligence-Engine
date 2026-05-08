package com.example.knowzy_domain_based.ui.result;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.knowzy_domain_based.R;
import com.example.knowzy_domain_based.data.model.BaseDecision;
import com.example.knowzy_domain_based.ui.refine.RefineActivity;

public class ResultActivity extends AppCompatActivity {

    private TextView tvSituation, tvMeaning, tvRisk, tvConfidence, tvError;
    private ProgressBar progressBar;
    private View btnRefine;

    private BaseDecision decision;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        initViews();
        showLoading(true);

        decision = getIntent().getParcelableExtra("decision");

        if (decision == null) {
            showLoading(false);
            showError("No data available");
            return;
        }

        renderData(decision);
        showLoading(false);

        if (btnRefine != null) {
            btnRefine.setOnClickListener(v -> {
                Intent intent = new Intent(ResultActivity.this, RefineActivity.class);
                intent.putExtra("decision", decision);
                startActivity(intent);
            });
        }
    }

    private void initViews() {

        tvSituation = findViewById(R.id.tvSituation);
        tvMeaning = findViewById(R.id.tvMeaning);
        tvRisk = findViewById(R.id.tvRisk);
        tvConfidence = findViewById(R.id.tvConfidence);
        tvError = findViewById(R.id.tvError);

        progressBar = findViewById(R.id.progressBar);
        btnRefine = findViewById(R.id.btnRefine);
    }

    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    private void showError(String message) {

        if (tvError != null) {
            tvError.setText(message);
            tvError.setVisibility(View.VISIBLE);
        }

        hideContent();
    }

    private void hideContent() {
        if (tvSituation != null) tvSituation.setVisibility(View.GONE);
        if (tvMeaning != null) tvMeaning.setVisibility(View.GONE);
        if (tvRisk != null) tvRisk.setVisibility(View.GONE);
        if (tvConfidence != null) tvConfidence.setVisibility(View.GONE);
    }

    // 🔥 MAIN UI BINDING
    private void renderData(BaseDecision decision) {

        String situation = safe(decision.getSituation());
        String meaning = safe(decision.getMeaning());
        String risk = safe(decision.getRisk());
        double confidence = decision.getConfidence();

        // 🔹 TEXT
        if (tvSituation != null) tvSituation.setText(situation);
        if (tvMeaning != null) tvMeaning.setText(meaning);

        // 🔹 RISK (PROMINENT)
        if (tvRisk != null) {
            tvRisk.setText(risk.toUpperCase());
            applyRiskStyle(tvRisk, risk);
        }

        // 🔹 CONFIDENCE
        if (tvConfidence != null) {
            int percent = (int) (confidence * 100);
            tvConfidence.setText("Confidence • " + percent + "%");
        }
    }

    // 🔥 PREMIUM RISK STYLE
    private void applyRiskStyle(TextView view, String risk) {

        if (risk == null) return;

        switch (risk.toLowerCase()) {

            case "high":
                view.setBackgroundResource(R.drawable.bg_emergency_gradient);
                view.setTextColor(0xFFFFFFFF);
                break;

            case "medium":
                view.setBackgroundResource(R.drawable.bg_button_white);
                view.setTextColor(0xFFB45309); // orange
                break;

            case "low":
                view.setBackgroundResource(R.drawable.bg_button_white);
                view.setTextColor(0xFF15803D); // green
                break;

            default:
                view.setBackgroundResource(R.drawable.bg_glass_card);
                view.setTextColor(0xFFFFFFFF);
                break;
        }

        view.setPadding(16, 8, 16, 8);
    }

    private String safe(String text) {
        return (text == null || text.trim().isEmpty()) ? "N/A" : text;
    }
}