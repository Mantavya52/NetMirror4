package com.example.netmirror4.ui.onboarding;

import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.animation.OvershootInterpolator;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.netmirror4.R;
import com.example.netmirror4.ui.base.N4BaseActivity;

import java.util.ArrayList;
import java.util.List;

/** Onboarding screen 14 of 16: search. */
public class N4Onboarding14Activity extends N4BaseActivity {

    /** Same order as R.array.n4_intro_ways. */
    private static final int[] N4_ICONS = {
            R.drawable.n4_ic_welcome_tv,
            R.drawable.n4_ic_welcome_sparkle,
            R.drawable.n4_ic_welcome_play,
            R.drawable.n4_ic_welcome_heart,
    };
    /** Static, so going back and forward keeps the answer. */
    private static int n4Picked;

    private final List<View> n4Options = new ArrayList<>();

    private float n4SwipeSlop;
    private float n4DownX;
    private float n4DownY;
    /** The finger went up or down first, so this touch scrolls the page. */
    private boolean n4Scrolling;
    private boolean n4Swiping;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.n4_activity_onboarding14);
        applySystemBarPadding(findViewById(R.id.n4_onboarding_root));
        findViewById(R.id.n4_onboarding_button).setOnClickListener(v -> openNext());
        showOptions();
        showPicked();
        n4SwipeSlop = ViewConfiguration.get(this).getScaledPagingTouchSlop();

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
        startActivity(new Intent(this, N4Onboarding15Activity.class),
                ActivityOptions.makeCustomAnimation(this,
                        R.anim.n4_slide_in_end, R.anim.n4_slide_out_start).toBundle());
    }

    private void showOptions() {
        String[] titles = getResources().getStringArray(R.array.n4_intro_ways);
        int gap = getResources().getDimensionPixelSize(R.dimen.n4_welcome_gap);
        GridLayout grid = findViewById(R.id.n4_welcome_options);
        for (int i = 0; i < titles.length; i++) {
            View option = getLayoutInflater().inflate(R.layout.n4_item_onboarding_card, grid, false);
            ((TextView) option.findViewById(R.id.n4_welcome_option_title)).setText(titles[i]);
            ImageView icon = option.findViewById(R.id.n4_welcome_option_icon);
            icon.setImageResource(N4_ICONS[i]);
            int index = i;
            option.setOnClickListener(v -> {
                n4Picked = index;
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

    private void showPicked() {
        for (int i = 0; i < n4Options.size(); i++) {
            n4Options.get(i).setSelected(i == n4Picked);
        }
    }

    private static void bounce(@NonNull View view) {
        view.animate().cancel();
        view.setScaleX(0.94f);
        view.setScaleY(0.94f);
        view.animate().scaleX(1f).scaleY(1f).setDuration(260L)
                .setInterpolator(new OvershootInterpolator(3f)).start();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        float dx = event.getX() - n4DownX;
        float dy = event.getY() - n4DownY;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                n4DownX = event.getX();
                n4DownY = event.getY();
                n4Scrolling = false;
                n4Swiping = false;
                break;
            case MotionEvent.ACTION_MOVE:
                if (!n4Swiping && !n4Scrolling) {
                    if (Math.abs(dx) > n4SwipeSlop && Math.abs(dx) > Math.abs(dy)) {
                        n4Swiping = true;
                        // Whatever is under the finger must not count this as a tap.
                        MotionEvent cancel = MotionEvent.obtain(event);
                        cancel.setAction(MotionEvent.ACTION_CANCEL);
                        super.dispatchTouchEvent(cancel);
                        cancel.recycle();
                    } else if (Math.abs(dy) > n4SwipeSlop) {
                        n4Scrolling = true;
                    }
                }
                break;
            case MotionEvent.ACTION_UP:
                if (n4Swiping) {
                    onSwiped(dx);
                }
                break;
            default:
                break;
        }
        return n4Swiping || super.dispatchTouchEvent(event);
    }

    /** Swiping sideways turns the page. */
    private void onSwiped(float dx) {
        View root = findViewById(R.id.n4_onboarding_root);
        if (Math.abs(dx) < root.getWidth() * 0.2f) {
            return;
        }
        boolean rtl = root.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        boolean forward = rtl ? dx > 0 : dx < 0;
        if (forward) {
            openNext();
        } else {
            finish();
        }
    }
}
