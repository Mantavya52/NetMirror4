package com.example.netmirror4.data.remote.dto;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

/** One season of a TV show with its episodes (tv/{id}/season/{n}). */
public final class N4TmdbSeason {

    @SerializedName("season_number")
    private int n4SeasonNumber;

    @SerializedName("episodes")
    private List<N4TmdbDetails.N4Episode> n4Episodes;

    public int getSeasonNumber() {
        return n4SeasonNumber;
    }

    @NonNull
    public List<N4TmdbDetails.N4Episode> getEpisodes() {
        return n4Episodes != null ? n4Episodes : Collections.emptyList();
    }
}
