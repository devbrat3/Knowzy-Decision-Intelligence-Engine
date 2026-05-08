package com.example.knowzy_domain_based.ui.processing;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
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

    private ProgressBar progressBar;
    private View btnRetry;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_processing);

        initViews();

        input = getIntent().getStringExtra("input");

        if (input == null || input.trim().isEmpty()) {
            Toast.makeText(this, "Invalid input", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(ProcessingViewModel.class);

        observeViewModel();

        viewModel.analyze(input);
    }

    private void initViews() {
        progressBar = findViewById(R.id.progressBar);
        btnRetry = findViewById(R.id.btnRetry);
    }

    private void observeViewModel() {

        // 🔹 Loading State
        viewModel.isLoading().observe(this, isLoading -> {

            if (progressBar != null) {
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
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

            if (btnRetry != null) {
                btnRetry.setVisibility(View.VISIBLE);
            }
        });

        // 🔹 Retry Click
        if (btnRetry != null) {
            btnRetry.setOnClickListener(v -> {
                viewModel.analyze(input);
            });
        }
    }
}