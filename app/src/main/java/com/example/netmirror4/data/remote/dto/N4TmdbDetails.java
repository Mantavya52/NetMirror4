package com.example.netmirror4.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

/**
 * Full details of a movie or TV show, with the parts asked for in append_to_response:
 * credits, watch providers, videos, recommendations and the age rating
 * (release_dates for movies, content_ratings for TV).
 */
public final class N4TmdbDetails {

    @SerializedName("id")
    private int n4Id;
    @SerializedName("title")
    private String n4Title;
    @SerializedName("name")
    private String n4Name;
    @SerializedName("overview")
    private String n4Overview;
    @SerializedName("poster_path")
    private String n4PosterPath;
    @SerializedName("backdrop_path")
    private String n4BackdropPath;
    @SerializedName("release_date")
    private String n4ReleaseDate;
    @SerializedName("first_air_date")
    private String n4FirstAirDate;
    /** Minutes (movies). */
    @SerializedName("runtime")
    private Integer n4Runtime;
    /** Typical episode lengths in minutes (TV). */
    @SerializedName("episode_run_time")
    private List<Integer> n4EpisodeRunTime;
    @SerializedName("number_of_seasons")
    private Integer n4NumberOfSeasons;
    @SerializedName("vote_average")
    private double n4VoteAverage;
    @SerializedName("vote_count")
    private int n4VoteCount;
    @SerializedName("popularity")
    private double n4Popularity;
    @SerializedName("genres")
    private List<N4Genre> n4Genres;
    @SerializedName("seasons")
    private List<N4Season> n4Seasons;
    @SerializedName("last_episode_to_air")
    private N4Episode n4LastEpisodeToAir;
    @SerializedName("next_episode_to_air")
    private N4Episode n4NextEpisodeToAir;
    /** Creators of a TV show; TMDB leaves them out of the crew list. */
    @SerializedName("created_by")
    private List<N4CrewMember> n4CreatedBy;
    @SerializedName("credits")
    private N4Credits n4Credits;
    @SerializedName("watch/providers")
    private N4TmdbWatchProviders n4WatchProviders;
    @SerializedName("videos")
    private N4Videos n4Videos;
    @SerializedName("recommendations")
    private N4TmdbPage<N4TmdbMedia> n4Recommendations;
    @SerializedName("release_dates")
    private N4ReleaseDates n4ReleaseDates;
    @SerializedName("content_ratings")
    private N4ContentRatings n4ContentRatings;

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
    public String getOverview() {
        return n4Overview;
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
    public String getReleaseDate() {
        return n4ReleaseDate;
    }

    @Nullable
    public String getFirstAirDate() {
        return n4FirstAirDate;
    }

    @Nullable
    public Integer getRuntime() {
        return n4Runtime;
    }

    @NonNull
    public List<Integer> getEpisodeRunTime() {
        return orEmpty(n4EpisodeRunTime);
    }

    @Nullable
    public Integer getNumberOfSeasons() {
        return n4NumberOfSeasons;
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

    @NonNull
    public List<N4Genre> getGenres() {
        return orEmpty(n4Genres);
    }

    @NonNull
    public List<N4Season> getSeasons() {
        return orEmpty(n4Seasons);
    }

    @Nullable
    public N4Episode getLastEpisodeToAir() {
        return n4LastEpisodeToAir;
    }

    @Nullable
    public N4Episode getNextEpisodeToAir() {
        return n4NextEpisodeToAir;
    }

    @NonNull
    public List<N4CastMember> getCast() {
        return n4Credits != null ? orEmpty(n4Credits.n4Cast) : Collections.emptyList();
    }

    @NonNull
    public List<N4CrewMember> getCreators() {
        return orEmpty(n4CreatedBy);
    }

    @NonNull
    public List<N4CrewMember> getCrew() {
        return n4Credits != null ? orEmpty(n4Credits.n4Crew) : Collections.emptyList();
    }

    @Nullable
    public N4TmdbWatchProviders getWatchProviders() {
        return n4WatchProviders;
    }

    @NonNull
    public List<N4Video> getVideos() {
        return n4Videos != null ? orEmpty(n4Videos.n4Results) : Collections.emptyList();
    }

    @NonNull
    public List<N4TmdbMedia> getRecommendations() {
        return n4Recommendations != null ? n4Recommendations.getResults() : Collections.emptyList();
    }

    /** Age rating for {@code region} ("PG-13", "TV-MA"), or null when TMDB has none. */
    @Nullable
    public String getCertification(@NonNull String region) {
        if (n4ReleaseDates != null) {
            for (N4ReleaseCountry country : orEmpty(n4ReleaseDates.n4Results)) {
                if (region.equals(country.n4Region)) {
                    for (N4ReleaseDate date : orEmpty(country.n4Dates)) {
                        if (date.n4Certification != null && !date.n4Certification.isEmpty()) {
                            return date.n4Certification;
                        }
                    }
                }
            }
        }
        if (n4ContentRatings != null) {
            for (N4ContentRating rating : orEmpty(n4ContentRatings.n4Results)) {
                if (region.equals(rating.n4Region) && rating.n4Rating != null
                        && !rating.n4Rating.isEmpty()) {
                    return rating.n4Rating;
                }
            }
        }
        return null;
    }

    private static <T> List<T> orEmpty(@Nullable List<T> list) {
        return list != null ? list : Collections.<T>emptyList();
    }

    public static final class N4Genre {
        @SerializedName("id")
        private int n4Id;
        @SerializedName("name")
        private String n4Name;

        public int getId() {
            return n4Id;
        }

        @Nullable
        public String getName() {
            return n4Name;
        }
    }

    public static final class N4Season {
        @SerializedName("season_number")
        private int n4SeasonNumber;
        @SerializedName("name")
        private String n4Name;
        @SerializedName("episode_count")
        private int n4EpisodeCount;
        @SerializedName("air_date")
        private String n4AirDate;

        public int getSeasonNumber() {
            return n4SeasonNumber;
        }

        @Nullable
        public String getName() {
            return n4Name;
        }

        public int getEpisodeCount() {
            return n4EpisodeCount;
        }

        @Nullable
        public String getAirDate() {
            return n4AirDate;
        }
    }

    public static final class N4Episode {
        @SerializedName("season_number")
        private int n4SeasonNumber;
        @SerializedName("episode_number")
        private int n4EpisodeNumber;
        @SerializedName("name")
        private String n4Name;
        @SerializedName("air_date")
        private String n4AirDate;
        @SerializedName("overview")
        private String n4Overview;
        @SerializedName("still_path")
        private String n4StillPath;
        @SerializedName("runtime")
        private Integer n4Runtime;

        public int getSeasonNumber() {
            return n4SeasonNumber;
        }

        public int getEpisodeNumber() {
            return n4EpisodeNumber;
        }

        @Nullable
        public String getName() {
            return n4Name;
        }

        @Nullable
        public String getAirDate() {
            return n4AirDate;
        }

        @Nullable
        public String getOverview() {
            return n4Overview;
        }

        @Nullable
        public String getStillPath() {
            return n4StillPath;
        }

        @Nullable
        public Integer getRuntime() {
            return n4Runtime;
        }
    }

    public static final class N4CastMember {
        @SerializedName("id")
        private int n4Id;
        @SerializedName("name")
        private String n4Name;
        @SerializedName("character")
        private String n4Character;
        @SerializedName("profile_path")
        private String n4ProfilePath;

        public int getId() {
            return n4Id;
        }

        @Nullable
        public String getName() {
            return n4Name;
        }

        @Nullable
        public String getCharacter() {
            return n4Character;
        }

        @Nullable
        public String getProfilePath() {
            return n4ProfilePath;
        }
    }

    public static final class N4CrewMember {
        @SerializedName("id")
        private int n4Id;
        @SerializedName("name")
        private String n4Name;
        @SerializedName("job")
        private String n4Job;
        @SerializedName("profile_path")
        private String n4ProfilePath;

        public int getId() {
            return n4Id;
        }

        @Nullable
        public String getName() {
            return n4Name;
        }

        @Nullable
        public String getJob() {
            return n4Job;
        }

        @Nullable
        public String getProfilePath() {
            return n4ProfilePath;
        }
    }

    public static final class N4Video {
        @SerializedName("key")
        private String n4Key;
        @SerializedName("site")
        private String n4Site;
        @SerializedName("type")
        private String n4Type;
        @SerializedName("official")
        private boolean n4Official;

        @Nullable
        public String getKey() {
            return n4Key;
        }

        @Nullable
        public String getSite() {
            return n4Site;
        }

        @Nullable
        public String getType() {
            return n4Type;
        }

        public boolean isOfficial() {
            return n4Official;
        }
    }

    private static final class N4Credits {
        @SerializedName("cast")
        List<N4CastMember> n4Cast;
        @SerializedName("crew")
        List<N4CrewMember> n4Crew;
    }

    private static final class N4Videos {
        @SerializedName("results")
        List<N4Video> n4Results;
    }

    private static final class N4ReleaseDates {
        @SerializedName("results")
        List<N4ReleaseCountry> n4Results;
    }

    private static final class N4ReleaseCountry {
        @SerializedName("iso_3166_1")
        String n4Region;
        @SerializedName("release_dates")
        List<N4ReleaseDate> n4Dates;
    }

    private static final class N4ReleaseDate {
        @SerializedName("certification")
        String n4Certification;
    }

    private static final class N4ContentRatings {
        @SerializedName("results")
        List<N4ContentRating> n4Results;
    }

    private static final class N4ContentRating {
        @SerializedName("iso_3166_1")
        String n4Region;
        @SerializedName("rating")
        String n4Rating;
    }
}
