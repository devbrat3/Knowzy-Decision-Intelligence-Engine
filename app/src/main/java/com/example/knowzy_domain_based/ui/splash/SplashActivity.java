package com.example.knowzy_domain_based.ui.splash;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.knowzy_domain_based.R;
import com.example.knowzy_domain_based.ui.home.HomeActivity;

public class SplashActivity extends AppCompatActivity {

    private ImageView logoFull;
    private View blurOverlay;

    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        logoFull = findViewById(R.id.logoFull);
        blurOverlay = findViewById(R.id.blurOverlay);

        animateBackground();
        startAnimations();
    }

    private void animateBackground() {

        View root = findViewById(android.R.id.content);

        int startColor = 0xFF0A2A43;
        int midColor   = 0xFF0F6F73;
        int endColor   = 0xFF0A2A43;

        ValueAnimator animator = ValueAnimator.ofObject(
                new ArgbEvaluator(),
                startColor,
                midColor,
                endColor
        );

        animator.setDuration(2500);

        animator.addUpdateListener(animation ->
                root.setBackgroundColor((int) animation.getAnimatedValue())
        );

        animator.start();
    }

    private void startAnimations() {

        float startScale = 1.2f;
        float endScale   = 0.8f;

        ValueAnimator zoomAnimator = ValueAnimator.ofFloat(startScale, endScale);
        zoomAnimator.setDuration(1600);
        zoomAnimator.setInterpolator(new DecelerateInterpolator(1.4f));

        zoomAnimator.addUpdateListener(animation -> {

            float value = (float) animation.getAnimatedValue();

            logoFull.setScaleX(value);
            logoFull.setScaleY(value);

            float progress = (value - endScale) / (startScale - endScale);
            blurOverlay.setAlpha(progress * 0.4f);
        });

        zoomAnimator.start();

        handler.postDelayed(() -> {

            findViewById(android.R.id.content)
                    .animate()
                    .alpha(0f)
                    .setDuration(400)
                    .withEndAction(() -> {
                        startActivity(new Intent(this, HomeActivity.class));
                        finish();
                    })
                    .start();

        }, 2600);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}