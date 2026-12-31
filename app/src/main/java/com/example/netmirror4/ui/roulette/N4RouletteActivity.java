package com.example.netmirror4.ui.roulette;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4BrowseQuery;
import com.example.netmirror4.data.model.N4FilterState;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.remote.N4TmdbImages;
import com.example.netmirror4.ui.base.N4NavActivity;
import com.example.netmirror4.ui.common.N4FilterPanelController;
import com.example.netmirror4.ui.common.N4Images;
import com.example.netmirror4.ui.common.N4Navigator;
import com.example.netmirror4.ui.common.N4Ratings;
import com.example.netmirror4.ui.common.N4ToolbarController;
import com.example.netmirror4.ui.common.N4ViewAnimations;

import java.util.ArrayList;
import java.util.List;

/**
 * Roulette: pick filters, tap Spin, and the wheel spins until a random title on the user's
 * services comes back; then its poster card shows. "Spin Again" picks another.
 */
public class N4RouletteActivity extends N4NavActivity {

    /** One full turn while waiting; the last turn slows down onto the result. */
    private static final long N4_TURN_MS = 700L;
    private static final long N4_LAST_TURN_MS = 1400L;

    private N4RouletteViewModel n4ViewModel;
    private ImageView n4Wheel;
    private View n4Result;
    private TextView n4Message;
    private TextView n4Spin;
    private View n4FiltersButton;
    private N4FilterPanelController n4FilterPanel;
    private boolean n4Turning;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.n4_activity_roulette);
        applySystemBarPadding(findViewById(R.id.n4_roulette_root));
        setUpBottomNav(findViewById(R.id.n4_roulette_bottom_nav));
        new N4ToolbarController(findViewById(R.id.n4_roulette_toolbar))
                .setTitle(R.string.n4_roulette_title)
                .setNavigation(R.drawable.n4_ic_back, R.string.n4_action_back, v -> finish());

        n4ViewModel = new ViewModelProvider(this).get(N4RouletteViewModel.class);
        n4Wheel = findViewById(R.id.n4_roulette_wheel);
        n4Result = findViewById(R.id.n4_roulette_result);
        n4Message = findViewById(R.id.n4_roulette_message);
        n4Spin = findViewById(R.id.n4_roulette_spin);
        n4FiltersButton = findViewById(R.id.n4_roulette_filters);

        n4FilterPanel = new N4FilterPanelController(findViewById(R.id.n4_roulette_filter_panel), true,
                new N4FilterPanelController.N4Listener() {
                    @Override
                    public void onFiltersSet(@NonNull N4FilterState filters,
                                             @Nullable N4BrowseQuery.N4Scope scope) {
                        n4ViewModel.setFilters(filters,
                                scope != null ? scope : N4BrowseQuery.N4Scope.BOTH);
                    }

                    @Override
                    public void onFilterPanelShown(boolean shown) {
                        n4FiltersButton.setVisibility(shown ? View.GONE : View.VISIBLE);
                        if (shown) {
                            n4FilterPanel.bind(n4ViewModel.getFilters(), n4ViewModel.getScope());
                        }
                    }
                });
        n4FiltersButton.setOnClickListener(v -> n4FilterPanel.show(true));
        n4Spin.setOnClickListener(v -> {
            n4FilterPanel.show(false);
            n4ViewModel.spin();
        });

        n4ViewModel.getState().observe(this, this::render);
    }

    @Override
    protected void onDestroy() {
        // Leaving mid-spin: without this the wheel would keep starting new turns.
        n4Turning = false;
        n4Wheel.animate().setListener(null).cancel();
        super.onDestroy();
    }

    private void render(@NonNull N4RouletteViewModel.N4State state) {
        n4Spin.setEnabled(state.n4Phase != N4RouletteViewModel.N4Phase.SPINNING);
        n4Spin.setText(state.n4Phase == N4RouletteViewModel.N4Phase.RESULT
                ? R.string.n4_roulette_spin_again : R.string.n4_roulette_spin);
        switch (state.n4Phase) {
            case SPINNING:
                n4Result.setVisibility(View.GONE);
                n4Message.setVisibility(View.GONE);
                n4Wheel.setVisibility(View.VISIBLE);
                startTurning();
                break;
            case RESULT:
                stopTurning(() -> showResult(state.n4Pick));
                break;
            case NONE:
            case FAILED:
                stopTurning(() -> {
                    n4Message.setText(state.n4Phase == N4RouletteViewModel.N4Phase.NONE
                            ? R.string.n4_roulette_none : R.string.n4_error_load);
                    n4Message.setVisibility(View.VISIBLE);
                });
                break;
            case IDLE:
            default:
                break;
        }
    }

    /** Spins the wheel one turn at a time until the result arrives. */
    private void startTurning() {
        if (n4Turning) {
            return;
        }
        n4Turning = true;
        turnOnce();
    }

    private void turnOnce() {
        n4Wheel.animate()
                .rotationBy(360f)
                .setDuration(N4_TURN_MS)
                .setInterpolator(new LinearInterpolator())
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        if (n4Turning) {
                            turnOnce();
                        }
                    }
                })
                .start();
    }

    /** A last, slowing turn, then {@code then}. Runs {@code then} at once if not spinning. */
    private void stopTurning(@NonNull Runnable then) {
        if (!n4Turning) {
            then.run();
            return;
        }
        n4Turning = false;
        n4Wheel.animate().cancel();
        n4Wheel.animate()
                .rotationBy(360f + 180f)
                .setDuration(N4_LAST_TURN_MS)
                .setInterpolator(new DecelerateInterpolator(2f))
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        then.run();
                    }
                })
                .start();
    }

    private void showResult(@Nullable N4MediaItem pick) {
        if (pick == null) {
            return;
        }
        ImageView poster = findViewById(R.id.n4_roulette_poster);
        poster.setClipToOutline(true);
        N4Images.load(poster, N4TmdbImages.poster(pick.getPosterPath(),
                getResources().getDimensionPixelSize(R.dimen.n4_roulette_result_poster_width)));
        ((TextView) findViewById(R.id.n4_roulette_title)).setText(pick.getTitle());
        List<String> meta = new ArrayList<>();
        meta.add(getString(pick.isTvShow() ? R.string.n4_filter_type_tv : R.string.n4_filter_type_movies));
        if (pick.getYear() != null) {
            meta.add(String.valueOf(pick.getYear()));
        }
        String rating = N4Ratings.of(pick.getScore());
        if (rating != null) {
            meta.add(getString(R.string.n4_rating_meta, rating));
        }
        ((TextView) findViewById(R.id.n4_roulette_meta)).setText(String.join(" · ", meta));
        View.OnClickListener open = v -> N4Navigator.details(this, pick);
        poster.setOnClickListener(open);
        findViewById(R.id.n4_roulette_view).setOnClickListener(open);
        n4Wheel.setVisibility(View.INVISIBLE);
        N4ViewAnimations.fadeIn(n4Result);
    }
}
