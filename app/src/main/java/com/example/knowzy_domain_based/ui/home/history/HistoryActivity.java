package com.example.knowzy_domain_based.ui.history;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.knowzy_domain_based.R;
import com.example.knowzy_domain_based.ui.input.InputActivity;

import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView rvHistory;
    private TextView tvEmpty;
    private Button btnNewCase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        rvHistory = findViewById(R.id.rvHistory);
        tvEmpty = findViewById(R.id.tvEmpty);
        btnNewCase = findViewById(R.id.btnNewCase);

        rvHistory.setLayoutManager(new LinearLayoutManager(this));

        loadData();

        btnNewCase.setOnClickListener(v ->
                startActivity(new Intent(this, InputActivity.class))
        );
    }

    private void loadData() {

        List<String> list = new ArrayList<>();

        // 🔥 TEMP DATA
        list.add("Workplace Harassment");
        list.add("Property Dispute");
        list.add("Online Fraud");

        if (list.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            rvHistory.setAdapter(new HistoryAdapter(list));
        }
    }
}