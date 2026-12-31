package com.example.netmirror4.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

/** An actor's or director's page. */
public final class N4PersonDetails {

    public final int n4Id;
    public final String n4Name;
    @Nullable
    public final String n4ProfilePath;
    @Nullable
    public final String n4Department;
    @Nullable
    public final String n4Birthday;
    @Nullable
    public final String n4Deathday;
    @Nullable
    public final String n4PlaceOfBirth;
    @Nullable
    public final String n4Biography;
    /** Their most widely rated work, movies and shows mixed. */
    public final List<N4MediaItem> n4KnownFor;
    public final List<N4MediaItem> n4Movies;
    public final List<N4MediaItem> n4Shows;

    public N4PersonDetails(int id, @NonNull String name, @Nullable String profilePath,
                         @Nullable String department, @Nullable String birthday,
                         @Nullable String deathday, @Nullable String placeOfBirth,
                         @Nullable String biography, @NonNull List<N4MediaItem> knownFor,
                         @NonNull List<N4MediaItem> movies, @NonNull List<N4MediaItem> shows) {
        this.n4Id = id;
        this.n4Name = name;
        this.n4ProfilePath = profilePath;
        this.n4Department = department;
        this.n4Birthday = birthday;
        this.n4Deathday = deathday;
        this.n4PlaceOfBirth = placeOfBirth;
        this.n4Biography = biography;
        this.n4KnownFor = knownFor;
        this.n4Movies = movies;
        this.n4Shows = shows;
    }
}
