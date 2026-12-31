package com.example.netmirror4.data.remote;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.netmirror4.data.model.N4EpisodeInfo;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.remote.dto.N4TmdbDetails;
import com.example.netmirror4.data.remote.dto.N4TmdbMedia;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Turns TMDB answers into the app's models. */
public final class N4TmdbMapper {

    private N4TmdbMapper() {
    }

    /** Null for titles without a poster or a name: they would show as empty cards. */
    @Nullable
    public static N4MediaItem toItem(@NonNull N4TmdbMedia media, boolean tv) {
        String title = tv ? firstNonEmpty(media.getName(), media.getTitle())
                : firstNonEmpty(media.getTitle(), media.getName());
        String posterPath = media.getPosterPath();
        if (title == null || posterPath == null) {
            return null;
        }
        Integer year = year(tv ? media.getFirstAirDate() : media.getReleaseDate());
        return new N4MediaItem(media.getId(), tv, title, posterPath,
                score(media.getVoteAverage(), media.getVoteCount()), year);
    }

    /** For mixed lists: uses each result's media_type and skips people. */
    @Nullable
    public static N4MediaItem toMixedItem(@NonNull N4TmdbMedia media) {
        String type = media.getMediaType();
        if (N4TmdbApiService.N4_MOVIE.equals(type)) {
            return toItem(media, false);
        }
        if (N4TmdbApiService.N4_TV.equals(type)) {
            return toItem(media, true);
        }
        return null;
    }

    /** Up to {@code limit} cards, each title once. */
    @NonNull
    public static List<N4MediaItem> toItems(@NonNull List<N4TmdbMedia> results, boolean tv, int limit) {
        List<N4MediaItem> items = new ArrayList<>();
        Set<Integer> seen = new HashSet<>();
        for (N4TmdbMedia media : results) {
            if (items.size() >= limit) {
                break;
            }
            N4MediaItem item = toItem(media, tv);
            if (item != null && seen.add(media.getId())) {
                items.add(item);
            }
        }
        return items;
    }

    /** Like {@link #toItems} for lists that mix movies, shows (and people). */
    @NonNull
    public static List<N4MediaItem> toMixedItems(@NonNull List<N4TmdbMedia> results, int limit) {
        List<N4MediaItem> items = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (N4TmdbMedia media : results) {
            if (items.size() >= limit) {
                break;
            }
            N4MediaItem item = toMixedItem(media);
            if (item != null && seen.add(item.getKey())) {
                items.add(item);
            }
        }
        return items;
    }

    @Nullable
    public static N4EpisodeInfo toEpisode(@Nullable N4TmdbDetails.N4Episode episode) {
        if (episode == null) {
            return null;
        }
        return new N4EpisodeInfo(episode.getSeasonNumber(), episode.getEpisodeNumber(),
                episode.getName(), episode.getAirDate(), episode.getStillPath(),
                episode.getOverview());
    }

    /** The app's score: TMDB's user rating out of 100, or null when nobody rated it. */
    @Nullable
    public static Integer score(double voteAverage, int voteCount) {
        return voteCount > 0 ? (int) Math.round(voteAverage * 10) : null;
    }

    /** "1996-11-22" -> 1996. */
    @Nullable
    public static Integer year(@Nullable String date) {
        LocalDate parsed = N4EpisodeInfo.parseDate(date);
        return parsed != null ? parsed.getYear() : null;
    }

    @Nullable
    public static String firstNonEmpty(@Nullable String first, @Nullable String second) {
        if (first != null && !first.isEmpty()) {
            return first;
        }
        return second != null && !second.isEmpty() ? second : null;
    }

    /** a0, b0, a1, b1, ... up to {@code limit} items, each title once. */
    @NonNull
    public static List<N4MediaItem> interleave(@NonNull List<N4MediaItem> first,
                                             @NonNull List<N4MediaItem> second, int limit) {
        List<N4MediaItem> list = new ArrayList<>();
        Set<String> keys = new HashSet<>();
        for (int i = 0; list.size() < limit && (i < first.size() || i < second.size()); i++) {
            if (i < first.size() && keys.add(first.get(i).getKey())) {
                list.add(first.get(i));
            }
            if (i < second.size() && list.size() < limit && keys.add(second.get(i).getKey())) {
                list.add(second.get(i));
            }
        }
        return list;
    }
}
