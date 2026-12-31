package com.example.netmirror4.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

/** An entry of TMDB's popular people list. */
public final class N4TmdbPerson {

    @SerializedName("id")
    private int n4Id;

    @SerializedName("name")
    private String n4Name;

    @SerializedName("profile_path")
    private String n4ProfilePath;

    /** "Acting", "Directing", "Writing", ... */
    @SerializedName("known_for_department")
    private String n4KnownForDepartment;

    @SerializedName("known_for")
    private List<N4TmdbMedia> n4KnownFor;

    public int getId() {
        return n4Id;
    }

    @Nullable
    public String getName() {
        return n4Name;
    }

    @Nullable
    public String getProfilePath() {
        return n4ProfilePath;
    }

    @Nullable
    public String getKnownForDepartment() {
        return n4KnownForDepartment;
    }

    @NonNull
    public List<N4TmdbMedia> getKnownFor() {
        return n4KnownFor != null ? n4KnownFor : Collections.emptyList();
    }
}
