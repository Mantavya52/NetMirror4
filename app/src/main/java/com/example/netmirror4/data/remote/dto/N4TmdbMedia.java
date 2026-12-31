package com.example.netmirror4.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

/**
 * A movie or TV show as TMDB returns it in lists, search results and a person's credits.
 * Movies use {@code title} / {@code release_date}, TV shows use {@code name} / {@code first_air_date}.
 */
public final class N4TmdbMedia {

    @SerializedName("id")
    private int n4Id;

    @SerializedName("title")
    private String n4Title;

    @SerializedName("name")
    private String n4Name;

    /** "movie", "tv" or "person"; only set by mixed endpoints (trending/all, search/multi, credits). */
    @SerializedName("media_type")
    private String n4MediaType;

    @SerializedName("poster_path")
    private String n4PosterPath;

    @SerializedName("backdrop_path")
    private String n4BackdropPath;

    @SerializedName("overview")
    private String n4Overview;

    @SerializedName("release_date")
    private String n4ReleaseDate;

    @SerializedName("first_air_date")
    private String n4FirstAirDate;

    @SerializedName("genre_ids")
    private List<Integer> n4GenreIds;

    @SerializedName("vote_average")
    private double n4VoteAverage;

    @SerializedName("vote_count")
    private int n4VoteCount;

    @SerializedName("popularity")
    private double n4Popularity;

    /** Role in a person's cast credits. */
    @SerializedName("character")
    private String n4Character;

    /** Job in a person's crew credits ("Director", ...). */
    @SerializedName("job")
    private String n4Job;

    public int getId() {
        return n4Id;
    }

    @Nullable
    public String getTitle() {
        return n4Title;
    }

    @Nullable
    public String getName() {
        return n4Name;
    }

    @Nullable
    public String getMediaType() {
        return n4MediaType;
    }

    @Nullable
    public String getPosterPath() {
        return n4PosterPath;
    }

    @Nullable
    public String getBackdropPath() {
        return n4BackdropPath;
    }

    @Nullable
    public String getOverview() {
        return n4Overview;
    }

    @Nullable
    public String getReleaseDate() {
        return n4ReleaseDate;
    }

    @Nullable
    public String getFirstAirDate() {
        return n4FirstAirDate;
    }

    @NonNull
    public List<Integer> getGenreIds() {
        return n4GenreIds != null ? n4GenreIds : Collections.emptyList();
    }

    public double getVoteAverage() {
        return n4VoteAverage;
    }

    public int getVoteCount() {
        return n4VoteCount;
    }

    public double getPopularity() {
        return n4Popularity;
    }

    @Nullable
    public String getCharacter() {
        return n4Character;
    }

    @Nullable
    public String getJob() {
        return n4Job;
    }
}
