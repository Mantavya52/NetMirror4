package com.example.netmirror4.data.model;

import androidx.annotation.StringRes;

import com.example.netmirror4.R;

/** Orders offered by the "Sort By" panel. */
public enum N4SortOption {
    DEFAULT(R.string.n4_sort_default),
    MOST_POPULAR(R.string.n4_sort_most_popular),
    NEWEST(R.string.n4_sort_newest),
    ALPHABETICAL(R.string.n4_sort_alphabetical),
    BEST_SCORE(R.string.n4_sort_best_score);

    @StringRes
    private final int n4LabelRes;

    N4SortOption(@StringRes int labelRes) {
        this.n4LabelRes = labelRes;
    }

    @StringRes
    public int getLabelRes() {
        return n4LabelRes;
    }
}
