package com.example.netmirror4.ui.common;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4BrowseQuery;
import com.example.netmirror4.data.model.N4FilterState;
import com.google.android.material.slider.RangeSlider;

import java.util.Arrays;
import java.util.List;

/**
 * "Filters" panel ({@code layout_filter_panel}): TMDB Rating and Release Year ranges, plus an
 * optional Movies & TV / Movies / TV choice. Changes apply only when "Set" is tapped.
 */
public final class N4FilterPanelController {

    public interface N4Listener {
        /** @param scope the picked type, or null when the panel has no type choice */
        void onFiltersSet(@NonNull N4FilterState filters, @Nullable N4BrowseQuery.N4Scope scope);

        void onFilterPanelShown(boolean shown);
    }

    private final View n4Panel;
    private final N4Listener n4Listener;
    private final RangeSlider n4Score;
    private final RangeSlider n4Year;
    private final TextView n4ScoreValue;
    private final TextView n4YearValue;
    private final boolean n4WithType;
    private final TextView[] n4TypeOptions = new TextView[3];
    private static final N4BrowseQuery.N4Scope[] N4_TYPES = {
            N4BrowseQuery.N4Scope.BOTH, N4BrowseQuery.N4Scope.MOVIES, N4BrowseQuery.N4Scope.TV};
    private N4BrowseQuery.N4Scope n4Scope = N4BrowseQuery.N4Scope.BOTH;

    public N4FilterPanelController(@NonNull View panel, boolean withType,
                                 @NonNull N4Listener listener) {
        this.n4Panel = panel;
        this.n4Listener = listener;
        this.n4WithType = withType;
        n4Score = panel.findViewById(R.id.n4_filter_score_slider);
        n4Year = panel.findViewById(R.id.n4_filter_year_slider);
        n4ScoreValue = panel.findViewById(R.id.n4_filter_score_value);
        n4YearValue = panel.findViewById(R.id.n4_filter_year_value);

        n4Score.setValueFrom(N4FilterState.N4_MIN_SCORE);
        n4Score.setValueTo(N4FilterState.N4_MAX_SCORE);
        n4Year.setValueFrom(N4FilterState.N4_MIN_YEAR);
        n4Year.setValueTo(N4FilterState.maxYearLimit());
        n4Score.addOnChangeListener((slider, value, fromUser) -> showRating(n4ScoreValue, slider));
        n4Year.addOnChangeListener((slider, value, fromUser) -> showRange(n4YearValue, slider));

        View typeGroup = panel.findViewById(R.id.n4_filter_type_group);
        typeGroup.setVisibility(withType ? View.VISIBLE : View.GONE);
        n4TypeOptions[0] = panel.findViewById(R.id.n4_filter_type_all);
        n4TypeOptions[1] = panel.findViewById(R.id.n4_filter_type_movies);
        n4TypeOptions[2] = panel.findViewById(R.id.n4_filter_type_tv);
        for (int i = 0; i < n4TypeOptions.length; i++) {
            N4BrowseQuery.N4Scope option = N4_TYPES[i];
            n4TypeOptions[i].setOnClickListener(v -> selectType(option));
        }

        panel.findViewById(R.id.n4_filter_close).setOnClickListener(v -> show(false));
        panel.findViewById(R.id.n4_filter_set).setOnClickListener(v -> {
            listener.onFiltersSet(current(), withType ? n4Scope : null);
            show(false);
        });
        bind(N4FilterState.any(), N4BrowseQuery.N4Scope.BOTH);
    }

    /** Puts the sliders (and type) back to the applied values, e.g. when reopening. */
    public void bind(@NonNull N4FilterState filters, @Nullable N4BrowseQuery.N4Scope type) {
        n4Score.setValues(Arrays.asList((float) filters.getMinScore(), (float) filters.getMaxScore()));
        n4Year.setValues(Arrays.asList((float) filters.getMinYear(), (float) filters.getMaxYear()));
        showRating(n4ScoreValue, n4Score);
        showRange(n4YearValue, n4Year);
        selectType(type == null ? N4BrowseQuery.N4Scope.BOTH : type);
    }

    private void selectType(N4BrowseQuery.N4Scope type) {
        n4Scope = type;
        for (int i = 0; i < n4TypeOptions.length; i++) {
            n4TypeOptions[i].setSelected(N4_TYPES[i] == type);
        }
    }

    @NonNull
    private N4FilterState current() {
        List<Float> s = n4Score.getValues();
        List<Float> y = n4Year.getValues();
        return new N4FilterState(Math.round(s.get(0)), Math.round(s.get(1)),
                Math.round(y.get(0)), Math.round(y.get(1)));
    }

    private static void showRange(TextView label, RangeSlider slider) {
        List<Float> values = slider.getValues();
        label.setText(label.getContext().getString(R.string.n4_filter_range,
                Math.round(values.get(0)), Math.round(values.get(1))));
    }

    /** The slider runs 0–100 (the score); it is shown as the TMDB rating, 0.0–10.0. */
    private static void showRating(TextView label, RangeSlider slider) {
        List<Float> values = slider.getValues();
        label.setText(label.getContext().getString(R.string.n4_filter_rating_range,
                N4Ratings.of(Math.round(values.get(0))), N4Ratings.of(Math.round(values.get(1)))));
    }

    public boolean isShown() {
        return n4Panel.getVisibility() == View.VISIBLE;
    }

    public void show(boolean shown) {
        if (shown == isShown()) {
            return;
        }
        n4Panel.setVisibility(shown ? View.VISIBLE : View.GONE);
        if (shown) {
            n4Panel.setAlpha(0f);
            n4Panel.animate().alpha(1f).setDuration(N4ViewAnimations.N4_DURATION_SHORT).start();
        }
        n4Listener.onFilterPanelShown(shown);
    }
}
