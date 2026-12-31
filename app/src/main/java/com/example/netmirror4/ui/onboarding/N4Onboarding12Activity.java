package com.example.netmirror4.ui.onboarding;

import android.annotation.SuppressLint;
import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

import com.example.netmirror4.R;
import com.example.netmirror4.ui.base.N4BaseActivity;
import com.example.netmirror4.ui.country.N4SelectCountryActivity;

/**
 * Onboarding screen 12 of 16: drag movie ideas right (yes) or left (no), or use the thumbs. The
 * cards start over after the last one. Two card views take turns being on top.
 */
public class N4Onboarding12Activity extends N4BaseActivity {

    /** Same order as R.array.n4_welcome_swipe_ideas. */
    private static final int[] N4_ICONS = {
            R.drawable.n4_ic_welcome_rocket,
            R.drawable.n4_ic_welcome_question,
            R.drawable.n4_ic_welcome_heart,
            R.drawable.n4_ic_welcome_moon,
            R.drawable.n4_ic_welcome_bolt,
            R.drawable.n4_ic_welcome_smile,
            R.drawable.n4_ic_welcome_mountain,
    };

    private static final float N4_MAX_TILT = 16f;
    private static final float N4_BACK_SCALE = 0.92f;
    /** Share of the page width a card must be dragged to count as an answer. */
    private static final float N4_ANSWER_SHARE = 0.25f;
    private static final long N4_FLY_MS = 260L;

    /** Static, so going back and forward keeps the count. */
    private static int n4SwipedCount;
    private static int n4LikedCount;

    private View n4Page;
    private View n4Front;
    private View n4Back;
    private TextView n4Liked;
    private boolean n4Flying;
    private float n4DownX;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.n4_activity_onboarding12);
        applySystemBarPadding(findViewById(R.id.n4_onboarding_root));
        findViewById(R.id.n4_onboarding_button).setOnClickListener(v -> openNext());
        n4Page = findViewById(R.id.n4_onboarding_page);
        n4Front = findViewById(R.id.n4_swipe_card_front);
        n4Back = findViewById(R.id.n4_swipe_card_back);
        n4Liked = findViewById(R.id.n4_swipe_liked);
        n4Front.setClipToOutline(true);
        n4Back.setClipToOutline(true);
        findViewById(R.id.n4_swipe_button_yes).setOnClickListener(v -> answer(true));
        findViewById(R.id.n4_swipe_button_no).setOnClickListener(v -> answer(false));

        bind(n4Front, n4SwipedCount);
        prepareCards();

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
        startActivity(new Intent(this, N4SelectCountryActivity.class),
                ActivityOptions.makeCustomAnimation(this,
                        android.R.anim.fade_in, android.R.anim.fade_out).toBundle());
    }

    /** Front card takes touches; the next idea waits behind it, a little smaller. */
    @SuppressLint("ClickableViewAccessibility") // The thumb buttons do the same without dragging.
    private void prepareCards() {
        n4Front.setOnTouchListener((card, event) -> onDrag(event));
        n4Back.setOnTouchListener(null);
        bind(n4Back, n4SwipedCount + 1);
        place(n4Back, 0f);
        place(n4Front, 0f);
        n4Front.setScaleX(1f);
        n4Front.setScaleY(1f);
        n4Liked.setText(getString(R.string.n4_welcome_swipe_liked, n4LikedCount));
    }

    private void bind(@NonNull View card, int position) {
        String[] ideas = getResources().getStringArray(R.array.n4_welcome_swipe_ideas);
        int index = position % N4_ICONS.length;
        card.setContentDescription(ideas[index]);
        ((TextView) card.findViewById(R.id.n4_swipe_name)).setText(ideas[index]);
        ((ImageView) card.findViewById(R.id.n4_swipe_icon)).setImageResource(N4_ICONS[index]);
    }

    private boolean onDrag(@NonNull MotionEvent event) {
        if (n4Flying) {
            return true;
        }
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                n4Front.animate().cancel();
                // Raw position: the card itself moves under the finger.
                n4DownX = event.getRawX() - n4Front.getTranslationX();
                return true;
            case MotionEvent.ACTION_MOVE:
                place(n4Front, event.getRawX() - n4DownX);
                return true;
            case MotionEvent.ACTION_UP:
                float moved = n4Front.getTranslationX();
                if (Math.abs(moved) > pageWidth() * N4_ANSWER_SHARE) {
                    answer(moved > 0f);
                } else {
                    slideFront(0f, null);
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                slideFront(0f, null);
                return true;
            default:
                return true;
        }
    }

    /** Moves a card sideways; tilt, YES / NO labels and the card behind follow along. */
    private void place(@NonNull View card, float x) {
        float share = Math.max(-1f, Math.min(1f, x / (pageWidth() * N4_ANSWER_SHARE)));
        card.setTranslationX(x);
        card.setRotation(x / pageWidth() * N4_MAX_TILT);
        card.findViewById(R.id.n4_swipe_yes).setAlpha(Math.max(0f, share));
        card.findViewById(R.id.n4_swipe_no).setAlpha(Math.max(0f, -share));
        float scale = N4_BACK_SCALE + (1f - N4_BACK_SCALE) * Math.abs(share);
        n4Back.setScaleX(scale);
        n4Back.setScaleY(scale);
    }

    private void answer(boolean yes) {
        if (n4Flying) {
            return;
        }
        n4Flying = true;
        slideFront(pageWidth() * (yes ? 1.3f : -1.3f), () -> {
            if (isDestroyed()) {
                return;
            }
            n4SwipedCount++;
            if (yes) {
                n4LikedCount++;
            }
            n4Back.bringToFront();
            View next = n4Back;
            n4Back = n4Front;
            n4Front = next;
            prepareCards();
            n4Flying = false;
        });
    }

    private void slideFront(float x, @Nullable Runnable onEnd) {
        View card = n4Front;
        card.animate().translationX(x).setDuration(N4_FLY_MS)
                .setInterpolator(new FastOutSlowInInterpolator())
                .setUpdateListener(animation -> place(card, card.getTranslationX()))
                .withEndAction(onEnd).start();
    }

    private float pageWidth() {
        return Math.max(1f, n4Page.getWidth());
    }
}
