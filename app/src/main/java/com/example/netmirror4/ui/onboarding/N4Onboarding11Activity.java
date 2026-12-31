package com.example.netmirror4.ui.onboarding;

import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.netmirror4.R;
import com.example.netmirror4.ui.base.N4BaseActivity;

/** Onboarding screen 11 of 16: discover movies. */
public class N4Onboarding11Activity extends N4BaseActivity {

    /** Same order as R.array.n4_welcome_discover_points. */
    private static final int[] N4_ICONS = {
            R.drawable.n4_ic_welcome_fire,
            R.drawable.n4_ic_welcome_tv,
            R.drawable.n4_ic_welcome_heart,
    };
    private static final long N4_CLOSE_MS = 180L;
    private static final long N4_OPEN_MS = 500L;

    private View n4Left;
    private View n4Right;
    private View n4Main;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.n4_activity_onboarding11);
        applySystemBarPadding(findViewById(R.id.n4_onboarding_root));
        findViewById(R.id.n4_onboarding_button).setOnClickListener(v -> openNext());
        n4Left = findViewById(R.id.n4_discover_card_left);
        n4Right = findViewById(R.id.n4_discover_card_right);
        n4Main = findViewById(R.id.n4_discover_card_main);
        findViewById(R.id.n4_discover_art).setOnClickListener(v -> shuffleCards());
        showPoints();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE,
                    R.anim.n4_slide_in_start, R.anim.n4_slide_out_end);
        }
    }

    /** Going back slides the previous screen in again (Android 14+ sets this in onCreate). */
    @SuppressWarnings("deprecation")
    @Override
    public void finish() {
        super.finish();
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overridePendingTransition(R.anim.n4_slide_in_start, R.anim.n4_slide_out_end);
        }
    }

    private void openNext() {
        startActivity(new Intent(this, N4Onboarding12Activity.class),
                ActivityOptions.makeCustomAnimation(this,
                        R.anim.n4_slide_in_end, R.anim.n4_slide_out_start).toBundle());
    }

    @Override
    protected void onResume() {
        super.onResume();
        openCards();
    }

    /** Short lines under the text. */
    private void showPoints() {
        String[] texts = getResources().getStringArray(R.array.n4_welcome_discover_points);
        ViewGroup parent = findViewById(R.id.n4_welcome_points);
        for (int i = 0; i < texts.length; i++) {
            View point = getLayoutInflater().inflate(R.layout.n4_item_onboarding_point, parent, false);
            ((ImageView) point.findViewById(R.id.n4_welcome_point_icon)).setImageResource(N4_ICONS[i]);
            ((TextView) point.findViewById(R.id.n4_welcome_point_text)).setText(texts[i]);
            parent.addView(point);
        }
    }

    private void shuffleCards() {
        moveCard(n4Left, 0f, 0f, N4_CLOSE_MS, this::openCards);
        moveCard(n4Right, 0f, 0f, N4_CLOSE_MS, null);
        n4Main.animate().cancel();
        n4Main.setRotation(0f);
        n4Main.animate().rotation(360f).setDuration(N4_CLOSE_MS + N4_OPEN_MS).start();
    }

    private void openCards() {
        float fan = getResources().getDimension(R.dimen.n4_welcome_art_fan);
        moveCard(n4Left, -fan, -10f, N4_OPEN_MS, null);
        moveCard(n4Right, fan, 10f, N4_OPEN_MS, null);
    }

    private static void moveCard(@NonNull View card, float x, float rotation, long duration,
                                 @Nullable Runnable onEnd) {
        card.animate().translationX(x).rotation(rotation).setDuration(duration)
                .setInterpolator(new OvershootInterpolator(1.2f)).withEndAction(onEnd).start();
    }
}
