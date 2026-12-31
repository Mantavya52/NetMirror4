package com.example.netmirror4.data.model;

import androidx.annotation.NonNull;

import java.io.Serializable;
import java.time.LocalDate;

/** Ranges picked in the "Filters" panel: NetMirror4 Score (0-100) and release year. */
public final class N4FilterState implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int N4_MIN_SCORE = 0;
    public static final int N4_MAX_SCORE = 100;
    public static final int N4_MIN_YEAR = 1900;

    private final int n4MinScore;
    private final int n4MaxScore;
    private final int n4MinYear;
    private final int n4MaxYear;

    public N4FilterState(int minScore, int maxScore, int minYear, int maxYear) {
        this.n4MinScore = minScore;
        this.n4MaxScore = maxScore;
        this.n4MinYear = minYear;
        this.n4MaxYear = maxYear;
    }

    /** No filtering: the full score and year ranges. */
    @NonNull
    public static N4FilterState any() {
        return new N4FilterState(N4_MIN_SCORE, N4_MAX_SCORE, N4_MIN_YEAR, maxYearLimit());
    }

    /** Next year, so announced titles can be included. */
    public static int maxYearLimit() {
        return LocalDate.now().getYear() + 1;
    }

    public int getMinScore() {
        return n4MinScore;
    }

    public int getMaxScore() {
        return n4MaxScore;
    }

    public int getMinYear() {
        return n4MinYear;
    }

    public int getMaxYear() {
        return n4MaxYear;
    }

    public boolean filtersScore() {
        return n4MinScore > N4_MIN_SCORE || n4MaxScore < N4_MAX_SCORE;
    }

    public boolean filtersYear() {
        return n4MinYear > N4_MIN_YEAR || n4MaxYear < maxYearLimit();
    }

    /** True when a title with this score and year passes (unknown values pass). */
    public boolean accepts(Integer score, Integer year) {
        if (filtersScore() && score != null && (score < n4MinScore || score > n4MaxScore)) {
            return false;
        }
        return !filtersYear() || year == null || (year >= n4MinYear && year <= n4MaxYear);
    }
}
