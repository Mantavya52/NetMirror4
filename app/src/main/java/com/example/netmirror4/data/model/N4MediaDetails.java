package com.example.netmirror4.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

/** Everything the title details screen shows, already mapped from TMDB. */
public final class N4MediaDetails {

    /** Title, poster, score and year, as on a poster card. */
    public final N4MediaItem n4Item;
    @Nullable
    public final String n4Overview;
    @Nullable
    public final String n4BackdropPath;
    /** Age rating in the user's country ("PG", "TV-14"). */
    @Nullable
    public final String n4Certification;
    public final List<N4Genre> n4Genres;
    /** Movie length, or a typical episode length for shows. */
    @Nullable
    public final Integer n4RuntimeMinutes;
    @Nullable
    public final Integer n4SeasonCount;
    public final int n4VoteCount;
    public final double n4Popularity;
    /** Where to watch in the user's country, best options first. */
    public final List<N4WatchOption> n4WatchOptions;
    /** TMDB page with every option and its link; opened when a service app can't be. */
    @Nullable
    public final String n4WatchLink;
    /** YouTube video id of the trailer. */
    @Nullable
    public final String n4TrailerKey;
    /** Directors and writers first, then the cast in billing order. */
    public final List<N4CreditPerson> n4Credits;
    public final List<N4MediaItem> n4Recommendations;
    public final List<N4SeasonSummary> n4Seasons;
    @Nullable
    public final N4EpisodeInfo n4LastEpisode;
    @Nullable
    public final N4EpisodeInfo n4NextEpisode;

    public N4MediaDetails(@NonNull N4MediaItem item, @Nullable String overview,
                        @Nullable String backdropPath, @Nullable String certification,
                        @NonNull List<N4Genre> genres, @Nullable Integer runtimeMinutes,
                        @Nullable Integer seasonCount, int voteCount, double popularity,
                        @NonNull List<N4WatchOption> watchOptions, @Nullable String watchLink,
                        @Nullable String trailerKey, @NonNull List<N4CreditPerson> credits,
                        @NonNull List<N4MediaItem> recommendations,
                        @NonNull List<N4SeasonSummary> seasons, @Nullable N4EpisodeInfo lastEpisode,
                        @Nullable N4EpisodeInfo nextEpisode) {
        this.n4Item = item;
        this.n4Overview = overview;
        this.n4BackdropPath = backdropPath;
        this.n4Certification = certification;
        this.n4Genres = genres;
        this.n4RuntimeMinutes = runtimeMinutes;
        this.n4SeasonCount = seasonCount;
        this.n4VoteCount = voteCount;
        this.n4Popularity = popularity;
        this.n4WatchOptions = watchOptions;
        this.n4WatchLink = watchLink;
        this.n4TrailerKey = trailerKey;
        this.n4Credits = credits;
        this.n4Recommendations = recommendations;
        this.n4Seasons = seasons;
        this.n4LastEpisode = lastEpisode;
        this.n4NextEpisode = nextEpisode;
    }
}
