package com.example.netmirror4.ui.common;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.netmirror4.data.model.N4MediaItem;

/** Passes a title between screens as plain extras (N4MediaItem itself isn't parcelable). */
public final class N4ItemExtras {

    private static final String N4_ID = "n4_item_id";
    private static final String N4_TV = "n4_item_tv";
    private static final String N4_TITLE = "n4_item_title";
    private static final String N4_POSTER = "n4_item_poster";
    private static final String N4_SCORE = "n4_item_score";
    private static final String N4_YEAR = "n4_item_year";

    private N4ItemExtras() {
    }

    public static void put(@NonNull Intent intent, @NonNull N4MediaItem item) {
        intent.putExtra(N4_ID, item.getTmdbId());
        intent.putExtra(N4_TV, item.isTvShow());
        intent.putExtra(N4_TITLE, item.getTitle());
        intent.putExtra(N4_POSTER, item.getPosterPath());
        if (item.getScore() != null) {
            intent.putExtra(N4_SCORE, (int) item.getScore());
        }
        if (item.getYear() != null) {
            intent.putExtra(N4_YEAR, (int) item.getYear());
        }
    }

    /** The title in {@code extras}, or null when there is none. */
    @Nullable
    public static N4MediaItem get(@Nullable Bundle extras) {
        if (extras == null || !extras.containsKey(N4_ID)) {
            return null;
        }
        String title = extras.getString(N4_TITLE);
        return new N4MediaItem(extras.getInt(N4_ID), extras.getBoolean(N4_TV),
                title == null ? "" : title, extras.getString(N4_POSTER),
                extras.containsKey(N4_SCORE) ? extras.getInt(N4_SCORE) : null,
                extras.containsKey(N4_YEAR) ? extras.getInt(N4_YEAR) : null);
    }
}
