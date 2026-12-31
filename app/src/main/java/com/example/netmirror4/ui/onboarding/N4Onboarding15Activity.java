package com.example.netmirror4.ui.onboarding;

import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.netmirror4.R;
import com.example.netmirror4.ui.base.N4BaseActivity;

/** Onboarding screen 15 of 16: track shows. */
public class N4Onboarding15Activity extends N4BaseActivity {

    /** Same order as R.array.n4_intro_track_points. */
    private static final int[] N4_ICONS = {
            R.drawable.n4_ic_welcome_tv,
            R.drawable.n4_ic_welcome_calendar,
            R.drawable.n4_ic_welcome_play,
    };
    private static final long N4_CLOSE_MS = 180L;
    private static final long N4_OPEN_MS = 500L;

    private View n4Left;
    private View n4Right;
    private View n4Main;

    private float n4SwipeSlop;
    private float n4DownX;
    private float n4DownY;
    /** The finger went up or down first, so this touch scrolls the page. */
    private boolean n4Scrolling;
    private boolean n4Swiping;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.n4_activity_onboarding15);
        applySystemBarPadding(findViewById(R.id.n4_onboarding_root));
        findViewById(R.id.n4_onboarding_button).setOnClickListener(v -> openNext());
        n4Left = findViewById(R.id.n4_discover_card_left);
        n4Right = findViewById(R.id.n4_discover_card_right);
        n4Main = findViewById(R.id.n4_discover_card_main);
        findViewById(R.id.n4_discover_art).setOnClickListener(v -> shuffleCards());
        showPoints();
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
        startActivity(new Intent(this, N4Onboarding16Activity.class),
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
        String[] texts = getResources().getStringArray(R.array.n4_intro_track_points);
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
