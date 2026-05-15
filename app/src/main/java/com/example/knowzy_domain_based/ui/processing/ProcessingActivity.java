package com.example.knowzy_domain_based.ui.processing;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.knowzy_domain_based.R;
import com.example.knowzy_domain_based.data.model.BaseDecision;
import com.example.knowzy_domain_based.data.repository.DecisionRepository;
import com.example.knowzy_domain_based.ui.result.ResultActivity;

public class ProcessingActivity extends AppCompatActivity {

    private ProcessingViewModel viewModel;

    private String input;
    private String mode;

    private ProgressBar progressBar;
    private View btnRetry;
    private TextView tvStatus;

    private boolean hasStarted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_processing);

        initViews();

        input = getIntent().getStringExtra("input");
        mode = getIntent().getStringExtra("mode");

        if (input == null || input.trim().isEmpty()) {
            Toast.makeText(this, getString(R.string.invalid_input), Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(ProcessingViewModel.class);

        observeViewModel();

        if (!hasStarted) {
            hasStarted = true;
            viewModel.analyze(input);
        }
    }

    private void initViews() {
        progressBar = findViewById(R.id.progressBar);
        btnRetry = findViewById(R.id.btnRetry);
        tvStatus = findViewById(R.id.tvStatus);
    }

    private void observeViewModel() {

        // 🔹 Loading State
        viewModel.isLoading().observe(this, isLoading -> {

            if (progressBar != null) {
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            }

            if (tvStatus != null && isLoading) {
                tvStatus.setText(getString(R.string.processing_analyzing));
            }

            if (btnRetry != null && isLoading) {
                btnRetry.setVisibility(View.GONE);
            }
        });

        // 🔹 Success State
        viewModel.getResult().observe(this, result -> {

            if (result == null) return;

            BaseDecision decision = new BaseDecision(
                    input,
                    result.getSituation(),
                    result.getMeaning(),
                    result.getRiskLevel(),
                    result.getConfidence(),
                    System.currentTimeMillis()
            );

            // 🔥 Save to Firestore
            new DecisionRepository().saveDecision(decision);

            Intent intent = new Intent(ProcessingActivity.this, ResultActivity.class);
            intent.putExtra("decision", decision);
            intent.putExtra("mode", mode);

            startActivity(intent);
            finish();
        });

        // 🔹 Error State
        viewModel.getError().observe(this, error -> {

            if (error == null) return;

            Toast.makeText(this, error, Toast.LENGTH_LONG).show();

            if (progressBar != null) {
                progressBar.setVisibility(View.GONE);
            }

            if (tvStatus != null) {
                tvStatus.setText(getString(R.string.processing_error));
            }

            if (btnRetry != null) {
                btnRetry.setVisibility(View.VISIBLE);
            }
        });

        // 🔹 Retry
        if (btnRetry != null) {
            btnRetry.setOnClickListener(v -> {
                if (tvStatus != null) {
                    tvStatus.setText(getString(R.string.processing_retrying));
                }
                viewModel.analyze(input);
            });
        }
    }
}