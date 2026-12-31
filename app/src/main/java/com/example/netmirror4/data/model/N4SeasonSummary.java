package com.example.netmirror4.data.model;

import androidx.annotation.Nullable;

/** A TV season as listed on the show's details. */
public final class N4SeasonSummary {

    public final int n4Number;
    @Nullable
    public final String n4Name;
    public final int n4EpisodeCount;
    @Nullable
    public final Integer n4Year;

    public N4SeasonSummary(int number, @Nullable String name, int episodeCount,
                         @Nullable Integer year) {
        this.n4Number = number;
        this.n4Name = name;
        this.n4EpisodeCount = episodeCount;
        this.n4Year = year;
    }
}
