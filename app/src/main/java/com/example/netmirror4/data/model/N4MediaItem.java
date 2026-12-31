package com.example.netmirror4.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/** A movie or TV show as shown on a poster card. */
public final class N4MediaItem {

    private final int n4TmdbId;
    private final boolean n4TvShow;
    private final String n4Title;
    @Nullable
    private final String n4PosterPath;
    @Nullable
    private final Integer n4Score;
    @Nullable
    private final Integer n4Year;

    public N4MediaItem(int tmdbId,
                     boolean tvShow,
                     @NonNull String title,
                     @Nullable String posterPath,
                     @Nullable Integer score) {
        this(tmdbId, tvShow, title, posterPath, score, null);
    }

    public N4MediaItem(int tmdbId,
                     boolean tvShow,
                     @NonNull String title,
                     @Nullable String posterPath,
                     @Nullable Integer score,
                     @Nullable Integer year) {
        this.n4TmdbId = tmdbId;
        this.n4TvShow = tvShow;
        this.n4Title = title;
        this.n4PosterPath = posterPath;
        this.n4Score = score;
        this.n4Year = year;
    }

    /** Key for a title without building an item ("movie:603", "tv:1399"). */
    @NonNull
    public static String keyOf(boolean tvShow, int tmdbId) {
        return (tvShow ? "tv:" : "movie:") + tmdbId;
    }

    /** Unique across movies and shows ("movie:603", "tv:1399"); TMDB ids alone are not. */
    @NonNull
    public String getKey() {
        return keyOf(n4TvShow, n4TmdbId);
    }

    public int getTmdbId() {
        return n4TmdbId;
    }

    /** True for TV shows (they get a small "TV" tag on the poster). */
    public boolean isTvShow() {
        return n4TvShow;
    }

    @NonNull
    public String getTitle() {
        return n4Title;
    }

    /** TMDB poster path ("/abc.jpg"); turn it into a URL with N4TmdbImages. Null if none. */
    @Nullable
    public String getPosterPath() {
        return n4PosterPath;
    }

    /** Score out of 100 (from TMDB user ratings), or null when nobody has rated it yet. */
    @Nullable
    public Integer getScore() {
        return n4Score;
    }

    /** Release year (first air year for shows), or null when unknown. */
    @Nullable
    public Integer getYear() {
        return n4Year;
    }
}
