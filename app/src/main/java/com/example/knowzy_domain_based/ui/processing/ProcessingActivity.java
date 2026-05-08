package com.example.knowzy_domain_based.ui.processing;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_processing);

        input = getIntent().getStringExtra("input");

        if (input == null || input.isEmpty()) {
            Toast.makeText(this, "Invalid input", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(ProcessingViewModel.class);

        observeViewModel();

        viewModel.analyze(input);
    }

    private void observeViewModel() {

        // 🔹 Loading
        viewModel.isLoading().observe(this, isLoading -> {
            findViewById(R.id.progressBar)
                    .setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        // 🔹 Success
        viewModel.getResult().observe(this, result -> {

            BaseDecision decision = new BaseDecision(
                    input,
                    result.getSituation(),
                    result.getMeaning(),
                    result.getRiskLevel(),
                    result.getConfidence(),
                    System.currentTimeMillis()
            );

            // 🔥 Save to Firestore
            DecisionRepository repo = new DecisionRepository();
            repo.saveDecision(decision);

            Intent intent = new Intent(ProcessingActivity.this, ResultActivity.class);
            intent.putExtra("decision", decision);

            startActivity(intent);
            finish();
        });

        // 🔹 Error
        viewModel.getError().observe(this, error -> {
            Toast.makeText(this, error, Toast.LENGTH_LONG).show();

            findViewById(R.id.btnRetry).setVisibility(View.VISIBLE);
        });

        // 🔹 Retry Button
        findViewById(R.id.btnRetry).setOnClickListener(v -> {
            viewModel.analyze(input);
        });
    }
}