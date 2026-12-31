package com.example.netmirror4.data.model;

import androidx.annotation.StringRes;

import com.example.netmirror4.R;

/**
 * The poster rows on Discover. N4DiscoverRepository maps each one to a TMDB query
 * (trending, discover by genre, ...).
 */
public enum N4DiscoverRail {
    POPULAR_MOVIES(R.string.n4_rail_popular_movies),
    NEW_TV_SHOWS(R.string.n4_rail_new_tv_shows),
    TRENDING_TV_SHOWS(R.string.n4_rail_trending_tv_shows),
    NEW_MOVIES(R.string.n4_rail_new_movies),
    POPULAR_TV_SHOWS(R.string.n4_rail_popular_tv_shows),
    TRENDING_MOVIES(R.string.n4_rail_trending_movies),
    OSCAR_NOMINEES(R.string.n4_rail_oscar_nominees),
    DRAMA(R.string.n4_rail_drama),
    COMEDY(R.string.n4_rail_comedy);

    @StringRes
    private final int n4TitleRes;

    N4DiscoverRail(@StringRes int titleRes) {
        this.n4TitleRes = titleRes;
    }

    @StringRes
    public int getTitleRes() {
        return n4TitleRes;
    }
}
