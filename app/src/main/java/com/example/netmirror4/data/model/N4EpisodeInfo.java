package com.example.netmirror4.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** One TV episode. */
public final class N4EpisodeInfo {

    public final int n4Season;
    public final int n4Number;
    @Nullable
    public final String n4Name;
    /** "2024-05-31", or null when not announced. */
    @Nullable
    public final String n4AirDate;
    @Nullable
    public final String n4StillPath;
    @Nullable
    public final String n4Overview;

    public N4EpisodeInfo(int season, int number, @Nullable String name, @Nullable String airDate,
                       @Nullable String stillPath, @Nullable String overview) {
        this.n4Season = season;
        this.n4Number = number;
        this.n4Name = name;
        this.n4AirDate = airDate;
        this.n4StillPath = stillPath;
        this.n4Overview = overview;
    }

    /** Key stored in the library's watched set ("2:5" = season 2, episode 5). */
    @NonNull
    public String getKey() {
        return keyOf(n4Season, n4Number);
    }

    @NonNull
    public static String keyOf(int season, int number) {
        return season + ":" + number;
    }

    @Nullable
    public LocalDate getAirLocalDate() {
        return parseDate(n4AirDate);
    }

    /** True once the air date has passed (unknown dates count as not aired). */
    public boolean hasAired() {
        LocalDate date = getAirLocalDate();
        return date != null && !date.isAfter(LocalDate.now());
    }

    @Nullable
    public static LocalDate parseDate(@Nullable String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
