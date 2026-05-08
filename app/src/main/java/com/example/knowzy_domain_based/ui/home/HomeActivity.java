package com.example.knowzy_domain_based.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.knowzy_domain_based.R;
import com.example.knowzy_domain_based.data.model.BaseDecision;
import com.example.knowzy_domain_based.data.repository.DecisionRepository;
import com.example.knowzy_domain_based.ui.auth.LoginActivity;
import com.example.knowzy_domain_based.ui.emergency.EmergencyActivity;
import com.example.knowzy_domain_based.ui.home.adapter.RecentAdapter;
import com.example.knowzy_domain_based.ui.input.InputActivity;
import com.example.knowzy_domain_based.ui.profile.ProfileActivity;
import com.example.knowzy_domain_based.ui.result.ResultActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private View btnStart, btnEmergency;
    private View btnKnowRights, btnLegalHelp, btnHelpline, btnNearby;

    private ImageView btnMenu, btnNotification, btnProfile;

    private RecyclerView rvRecent;
    private TextView tvConfidence;
    private ProgressBar progressConfidence;

    private View layoutEmpty;
    private ProgressBar progressBar;

    private Animation pressAnim, releaseAnim;

    private FirebaseAuth mAuth;

    private RecentAdapter adapter;
    private final List<BaseDecision> decisionList = new ArrayList<>();

    private boolean isNavigating = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        mAuth = FirebaseAuth.getInstance();

        initViews();
        initAnimations();
        setupRecycler();
        setupClickListeners();
        setupDummyStatus();
        loadRecentData();
    }

    private void initViews() {

        btnStart = findViewById(R.id.btnStart);
        btnEmergency = findViewById(R.id.btnEmergency);

        btnKnowRights = findViewById(R.id.btnKnowRights);
        btnLegalHelp = findViewById(R.id.btnLegalHelp);
        btnHelpline = findViewById(R.id.btnHelpline);
        btnNearby = findViewById(R.id.btnNearby);

        btnMenu = findViewById(R.id.btnMenu);
        btnNotification = findViewById(R.id.btnNotification);
        btnProfile = findViewById(R.id.btnProfile);

        rvRecent = findViewById(R.id.rvRecent);

        tvConfidence = findViewById(R.id.tvConfidence);
        progressConfidence = findViewById(R.id.progressConfidence);

        progressBar = findViewById(R.id.progressBar);
        layoutEmpty = findViewById(R.id.layoutEmpty);
    }

    private void initAnimations() {
        pressAnim = AnimationUtils.loadAnimation(this, R.anim.scale_press);
        releaseAnim = AnimationUtils.loadAnimation(this, R.anim.scale_release);
    }

    private void setupRecycler() {

        rvRecent.setLayoutManager(new LinearLayoutManager(this));

        adapter = new RecentAdapter(decisionList);
        rvRecent.setAdapter(adapter);

        adapter.setOnItemClickListener(decision -> navigate(() -> {
            Intent intent = new Intent(this, ResultActivity.class);
            intent.putExtra("decision", decision);
            startActivity(intent);
        }));
    }

    private void loadRecentData() {

        showLoading(true);
        showEmpty(false);

        DecisionRepository repo = new DecisionRepository();

        repo.getDecisions(new DecisionRepository.OnResultListener() {

            @Override
            public void onSuccess(List<BaseDecision> decisions) {

                showLoading(false);

                decisionList.clear();

                if (decisions == null || decisions.isEmpty()) {
                    showEmpty(true);
                    adapter.notifyDataSetChanged();
                    return;
                }

                decisionList.addAll(decisions);
                showEmpty(false);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(String error) {

                showLoading(false);
                showEmpty(true);

                Toast.makeText(HomeActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupClickListeners() {

        applyTouchEffect(btnStart, InputActivity.class);
        applyTouchEffect(btnEmergency, EmergencyActivity.class);

        // 🔥 NEW ACTIONS
        applyTouchEffect(btnKnowRights, InputActivity.class);
        applyTouchEffect(btnLegalHelp, InputActivity.class);
        applyTouchEffect(btnHelpline, EmergencyActivity.class);
        applyTouchEffect(btnNearby, EmergencyActivity.class);

        View btnText = findViewById(R.id.btnText);
        if (btnText != null) {
            btnText.setOnClickListener(v ->
                    startActivity(new Intent(this, InputActivity.class)));
        }

        if (btnMenu != null) btnMenu.setOnClickListener(v -> openMenu());
        if (btnNotification != null) btnNotification.setOnClickListener(v -> openNotifications());
        if (btnProfile != null) btnProfile.setOnClickListener(v -> openProfile());
    }

    private void setupDummyStatus() {

        int confidence = 82;

        if (progressConfidence != null) {
            progressConfidence.setProgress(confidence);
        }

        if (tvConfidence != null) {
            tvConfidence.setText(confidence + "%");
        }
    }

    private void applyTouchEffect(View view, Class<?> destination) {

        if (view == null) return;

        view.setOnTouchListener((v, event) -> {

            switch (event.getAction()) {

                case MotionEvent.ACTION_DOWN:
                    v.startAnimation(pressAnim);
                    return true;

                case MotionEvent.ACTION_UP:
                    v.startAnimation(releaseAnim);

                    navigate(() -> startActivity(
                            new Intent(HomeActivity.this, destination)
                    ));

                    return true;

                case MotionEvent.ACTION_CANCEL:
                    v.startAnimation(releaseAnim);
                    return true;
            }

            return false;
        });
    }

    // 🔥 CENTRALIZED NAVIGATION CONTROL
    private void navigate(Runnable action) {
        if (isNavigating) return;

        isNavigating = true;
        action.run();

        rvRecent.postDelayed(() -> isNavigating = false, 400);
    }

    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    private void showEmpty(boolean show) {
        if (layoutEmpty != null) {
            layoutEmpty.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    private void openMenu() {}

    private void openNotifications() {}

    private void openProfile() {

        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {
            startActivity(new Intent(this, LoginActivity.class));
        } else {
            startActivity(new Intent(this, ProfileActivity.class));
        }
    }
}