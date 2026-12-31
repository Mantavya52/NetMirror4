package com.example.netmirror4.data.remote;

import androidx.annotation.Nullable;

/**
 * Builds image URLs on TMDB's image CDN. Images don't need the API key, so they are loaded
 * straight from the CDN, not through the Worker. Picks the smallest size that still covers
 * the view, so phones don't download tablet-sized posters.
 */
public final class N4TmdbImages {

    private static final String N4_BASE_URL = "https://image.tmdb.org/t/p/";
    private static final int[] N4_POSTER_WIDTHS = {92, 154, 185, 342, 500, 780};
    private static final int[] N4_PROFILE_WIDTHS = {45, 185};
    private static final int[] N4_BACKDROP_WIDTHS = {300, 780, 1280};
    private static final int[] N4_STILL_WIDTHS = {92, 185, 300};
    /** Largest profile size is given by height, not width. */
    private static final String N4_PROFILE_LARGE = "h632";

    private N4TmdbImages() {
    }

    /** Poster URL for a view {@code widthPx} wide, or null when TMDB has no poster. */
    @Nullable
    public static String poster(@Nullable String path, int widthPx) {
        return url(path, sizeFor(N4_POSTER_WIDTHS, widthPx, "original"));
    }

    /** Profile photo URL for a view {@code widthPx} wide, or null when TMDB has no photo. */
    @Nullable
    public static String profile(@Nullable String path, int widthPx) {
        return url(path, sizeFor(N4_PROFILE_WIDTHS, widthPx, N4_PROFILE_LARGE));
    }

    /** Wide backdrop image URL for a view {@code widthPx} wide, or null when TMDB has none. */
    @Nullable
    public static String backdrop(@Nullable String path, int widthPx) {
        return url(path, sizeFor(N4_BACKDROP_WIDTHS, widthPx, "original"));
    }

    /** Episode still URL for a view {@code widthPx} wide, or null when TMDB has none. */
    @Nullable
    public static String still(@Nullable String path, int widthPx) {
        return url(path, sizeFor(N4_STILL_WIDTHS, widthPx, "original"));
    }

    private static String sizeFor(int[] widths, int widthPx, String larger) {
        for (int width : widths) {
            if (width >= widthPx) {
                return "w" + width;
            }
        }
        return larger;
    }

    @Nullable
    private static String url(@Nullable String path, String size) {
        if (path == null || path.isEmpty()) {
            return null;
        }
        return N4_BASE_URL + size + (path.startsWith("/") ? path : "/" + path);
    }
}
