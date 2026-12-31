package com.example.netmirror4.ui.common;

import androidx.annotation.Nullable;

import java.util.Locale;

/** TMDB user rating out of 10 ("7.8"), from a title's 0–100 score. */
public final class N4Ratings {

    private N4Ratings() {
    }

    /** "7.8" for a score of 78, or null when TMDB has no rating. */
    @Nullable
    public static String of(@Nullable Integer score) {
        return score == null ? null : String.format(Locale.getDefault(), "%.1f", score / 10.0);
    }
}
