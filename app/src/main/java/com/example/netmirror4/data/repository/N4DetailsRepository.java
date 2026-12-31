package com.example.netmirror4.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.netmirror4.data.model.N4CreditPerson;
import com.example.netmirror4.data.model.N4EpisodeInfo;
import com.example.netmirror4.data.model.N4FilterState;
import com.example.netmirror4.data.model.N4Genre;
import com.example.netmirror4.data.model.N4MediaDetails;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.model.N4SeasonSummary;
import com.example.netmirror4.data.model.N4SortOption;
import com.example.netmirror4.data.model.N4StreamingService;
import com.example.netmirror4.data.remote.N4RetrofitClient;
import com.example.netmirror4.data.remote.N4TmdbApiService;
import com.example.netmirror4.data.remote.N4TmdbMapper;
import com.example.netmirror4.data.remote.dto.N4TmdbDetails;
import com.example.netmirror4.data.remote.dto.N4TmdbSeason;
import com.example.netmirror4.data.remote.dto.N4TmdbWatchProviders;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A title's details, its seasons' episodes, and "more like this" rows. */
public final class N4DetailsRepository {

    private static final int N4_MAX_CAST = 20;
    private static final int N4_ROW_SIZE = 20;
    private static final String N4_YOUTUBE = "YouTube";

    private static N4DetailsRepository n4Instance;

    private final N4TmdbApiService n4Api;
    private final N4BrowseRepository n4Browse;

    private N4DetailsRepository() {
        n4Api = N4RetrofitClient.getApiService();
        n4Browse = N4BrowseRepository.getInstance();
    }

    @NonNull
    public static synchronized N4DetailsRepository getInstance() {
        if (n4Instance == null) {
            n4Instance = new N4DetailsRepository();
        }
        return n4Instance;
    }

    public void loadDetails(boolean tv, int tmdbId, @NonNull String region,
                            @NonNull List<N4StreamingService> picked,
                            @NonNull N4LoadCallback<N4MediaDetails> callback) {
        N4TmdbTasks.run(() -> fetchDetails(tv, tmdbId, region, picked), callback);
    }

    /** Other popular titles of the same genre, without the title itself. */
    public void loadMoreOfGenre(boolean tv, int genreId, int excludeId, @NonNull String region,
                                @NonNull N4LoadCallback<List<N4MediaItem>> callback) {
        N4TmdbTasks.run(() -> {
            List<N4MediaItem> items = n4Browse.fetchPage(N4TmdbQueries.moreOfGenre(tv, genreId, region),
                    N4SortOption.DEFAULT, N4FilterState.any(), 1).n4Items;
            List<N4MediaItem> list = new ArrayList<>();
            for (N4MediaItem item : items) {
                if (item.getTmdbId() != excludeId && list.size() < N4_ROW_SIZE) {
                    list.add(item);
                }
            }
            return list;
        }, callback);
    }

    public void loadSeason(int tvId, int seasonNumber,
                           @NonNull N4LoadCallback<List<N4EpisodeInfo>> callback) {
        N4TmdbTasks.run(() -> fetchSeason(tvId, seasonNumber), callback);
    }

    @NonNull
    List<N4EpisodeInfo> fetchSeason(int tvId, int seasonNumber) throws IOException {
        N4TmdbSeason season = N4TmdbTasks.execute(n4Api.season(tvId, seasonNumber));
        List<N4EpisodeInfo> episodes = new ArrayList<>();
        for (N4TmdbDetails.N4Episode episode : season.getEpisodes()) {
            N4EpisodeInfo info = N4TmdbMapper.toEpisode(episode);
            if (info != null) {
                episodes.add(info);
            }
        }
        return episodes;
    }

    @NonNull
    N4MediaDetails fetchDetails(boolean tv, int tmdbId, @NonNull String region,
                              @NonNull List<N4StreamingService> picked) throws IOException {
        N4TmdbDetails details = N4TmdbTasks.execute(n4Api.details(
                tv ? N4TmdbApiService.N4_TV : N4TmdbApiService.N4_MOVIE, tmdbId,
                tv ? N4TmdbApiService.N4_TV_EXTRAS : N4TmdbApiService.N4_MOVIE_EXTRAS));

        String title = tv ? N4TmdbMapper.firstNonEmpty(details.getName(), details.getTitle())
                : N4TmdbMapper.firstNonEmpty(details.getTitle(), details.getName());
        Integer year = N4TmdbMapper.year(tv ? details.getFirstAirDate() : details.getReleaseDate());
        N4MediaItem item = new N4MediaItem(details.getId(), tv, title != null ? title : "",
                details.getPosterPath(),
                N4TmdbMapper.score(details.getVoteAverage(), details.getVoteCount()), year);

        List<N4Genre> genres = new ArrayList<>();
        for (N4TmdbDetails.N4Genre genre : details.getGenres()) {
            if (genre.getName() != null) {
                genres.add(new N4Genre(genre.getId(), genre.getName()));
            }
        }

        N4TmdbWatchProviders providers = details.getWatchProviders();
        N4TmdbWatchProviders.N4Region offers = providers != null ? providers.getRegion(region) : null;

        List<N4SeasonSummary> seasons = new ArrayList<>();
        for (N4TmdbDetails.N4Season season : details.getSeasons()) {
            if (season.getSeasonNumber() > 0 && season.getEpisodeCount() > 0) {
                seasons.add(new N4SeasonSummary(season.getSeasonNumber(), season.getName(),
                        season.getEpisodeCount(), N4TmdbMapper.year(season.getAirDate())));
            }
        }

        return new N4MediaDetails(item, emptyToNull(details.getOverview()),
                details.getBackdropPath(), details.getCertification(region),
                Collections.unmodifiableList(genres), runtime(details, tv),
                tv ? details.getNumberOfSeasons() : null, details.getVoteCount(),
                details.getPopularity(),
                Collections.unmodifiableList(N4WatchOptions.build(offers, picked, true)),
                offers != null ? offers.getLink() : null, trailerKey(details),
                Collections.unmodifiableList(credits(details)),
                Collections.unmodifiableList(
                        N4TmdbMapper.toItems(details.getRecommendations(), tv, N4_ROW_SIZE)),
                Collections.unmodifiableList(seasons),
                N4TmdbMapper.toEpisode(details.getLastEpisodeToAir()),
                N4TmdbMapper.toEpisode(details.getNextEpisodeToAir()));
    }

    @Nullable
    private static Integer runtime(N4TmdbDetails details, boolean tv) {
        if (!tv) {
            Integer runtime = details.getRuntime();
            return runtime != null && runtime > 0 ? runtime : null;
        }
        for (Integer minutes : details.getEpisodeRunTime()) {
            if (minutes != null && minutes > 0) {
                return minutes;
            }
        }
        N4TmdbDetails.N4Episode last = details.getLastEpisodeToAir();
        return last != null && last.getRuntime() != null && last.getRuntime() > 0
                ? last.getRuntime() : null;
    }

    /** An official YouTube trailer, else any YouTube trailer, else a teaser. */
    @Nullable
    private static String trailerKey(N4TmdbDetails details) {
        String anyTrailer = null;
        String teaser = null;
        for (N4TmdbDetails.N4Video video : details.getVideos()) {
            if (!N4_YOUTUBE.equals(video.getSite()) || video.getKey() == null) {
                continue;
            }
            if ("Trailer".equals(video.getType())) {
                if (video.isOfficial()) {
                    return video.getKey();
                }
                if (anyTrailer == null) {
                    anyTrailer = video.getKey();
                }
            } else if ("Teaser".equals(video.getType()) && teaser == null) {
                teaser = video.getKey();
            }
        }
        return anyTrailer != null ? anyTrailer : teaser;
    }

    /** Creators, directors and writers first (jobs joined, each person once), then the cast. */
    private static List<N4CreditPerson> credits(N4TmdbDetails details) {
        Map<Integer, List<String>> jobs = new LinkedHashMap<>();
        Map<Integer, N4TmdbDetails.N4CrewMember> crew = new LinkedHashMap<>();
        for (N4TmdbDetails.N4CrewMember member : details.getCreators()) {
            if (member.getName() != null) {
                addJob(jobs, crew, member, "Creator");
            }
        }
        for (N4TmdbDetails.N4CrewMember member : details.getCrew()) {
            String job = member.getJob();
            if (member.getName() == null
                    || !("Director".equals(job) || "Screenplay".equals(job)
                    || "Writer".equals(job) || "Creator".equals(job))) {
                continue;
            }
            addJob(jobs, crew, member, job);
        }
        List<N4CreditPerson> people = new ArrayList<>();
        for (N4TmdbDetails.N4CrewMember member : crew.values()) {
            people.add(new N4CreditPerson(member.getId(), member.getName(), member.getProfilePath(),
                    android.text.TextUtils.join(", ", jobs.get(member.getId()))));
        }
        int cast = 0;
        for (N4TmdbDetails.N4CastMember member : details.getCast()) {
            if (member.getName() == null || cast >= N4_MAX_CAST) {
                continue;
            }
            people.add(new N4CreditPerson(member.getId(), member.getName(), member.getProfilePath(),
                    emptyToNull(member.getCharacter())));
            cast++;
        }
        return people;
    }

    private static void addJob(Map<Integer, List<String>> jobs,
                               Map<Integer, N4TmdbDetails.N4CrewMember> crew,
                               N4TmdbDetails.N4CrewMember member, String job) {
        List<String> list = jobs.get(member.getId());
        if (list == null) {
            list = new ArrayList<>();
            jobs.put(member.getId(), list);
            crew.put(member.getId(), member);
        }
        if (!list.contains(job)) {
            list.add(job);
        }
    }

    @Nullable
    private static String emptyToNull(@Nullable String text) {
        return text == null || text.trim().isEmpty() ? null : text.trim();
    }
}
