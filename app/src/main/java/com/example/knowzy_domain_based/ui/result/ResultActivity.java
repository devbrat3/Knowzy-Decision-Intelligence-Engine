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
    private ProgressBar progressBar, progressConfidence;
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
            showError(getString(R.string.error_no_data));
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
        progressConfidence = findViewById(R.id.progressConfidence);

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
        if (progressConfidence != null) progressConfidence.setVisibility(View.GONE);
    }

    // 🔥 MAIN UI BINDING
    private void renderData(BaseDecision decision) {

        String situation = safe(decision.getSituation());
        String meaning = safe(decision.getMeaning());
        String risk = safe(decision.getRiskLevel()); // ✅ FIXED
        double confidence = decision.getConfidence();

        // 🔹 TEXT
        if (tvSituation != null) tvSituation.setText(situation);
        if (tvMeaning != null) tvMeaning.setText(meaning);

        // 🔹 RISK
        if (tvRisk != null) {
            tvRisk.setText(risk.toUpperCase());
            applyRiskStyle(tvRisk, risk);
        }

        // 🔹 CONFIDENCE
        int percent = (int) (confidence * 100);

        if (tvConfidence != null) {
            tvConfidence.setText(
                    getString(R.string.confidence_format, percent)
            );
        }

        if (progressConfidence != null) {
            progressConfidence.setProgress(percent);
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
                view.setTextColor(0xFFB45309);
                break;

            case "low":
                view.setBackgroundResource(R.drawable.bg_button_white);
                view.setTextColor(0xFF15803D);
                break;

            default:
                view.setBackgroundResource(R.drawable.bg_glass_card);
                view.setTextColor(0xFFFFFFFF);
                break;
        }

        view.setPadding(20, 10, 20, 10);
    }

    private String safe(String text) {
        return (text == null || text.trim().isEmpty())
                ? getString(R.string.not_available)
                : text;
    }
}