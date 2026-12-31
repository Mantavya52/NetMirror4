package com.example.netmirror4.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * What the user saved about one title (stored on the phone as JSON).
 * Only N4LibraryRepository changes entries, and it always changes a copy, so entries handed
 * to screens never change under them.
 */
public final class N4LibraryEntry {

    private String n4Key;
    private int n4TmdbId;
    private boolean n4Tv;
    private String n4Title;
    private String n4PosterPath;
    private Integer n4Score;
    private Integer n4Year;

    /** Movie marked "To See". */
    private boolean n4ToSee;
    /** TV show being tracked. */
    private boolean n4Tracked;
    private boolean n4Seen;
    /** 1-5 stars, 0 = not rated. */
    private int n4Rating;
    private long n4AddedAt;
    /** Watched episodes as "season:episode" keys. */
    private Set<String> n4WatchedEpisodes;

    // Bookkeeping for the daily notification check.
    /** Last episode the user was told about ("season:episode"). */
    private String n4NotifiedEpisode;
    /** Whether a To See movie was on the user's services at the last check (null = never checked). */
    private Boolean n4AvailableOnServices;

    /** Gson needs a no-argument constructor. */
    @SuppressWarnings("unused")
    private N4LibraryEntry() {
    }

    public N4LibraryEntry(@NonNull N4MediaItem item, long now) {
        n4Key = item.getKey();
        n4TmdbId = item.getTmdbId();
        n4Tv = item.isTvShow();
        n4AddedAt = now;
        updateFrom(item);
    }

    @NonNull
    public N4LibraryEntry copy() {
        N4LibraryEntry copy = new N4LibraryEntry();
        copy.n4Key = n4Key;
        copy.n4TmdbId = n4TmdbId;
        copy.n4Tv = n4Tv;
        copy.n4Title = n4Title;
        copy.n4PosterPath = n4PosterPath;
        copy.n4Score = n4Score;
        copy.n4Year = n4Year;
        copy.n4ToSee = n4ToSee;
        copy.n4Tracked = n4Tracked;
        copy.n4Seen = n4Seen;
        copy.n4Rating = n4Rating;
        copy.n4AddedAt = n4AddedAt;
        copy.n4WatchedEpisodes = n4WatchedEpisodes != null ? new HashSet<>(n4WatchedEpisodes) : null;
        copy.n4NotifiedEpisode = n4NotifiedEpisode;
        copy.n4AvailableOnServices = n4AvailableOnServices;
        return copy;
    }

    /** Refreshes the stored title, poster, score and year (keeps them if the item lacks them). */
    public void updateFrom(@NonNull N4MediaItem item) {
        n4Title = item.getTitle();
        if (item.getPosterPath() != null) {
            n4PosterPath = item.getPosterPath();
        }
        if (item.getScore() != null) {
            n4Score = item.getScore();
        }
        if (item.getYear() != null) {
            n4Year = item.getYear();
        }
    }

    /** The title as a poster card. */
    @NonNull
    public N4MediaItem toMediaItem() {
        return new N4MediaItem(n4TmdbId, n4Tv, n4Title != null ? n4Title : "", n4PosterPath, n4Score, n4Year);
    }

    /** True when nothing is saved any more, so the entry can be dropped. */
    public boolean isEmpty() {
        return !n4ToSee && !n4Tracked && !n4Seen && n4Rating == 0
                && (n4WatchedEpisodes == null || n4WatchedEpisodes.isEmpty());
    }

    @NonNull
    public String getKey() {
        return n4Key;
    }

    public int getTmdbId() {
        return n4TmdbId;
    }

    public boolean isTv() {
        return n4Tv;
    }

    @NonNull
    public String getTitle() {
        return n4Title != null ? n4Title : "";
    }

    @Nullable
    public Integer getScore() {
        return n4Score;
    }

    @Nullable
    public Integer getYear() {
        return n4Year;
    }

    public boolean isToSee() {
        return n4ToSee;
    }

    public void setToSee(boolean toSee) {
        this.n4ToSee = toSee;
    }

    public boolean isTracked() {
        return n4Tracked;
    }

    public void setTracked(boolean tracked) {
        this.n4Tracked = tracked;
    }

    public boolean isSeen() {
        return n4Seen;
    }

    public void setSeen(boolean seen) {
        this.n4Seen = seen;
    }

    public int getRating() {
        return n4Rating;
    }

    public void setRating(int rating) {
        this.n4Rating = rating;
    }

    public long getAddedAt() {
        return n4AddedAt;
    }

    public void setAddedAt(long addedAt) {
        this.n4AddedAt = addedAt;
    }

    @NonNull
    public Set<String> getWatchedEpisodes() {
        return n4WatchedEpisodes != null
                ? Collections.unmodifiableSet(n4WatchedEpisodes) : Collections.emptySet();
    }

    public boolean isEpisodeWatched(int season, int episode) {
        return n4WatchedEpisodes != null
                && n4WatchedEpisodes.contains(N4EpisodeInfo.keyOf(season, episode));
    }

    /** How many episodes of a season are marked seen. */
    public int getWatchedCount(int season) {
        int count = 0;
        for (String episodeKey : getWatchedEpisodes()) {
            if (episodeKey.startsWith(season + ":")) {
                count++;
            }
        }
        return count;
    }

    public void setEpisodeWatched(int season, int episode, boolean watched) {
        if (n4WatchedEpisodes == null) {
            n4WatchedEpisodes = new HashSet<>();
        }
        String episodeKey = N4EpisodeInfo.keyOf(season, episode);
        if (watched) {
            n4WatchedEpisodes.add(episodeKey);
        } else {
            n4WatchedEpisodes.remove(episodeKey);
        }
    }

    @Nullable
    public String getNotifiedEpisode() {
        return n4NotifiedEpisode;
    }

    public void setNotifiedEpisode(@Nullable String notifiedEpisode) {
        this.n4NotifiedEpisode = notifiedEpisode;
    }

    @Nullable
    public Boolean getAvailableOnServices() {
        return n4AvailableOnServices;
    }

    public void setAvailableOnServices(@Nullable Boolean availableOnServices) {
        this.n4AvailableOnServices = availableOnServices;
    }
}
