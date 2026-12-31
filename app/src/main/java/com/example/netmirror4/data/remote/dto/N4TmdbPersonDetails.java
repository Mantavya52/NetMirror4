package com.example.netmirror4.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

/** A person's profile with their movie and TV credits (person/{id}?append_to_response=combined_credits). */
public final class N4TmdbPersonDetails {

    @SerializedName("id")
    private int n4Id;
    @SerializedName("name")
    private String n4Name;
    @SerializedName("biography")
    private String n4Biography;
    @SerializedName("birthday")
    private String n4Birthday;
    @SerializedName("deathday")
    private String n4Deathday;
    @SerializedName("place_of_birth")
    private String n4PlaceOfBirth;
    @SerializedName("profile_path")
    private String n4ProfilePath;
    @SerializedName("known_for_department")
    private String n4KnownForDepartment;
    @SerializedName("combined_credits")
    private N4Credits n4CombinedCredits;

    public int getId() {
        return n4Id;
    }

    @Nullable
    public String getName() {
        return n4Name;
    }

    @Nullable
    public String getBiography() {
        return n4Biography;
    }

    @Nullable
    public String getBirthday() {
        return n4Birthday;
    }

    @Nullable
    public String getDeathday() {
        return n4Deathday;
    }

    @Nullable
    public String getPlaceOfBirth() {
        return n4PlaceOfBirth;
    }

    @Nullable
    public String getProfilePath() {
        return n4ProfilePath;
    }

    @Nullable
    public String getKnownForDepartment() {
        return n4KnownForDepartment;
    }

    /** Roles they played; each item's media_type says movie or tv. */
    @NonNull
    public List<N4TmdbMedia> getCast() {
        return n4CombinedCredits != null && n4CombinedCredits.n4Cast != null
                ? n4CombinedCredits.n4Cast : Collections.emptyList();
    }

    /** Jobs behind the camera; each item's media_type says movie or tv. */
    @NonNull
    public List<N4TmdbMedia> getCrew() {
        return n4CombinedCredits != null && n4CombinedCredits.n4Crew != null
                ? n4CombinedCredits.n4Crew : Collections.emptyList();
    }

    private static final class N4Credits {
        @SerializedName("cast")
        List<N4TmdbMedia> n4Cast;
        @SerializedName("crew")
        List<N4TmdbMedia> n4Crew;
    }
}
