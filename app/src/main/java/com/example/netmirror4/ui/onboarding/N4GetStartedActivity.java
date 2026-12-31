package com.example.netmirror4.ui.onboarding;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.OvershootInterpolator;

import androidx.annotation.Nullable;

import com.example.netmirror4.R;
import com.example.netmirror4.data.local.N4UserPreferences;
import com.example.netmirror4.ui.base.N4BaseActivity;
import com.example.netmirror4.ui.main.N4MainActivity;
import com.example.netmirror4.ui.splash.N4SparksView;

/**
 * Last onboarding screen. "Get Started" marks onboarding done and opens home. The logo throws
 * sparks when the page opens and on every tap.
 */
public class N4GetStartedActivity extends N4BaseActivity {

    private static final float N4_START_SCALE = 0.8f;
    private static final long N4_POP_MS = 450L;

    private N4SparksView n4Sparks;
    private View n4Logo;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.n4_activity_get_started);
        applySystemBarPadding(findViewById(R.id.n4_ready_root));
        n4Sparks = findViewById(R.id.n4_ready_sparks);
        n4Logo = findViewById(R.id.n4_ready_logo);
        findViewById(R.id.n4_ready_button).setOnClickListener(v -> openHome());
        n4Logo.setOnClickListener(v -> celebrate());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Posted: after a rotation the logo has no position yet.
        n4Logo.post(this::celebrate);
    }

    private void openHome() {
        N4UserPreferences.getInstance().setOnboarded(true);
        Intent intent = new Intent(this, N4MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void celebrate() {
        int[] sparksAt = new int[2];
        int[] logoAt = new int[2];
        n4Sparks.getLocationInWindow(sparksAt);
        n4Logo.getLocationInWindow(logoAt);
        n4Sparks.burst(logoAt[0] - sparksAt[0] + n4Logo.getWidth() / 2f,
                logoAt[1] - sparksAt[1] + n4Logo.getHeight() / 2f);

        n4Logo.animate().cancel();
        n4Logo.setScaleX(N4_START_SCALE);
        n4Logo.setScaleY(N4_START_SCALE);
        n4Logo.animate().scaleX(1f).scaleY(1f).setDuration(N4_POP_MS)
                .setInterpolator(new OvershootInterpolator(2.5f)).start();
    }
}
