package com.example.netmirror4.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.netmirror4.data.model.N4EpisodeCard;
import com.example.netmirror4.data.model.N4EpisodeInfo;
import com.example.netmirror4.data.model.N4LibraryEntry;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.model.N4StreamingService;
import com.example.netmirror4.data.remote.N4RetrofitClient;
import com.example.netmirror4.data.remote.N4TmdbApiService;
import com.example.netmirror4.data.remote.N4TmdbMapper;
import com.example.netmirror4.data.remote.dto.N4TmdbDetails;
import com.example.netmirror4.data.remote.dto.N4TmdbWatchProviders;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import retrofit2.Call;

/**
 * Watch Next: for every tracked show, the next episode the user hasn't seen
 * ("Continue Watching") and the next one still to air ("Coming Soon").
 */
public final class N4WatchNextRepository {

    /** Only the parts Watch Next needs; cached separately from the full details. */
    private static final String N4_EXTRAS = "watch/providers";

    private static N4WatchNextRepository n4Instance;

    private final N4TmdbApiService n4Api;
    private final N4DetailsRepository n4Details;

    /** The two Watch Next lists. */
    public static final class N4Episodes {
        public final List<N4EpisodeCard> n4ContinueWatching;
        public final List<N4EpisodeCard> n4ComingSoon;

        N4Episodes(List<N4EpisodeCard> continueWatching, List<N4EpisodeCard> comingSoon) {
            this.n4ContinueWatching = Collections.unmodifiableList(continueWatching);
            this.n4ComingSoon = Collections.unmodifiableList(comingSoon);
        }
    }

    private N4WatchNextRepository() {
        n4Api = N4RetrofitClient.getApiService();
        n4Details = N4DetailsRepository.getInstance();
    }

    @NonNull
    public static synchronized N4WatchNextRepository getInstance() {
        if (n4Instance == null) {
            n4Instance = new N4WatchNextRepository();
        }
        return n4Instance;
    }

    /**
     * @param tracked        tracked shows, most recently tracked first
     * @param onlyOnServices leave out episodes not included with the user's services
     */
    public void load(@NonNull List<N4LibraryEntry> tracked, @NonNull String region,
                     @NonNull List<N4StreamingService> picked, boolean onlyOnServices,
                     @NonNull N4LoadCallback<N4Episodes> callback) {
        N4TmdbTasks.run(() -> fetch(tracked, region, picked, onlyOnServices), callback);
    }

    private N4Episodes fetch(List<N4LibraryEntry> tracked, String region,
                           List<N4StreamingService> picked, boolean onlyOnServices)
            throws IOException {
        List<Call<N4TmdbDetails>> calls = new ArrayList<>();
        for (N4LibraryEntry entry : tracked) {
            calls.add(n4Api.details(N4TmdbApiService.N4_TV, entry.getTmdbId(), N4_EXTRAS));
        }
        List<N4TmdbDetails> shows = calls.isEmpty() ? Collections.emptyList()
                : N4TmdbTasks.executeEach(calls);

        List<N4EpisodeCard> continueWatching = new ArrayList<>();
        List<N4EpisodeCard> comingSoon = new ArrayList<>();
        boolean anyLoaded = tracked.isEmpty();
        for (int i = 0; i < tracked.size(); i++) {
            N4TmdbDetails show = shows.get(i);
            if (show == null) {
                continue;
            }
            anyLoaded = true;
            N4LibraryEntry entry = tracked.get(i);
            N4MediaItem item = entry.toMediaItem();
            N4TmdbWatchProviders providers = show.getWatchProviders();
            N4TmdbWatchProviders.N4Region offers = providers != null ? providers.getRegion(region) : null;
            N4StreamingService service = N4WatchOptions.best(offers, picked);
            boolean onServices = N4WatchOptions.isOnServices(offers, picked);

            N4EpisodeInfo next = nextUnwatched(show, entry);
            if (next != null && (!onlyOnServices || onServices)) {
                continueWatching.add(new N4EpisodeCard(item, next, service));
            }
            N4EpisodeInfo upcoming = upcoming(show.getNextEpisodeToAir());
            if (upcoming != null) {
                comingSoon.add(new N4EpisodeCard(item, upcoming, service));
            }
        }
        if (!anyLoaded) {
            throw new IOException("Could not load tracked shows");
        }
        Collections.sort(comingSoon, Comparator.comparing(
                (N4EpisodeCard card) -> card.n4Episode.getAirLocalDate(),
                Comparator.nullsLast(Comparator.naturalOrder())));
        return new N4Episodes(continueWatching, comingSoon);
    }

    /**
     * The first aired episode the user hasn't marked seen, in season order (specials skipped).
     * Uses each season's real episode numbers: some shows (One Piece) don't restart at 1.
     * Null when they're caught up or nothing has aired.
     */
    @Nullable
    private N4EpisodeInfo nextUnwatched(@NonNull N4TmdbDetails show, @NonNull N4LibraryEntry entry) {
        N4TmdbDetails.N4Episode last = show.getLastEpisodeToAir();
        if (last == null) {
            return null;
        }
        List<N4TmdbDetails.N4Season> seasons = new ArrayList<>(show.getSeasons());
        Collections.sort(seasons, Comparator.comparingInt(N4TmdbDetails.N4Season::getSeasonNumber));
        for (N4TmdbDetails.N4Season season : seasons) {
            int number = season.getSeasonNumber();
            if (number <= 0 || number > last.getSeasonNumber()
                    || entry.getWatchedCount(number) >= season.getEpisodeCount()) {
                continue;
            }
            boolean lastSeason = number == last.getSeasonNumber();
            N4EpisodeInfo next;
            try {
                next = null;
                for (N4EpisodeInfo episode : n4Details.fetchSeason(show.getId(), number)) {
                    if ((!lastSeason || episode.n4Number <= last.getEpisodeNumber())
                            && !entry.isEpisodeWatched(number, episode.n4Number)) {
                        next = episode;
                        break;
                    }
                }
            } catch (IOException e) {
                return guessNext(seasons, season, last, entry);
            }
            if (next != null) {
                return next;
            }
        }
        return null;
    }

    /**
     * When a season can't be loaded the card still shows "S1 E5" without the name, but only
     * for shows whose seasons start at episode 1; otherwise the number would be made up.
     */
    @Nullable
    private static N4EpisodeInfo guessNext(List<N4TmdbDetails.N4Season> seasons,
                                         N4TmdbDetails.N4Season season, N4TmdbDetails.N4Episode last,
                                         N4LibraryEntry entry) {
        for (N4TmdbDetails.N4Season other : seasons) {
            if (other.getSeasonNumber() == last.getSeasonNumber()
                    && last.getEpisodeNumber() > other.getEpisodeCount()) {
                return null;
            }
        }
        int number = season.getSeasonNumber();
        int aired = number == last.getSeasonNumber() ? last.getEpisodeNumber()
                : season.getEpisodeCount();
        for (int episode = 1; episode <= aired; episode++) {
            if (!entry.isEpisodeWatched(number, episode)) {
                return new N4EpisodeInfo(number, episode, null, null, null, null);
            }
        }
        return null;
    }

    /** The announced next episode, unless TMDB still lists one that has already aired. */
    @Nullable
    private static N4EpisodeInfo upcoming(@Nullable N4TmdbDetails.N4Episode episode) {
        N4EpisodeInfo info = N4TmdbMapper.toEpisode(episode);
        if (info == null) {
            return null;
        }
        LocalDate date = info.getAirLocalDate();
        return date == null || !date.isBefore(LocalDate.now()) ? info : null;
    }
}
