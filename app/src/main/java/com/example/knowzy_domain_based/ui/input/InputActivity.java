package com.example.knowzy_domain_based.ui.input;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.knowzy_domain_based.R;
import com.example.knowzy_domain_based.ui.processing.ProcessingActivity;

public class InputActivity extends AppCompatActivity {

    private EditText etInput;
    private Button btnContinue;
    private TextView btnBack;

    private LinearLayout btnVoice, btnText;

    private String inputMode = "text"; // default

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_input_new);

        initViews();
        setupListeners();
    }

    private void initViews() {
        etInput = findViewById(R.id.etInput);
        btnContinue = findViewById(R.id.btnContinue);
        btnBack = findViewById(R.id.btnBack);

        btnVoice = findViewById(R.id.btnVoice);
        btnText = findViewById(R.id.btnText);
    }

    private void setupListeners() {

        // 🔹 BACK
        btnBack.setOnClickListener(v -> finish());

        // 🔹 INPUT MODE: VOICE
        btnVoice.setOnClickListener(v -> {
            inputMode = "voice";
            Toast.makeText(this, "Voice mode selected", Toast.LENGTH_SHORT).show();
        });

        // 🔹 INPUT MODE: TEXT
        btnText.setOnClickListener(v -> {
            inputMode = "text";
            Toast.makeText(this, "Text mode selected", Toast.LENGTH_SHORT).show();
        });

        // 🔹 CONTINUE
        btnContinue.setOnClickListener(v -> {

            String input = etInput.getText().toString().trim();

            // 🔥 VALIDATION
            if (TextUtils.isEmpty(input) || input.length() < 10) {
                etInput.setError("Enter more details (min 10 characters)");
                return;
            }

            // 🔥 PASS DATA
            Intent intent = new Intent(InputActivity.this, ProcessingActivity.class);
            intent.putExtra("input", input);
            intent.putExtra("mode", inputMode); // 🔥 important for future
            startActivity(intent);
        });
    }
}