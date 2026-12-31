package com.example.netmirror4.ui.onboarding;

import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.netmirror4.R;
import com.example.netmirror4.ui.base.N4BaseActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Onboarding screen 6 of 16: genres. */
public class N4Onboarding6Activity extends N4BaseActivity {

    /** Same order as R.array.n4_welcome_genres. */
    private static final int[] N4_ICONS = {
            R.drawable.n4_ic_welcome_fire,
            R.drawable.n4_ic_welcome_smile,
            R.drawable.n4_ic_welcome_mask,
            R.drawable.n4_ic_welcome_bolt,
            R.drawable.n4_ic_welcome_moon,
            R.drawable.n4_ic_welcome_rocket,
            R.drawable.n4_ic_welcome_sparkle,
            R.drawable.n4_ic_welcome_heart,
            R.drawable.n4_ic_welcome_gavel,
            R.drawable.n4_ic_welcome_question,
            R.drawable.n4_ic_welcome_mountain,
            R.drawable.n4_ic_welcome_play,
            R.drawable.n4_ic_welcome_book,
            R.drawable.n4_ic_welcome_family,
    };
    private static final int N4_MIN_PICKS = 2;
    /** Static, so going back and forward keeps the answers. */
    private static final Set<Integer> N4_PICKED = new HashSet<>(Arrays.asList(0, 1));

    private final List<View> n4Options = new ArrayList<>();
    private TextView n4Button;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.n4_activity_onboarding6);
        applySystemBarPadding(findViewById(R.id.n4_onboarding_root));
        n4Button = findViewById(R.id.n4_onboarding_button);
        n4Button.setOnClickListener(v -> openNext());
        showOptions();
        showPicked();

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
        startActivity(new Intent(this, N4Onboarding7Activity.class),
                ActivityOptions.makeCustomAnimation(this,
                        R.anim.n4_slide_in_end, R.anim.n4_slide_out_start).toBundle());
    }

    private void showOptions() {
        String[] titles = getResources().getStringArray(R.array.n4_welcome_genres);
        int gap = getResources().getDimensionPixelSize(R.dimen.n4_welcome_gap);
        GridLayout grid = findViewById(R.id.n4_welcome_options);
        for (int i = 0; i < titles.length; i++) {
            View option = getLayoutInflater().inflate(R.layout.n4_item_onboarding_genre, grid, false);
            ((TextView) option.findViewById(R.id.n4_welcome_option_title)).setText(titles[i]);
            ImageView icon = option.findViewById(R.id.n4_welcome_option_icon);
            icon.setImageResource(N4_ICONS[i]);
            int index = i;
            option.setOnClickListener(v -> {
                if (!N4_PICKED.remove(index)) {
                    N4_PICKED.add(index);
                }
                showPicked();
                bounce(v);
            });
            // Two equal columns with a gap between them.
            GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                    GridLayout.spec(i / 2, GridLayout.FILL),
                    GridLayout.spec(i % 2, GridLayout.FILL, 1f));
            params.width = 0;
            params.height = GridLayout.LayoutParams.WRAP_CONTENT;
            params.setGravity(Gravity.FILL);
            params.setMarginStart(i % 2 == 0 ? 0 : gap / 2);
            params.setMarginEnd(i % 2 == 0 ? gap / 2 : 0);
            params.bottomMargin = gap;
            grid.addView(option, params);
            n4Options.add(option);
        }
    }

    /** Highlights the answers; the button works once there are enough. */
    private void showPicked() {
        for (int i = 0; i < n4Options.size(); i++) {
            n4Options.get(i).setSelected(N4_PICKED.contains(i));
        }
        int missing = N4_MIN_PICKS - N4_PICKED.size();
        n4Button.setEnabled(missing <= 0);
        if (missing > 0) {
            n4Button.setText(getResources().getQuantityString(
                    R.plurals.n4_welcome_pick_more, missing, missing));
        } else {
            n4Button.setText(R.string.n4_welcome_continue);
        }
    }

    private static void bounce(@NonNull View view) {
        view.animate().cancel();
        view.setScaleX(0.94f);
        view.setScaleY(0.94f);
        view.animate().scaleX(1f).scaleY(1f).setDuration(260L)
                .setInterpolator(new OvershootInterpolator(3f)).start();
    }
}
