package com.example.knowzy_domain_based.ui.refine;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.knowzy_domain_based.R;
import com.example.knowzy_domain_based.data.model.BaseDecision;
import com.example.knowzy_domain_based.ui.processing.ProcessingViewModel;
import com.example.knowzy_domain_based.ui.result.ResultActivity;

public class RefineActivity extends AppCompatActivity {

    private LinearLayout optionsContainer;
    private Button btnSubmit;

    private String selectedAnswer = "";

    private ProcessingViewModel viewModel;
    private BaseDecision decision;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_refine);

        optionsContainer = findViewById(R.id.optionsContainer);
        btnSubmit = findViewById(R.id.btnSubmit);

        decision = getIntent().getParcelableExtra("decision");

        if (decision == null) {
            Toast.makeText(this, "No data available", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(ProcessingViewModel.class);

        observeViewModel();

        loadQuestions();

        btnSubmit.setOnClickListener(v -> {

            if (selectedAnswer.isEmpty()) return;

            String refinedInput = decision.getInput() + ". Additional detail: " + selectedAnswer;

            viewModel.analyze(refinedInput);
        });
    }

    private void observeViewModel() {

        // 🔹 Loading
        viewModel.isLoading().observe(this, isLoading -> {
            findViewById(R.id.progressBar)
                    .setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        // 🔹 Result
        viewModel.getResult().observe(this, result -> {

            BaseDecision newDecision = new BaseDecision(
                    decision.getInput(),
                    result.getSituation(),
                    result.getMeaning(),
                    result.getRiskLevel(),
                    result.getConfidence(),
                    System.currentTimeMillis()
            );

            Intent intent = new Intent(RefineActivity.this, ResultActivity.class);
            intent.putExtra("decision", newDecision);
            startActivity(intent);
        });

        // 🔹 Error
        viewModel.getError().observe(this, error -> {
            Toast.makeText(this, error, Toast.LENGTH_LONG).show();
        });
    }

    private void loadQuestions() {

        String[] options = {"Yes", "No"};

        for (String option : options) {

            Button btn = new Button(this);
            btn.setText(option);

            btn.setOnClickListener(v -> selectedAnswer = option);

            optionsContainer.addView(btn);
        }
    }
}