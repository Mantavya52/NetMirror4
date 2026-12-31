package com.example.netmirror4.ui.splash;

import android.annotation.SuppressLint;
import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.netmirror4.R;
import com.example.netmirror4.data.local.N4UserPreferences;
import com.example.netmirror4.ui.base.N4BaseActivity;
import com.example.netmirror4.ui.main.N4MainActivity;
import com.example.netmirror4.ui.onboarding.N4Onboarding1Activity;

/**
 * Animated, touchable logo shown when the app starts. Dragging tilts the logo and leaves
 * sparks, but touching never opens the app sooner: it opens by itself, and never
 * leaves while a finger is down.
 */
@SuppressLint("CustomSplashScreen") // The system splash can't react to touch; it is left plain.
public class N4SplashActivity extends N4BaseActivity {

    /** Time on screen without any touch, and after the last touch. */
    private static final long N4_AUTO_OPEN_MS = 2600L;
    private static final long N4_AFTER_TOUCH_MS = 1200L;

    private static final long N4_MARK_MS = 700L;
    private static final long N4_BURST_DELAY_MS = 450L;
    private static final long N4_TAGLINE_DELAY_MS = 850L;
    private static final long N4_FADE_MS = 400L;
    private static final long N4_TILT_MS = 120L;
    private static final long N4_SETTLE_MS = 500L;

    private static final float N4_MAX_TILT = 28f;
    private static final float N4_CAMERA_DISTANCE = 8000f;

    private final Handler n4Handler = new Handler(Looper.getMainLooper());
    private final Runnable n4Open = this::openApp;
    private final Runnable n4IntroBurst = this::burstFromLogo;

    private N4SparksView n4Sparks;
    private View n4Logo;
    private View n4Mark;
    private int n4TouchSlop;
    private float n4DownX;
    private float n4DownY;
    /** The finger moved, so it leaves a trail of sparks. */
    private boolean n4Dragged;
    private boolean n4Opened;
    /** When the app opens if nobody touches the screen (uptime). */
    private long n4OpenAt;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Launcher tapped while the app is already open: go back to the screen the user left.
        if (!isTaskRoot()) {
            finish();
            return;
        }
        setContentView(R.layout.n4_activity_splash);
        applySystemBarPadding(findViewById(R.id.n4_splash_content));

        n4Sparks = findViewById(R.id.n4_splash_sparks);
        n4Logo = findViewById(R.id.n4_splash_logo);
        n4Mark = findViewById(R.id.n4_splash_mark);
        n4TouchSlop = ViewConfiguration.get(this).getScaledTouchSlop();

        n4Logo.setCameraDistance(N4_CAMERA_DISTANCE * getResources().getDisplayMetrics().density);
        if (savedInstanceState == null) {
            playIntro();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        n4OpenAt = SystemClock.uptimeMillis() + N4_AUTO_OPEN_MS;
        n4Handler.postDelayed(n4Open, N4_AUTO_OPEN_MS);
    }

    @Override
    protected void onStop() {
        n4Handler.removeCallbacksAndMessages(null);
        super.onStop();
    }

    // region Intro

    /** The logo spins in with sparks, then the texts appear. */
    private void playIntro() {
        n4Mark.setAlpha(0f);
        n4Mark.setScaleX(0.4f);
        n4Mark.setScaleY(0.4f);
        n4Mark.setRotation(-90f);
        n4Mark.animate().alpha(1f).scaleX(1f).scaleY(1f).rotation(0f).setDuration(N4_MARK_MS)
                .setInterpolator(new OvershootInterpolator(1.2f)).start();

        n4Handler.postDelayed(n4IntroBurst, N4_BURST_DELAY_MS + N4_FADE_MS / 2);

        fadeIn(findViewById(R.id.n4_splash_tagline), N4_TAGLINE_DELAY_MS);
    }

    private static void fadeIn(@NonNull View view, long delay) {
        view.setAlpha(0f);
        view.animate().alpha(1f).setStartDelay(delay).setDuration(N4_FADE_MS)
                .setInterpolator(new DecelerateInterpolator()).start();
    }

    private void burstFromLogo() {
        int[] position = centerOfLogo();
        n4Sparks.burst(position[0], position[1]);
    }

    // endregion

    // region Touch

    /** Watches every touch here, so the whole screen reacts. */
    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                n4Handler.removeCallbacks(n4Open);
                n4Dragged = false;
                n4DownX = x;
                n4DownY = y;
                n4Sparks.burst(x, y);
                tiltTowards(x, y);
                break;
            case MotionEvent.ACTION_MOVE:
                if (Math.hypot(x - n4DownX, y - n4DownY) > n4TouchSlop) {
                    n4Dragged = true;
                }
                if (n4Dragged) {
                    n4Sparks.trail(x, y);
                    tiltTowards(x, y);
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                settle();
                n4Handler.removeCallbacks(n4Open);
                // Never sooner than without a touch.
                n4Handler.postAtTime(n4Open, Math.max(n4OpenAt,
                        SystemClock.uptimeMillis() + N4_AFTER_TOUCH_MS));
                break;
            default:
                break;
        }
        return super.dispatchTouchEvent(event);
    }

    /** Leans the logo to the finger. */
    private void tiltTowards(float x, float y) {
        int[] center = centerOfLogo();
        float dx = clamp((x - center[0]) / (n4Sparks.getWidth() / 2f));
        float dy = clamp((y - center[1]) / (n4Sparks.getHeight() / 2f));
        n4Logo.animate().rotationY(dx * N4_MAX_TILT).rotationX(-dy * N4_MAX_TILT)
                .setDuration(N4_TILT_MS).setInterpolator(new DecelerateInterpolator()).start();
    }

    /** Springs the logo back to flat. */
    private void settle() {
        n4Logo.animate().rotationX(0f).rotationY(0f).setDuration(N4_SETTLE_MS)
                .setInterpolator(new OvershootInterpolator(2f)).start();
    }

    private static float clamp(float value) {
        return Math.max(-1f, Math.min(1f, value));
    }

    private int[] centerOfLogo() {
        int[] position = new int[2];
        // The brand block doesn't rotate, so its place on screen is stable while tilting.
        View brand = findViewById(R.id.n4_splash_brand);
        brand.getLocationInWindow(position);
        position[0] += brand.getWidth() / 2;
        position[1] += n4Logo.getHeight() / 2;
        return position;
    }

    // endregion

    /** Home when onboarding is done, else the onboarding screens. */
    private void openApp() {
        if (n4Opened || isFinishing()) {
            return;
        }
        n4Opened = true;
        n4Handler.removeCallbacksAndMessages(null);
        Class<?> next = N4UserPreferences.getInstance().isOnboarded()
                ? N4MainActivity.class : N4Onboarding1Activity.class;
        startActivity(new Intent(this, next), ActivityOptions.makeCustomAnimation(this,
                android.R.anim.fade_in, android.R.anim.fade_out).toBundle());
        finish();
    }
}
