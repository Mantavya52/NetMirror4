package com.example.netmirror4.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/** An actor, director or other crew member. */
public final class N4Person {

    private final int n4TmdbId;
    private final String n4Name;
    @Nullable
    private final String n4ProfilePath;

    public N4Person(int tmdbId, @NonNull String name, @Nullable String profilePath) {
        this.n4TmdbId = tmdbId;
        this.n4Name = name;
        this.n4ProfilePath = profilePath;
    }

    public int getTmdbId() {
        return n4TmdbId;
    }

    @NonNull
    public String getName() {
        return n4Name;
    }

    /** TMDB profile photo path; turn it into a URL with N4TmdbImages. Null shows initials. */
    @Nullable
    public String getProfilePath() {
        return n4ProfilePath;
    }
}
