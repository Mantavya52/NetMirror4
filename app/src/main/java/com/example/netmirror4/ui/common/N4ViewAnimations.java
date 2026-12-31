package com.example.netmirror4.ui.common;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

/** Small, reusable view animations so every screen moves the same way. */
public final class N4ViewAnimations {

    public static final long N4_DURATION_SHORT = 200L;
    public static final long N4_DURATION_MEDIUM = 350L;

    private N4ViewAnimations() {
    }

    /** Fades {@code show} in and {@code hide} out in place. */
    public static void crossFade(@NonNull View show, @NonNull View hide) {
        fadeIn(show);
        fadeOut(hide);
    }

    public static void fadeIn(@NonNull View view) {
        if (view.getVisibility() == View.VISIBLE && view.getAlpha() == 1f) {
            return;
        }
        view.animate().cancel();
        view.setVisibility(View.VISIBLE);
        view.animate()
                .alpha(1f)
                .setDuration(N4_DURATION_SHORT)
                .setInterpolator(new FastOutSlowInInterpolator())
                .start();
    }

    public static void fadeOut(@NonNull View view) {
        if (view.getVisibility() != View.VISIBLE) {
            return;
        }
        view.animate().cancel();
        view.animate()
                .alpha(0f)
                .setDuration(N4_DURATION_SHORT)
                .setInterpolator(new FastOutSlowInInterpolator())
                .withEndAction(() -> view.setVisibility(View.INVISIBLE))
                .start();
    }
}
