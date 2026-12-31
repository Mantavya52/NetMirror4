package com.example.netmirror4.ui.browse;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;

import com.example.netmirror4.data.local.N4UserPreferences;
import com.example.netmirror4.data.model.N4BrowseQuery;
import com.example.netmirror4.data.model.N4FilterState;
import com.example.netmirror4.data.model.N4LibraryEntry;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.model.N4PageResult;
import com.example.netmirror4.data.model.N4SortOption;
import com.example.netmirror4.data.repository.N4BrowseRepository;
import com.example.netmirror4.data.repository.N4LibraryRepository;
import com.example.netmirror4.data.repository.N4LoadCallback;
import com.example.netmirror4.data.repository.N4TmdbQueries;
import com.example.netmirror4.ui.common.N4CollectionPosters;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * One browse list, page by page, with the chosen sort and filters.
 * TMDB lists are filtered by TMDB where it can; hand-picked and trending lists are filtered
 * here. Titles in the user's library are left out unless Settings says to show them.
 * "All Tracked TV" is the same screen over the user's tracked shows, sorted and filtered here.
 */
public class N4BrowseViewModel extends ViewModel {

    private static final String N4_TAG = "N4BrowseViewModel";
    /** When a page adds fewer new titles than this (after filtering), the next one follows. */
    private static final int N4_MIN_NEW_PER_LOAD = 6;
    private static final int N4_MAX_CHAINED_PAGES = 4;

    /** What the list shows right now. */
    public static final class N4State {
        public final List<N4MediaItem> n4Items;
        public final boolean n4Loading;
        public final boolean n4Failed;

        N4State(@NonNull List<N4MediaItem> items, boolean loading, boolean failed) {
            this.n4Items = items;
            this.n4Loading = loading;
            this.n4Failed = failed;
        }
    }

    private final N4BrowseRepository n4Repository = N4BrowseRepository.getInstance();
    private final N4LibraryRepository n4Library = N4LibraryRepository.getInstance();
    private final MutableLiveData<N4State> n4State = new MutableLiveData<>();
    private final N4CollectionPosters n4GenrePosters = new N4CollectionPosters();
    @Nullable
    private final N4BrowseQuery n4Query;
    private final boolean n4Tracked;
    private final Observer<Map<String, N4LibraryEntry>> n4LibraryObserver = entries -> showTracked();

    private N4SortOption n4Sort = N4SortOption.DEFAULT;
    private N4FilterState n4Filters = N4FilterState.any();
    private final List<N4MediaItem> n4Items = new ArrayList<>();
    private final Set<String> n4Keys = new HashSet<>();
    private int n4Page;
    private boolean n4HasMore = true;
    private boolean n4Loading;
    private boolean n4Failed;
    private int n4Generation;
    private int n4Chained;

    public N4BrowseViewModel(@NonNull SavedStateHandle handle) {
        n4Tracked = Boolean.TRUE.equals(handle.get(N4BrowseActivity.N4_EXTRA_TRACKED));
        n4Query = handle.get(N4BrowseActivity.N4_EXTRA_QUERY);
        if (n4Tracked || n4Query == null) {
            n4Library.getEntries().observeForever(n4LibraryObserver);
        } else {
            loadMore();
            if (showsGenres()) {
                n4GenrePosters.load(N4TmdbQueries.genresFor(getScope()));
            }
        }
    }

    /** Poster path of the first title in each genre, by genre card id. */
    @NonNull
    public LiveData<Map<String, String>> getGenrePosters() {
        return n4GenrePosters.get();
    }

    @NonNull
    public LiveData<N4State> getState() {
        return n4State;
    }

    public boolean isSortable() {
        return n4Tracked || n4Query == null || n4Query.isSortable();
    }

    public boolean showsGenres() {
        return !n4Tracked && n4Query != null && n4Query.showsGenres();
    }

    @NonNull
    public N4BrowseQuery.N4Scope getScope() {
        return n4Query != null ? n4Query.getScope() : N4BrowseQuery.N4Scope.TV;
    }

    @NonNull
    public N4SortOption getSort() {
        return n4Sort;
    }

    @NonNull
    public N4FilterState getFilters() {
        return n4Filters;
    }

    public void setSort(@NonNull N4SortOption option) {
        if (option != n4Sort) {
            n4Sort = option;
            restart();
        }
    }

    public void setFilters(@NonNull N4FilterState newFilters) {
        n4Filters = newFilters;
        restart();
    }

    public void retry() {
        n4Failed = false;
        loadMore();
    }

    /** Next page, when there is one and nothing is loading. */
    public void loadMore() {
        if (n4Tracked || n4Query == null || n4Loading || n4Failed || !n4HasMore) {
            return;
        }
        n4Loading = true;
        publish();
        int loadGeneration = n4Generation;
        int next = n4Page + 1;
        n4Repository.loadPage(n4Query, n4Sort, n4Filters, next, new N4LoadCallback<N4PageResult<N4MediaItem>>() {
            @Override
            public void onLoaded(@NonNull N4PageResult<N4MediaItem> result) {
                if (loadGeneration != n4Generation) {
                    return;
                }
                n4Loading = false;
                n4Page = next;
                n4HasMore = result.hasMore();
                int added = add(result.n4Items);
                publish();
                if (n4HasMore && added < N4_MIN_NEW_PER_LOAD && n4Chained < N4_MAX_CHAINED_PAGES) {
                    n4Chained++;
                    loadMore();
                } else {
                    n4Chained = 0;
                }
            }

            @Override
            public void onFailed(@NonNull Exception error) {
                if (loadGeneration != n4Generation) {
                    return;
                }
                Log.w(N4_TAG, "Browse page failed to load", error);
                n4Loading = false;
                n4Failed = true;
                n4Chained = 0;
                publish();
            }
        });
    }

    @Override
    protected void onCleared() {
        n4Library.getEntries().removeObserver(n4LibraryObserver);
    }

    private void restart() {
        n4Generation++;
        n4Items.clear();
        n4Keys.clear();
        n4Page = 0;
        n4HasMore = true;
        n4Loading = false;
        n4Failed = false;
        n4Chained = 0;
        if (n4Tracked || n4Query == null) {
            showTracked();
        } else {
            loadMore();
        }
    }

    /** Adds the titles that pass; returns how many were added. */
    private int add(List<N4MediaItem> page) {
        boolean showLibrary = N4UserPreferences.getInstance().isShowLibraryInBrowse();
        boolean filterHere = n4Query != null && n4Query.getKind() != N4BrowseQuery.N4Kind.DISCOVER;
        int added = 0;
        for (N4MediaItem item : page) {
            if (n4Keys.contains(item.getKey())
                    || (!showLibrary && isInLibrary(item))
                    || (filterHere && !n4Filters.accepts(item.getScore(), item.getYear()))) {
                continue;
            }
            n4Keys.add(item.getKey());
            n4Items.add(item);
            added++;
        }
        return added;
    }

    private boolean isInLibrary(N4MediaItem item) {
        N4LibraryEntry entry = n4Library.get(item.getKey());
        return entry != null && (entry.isSeen() || entry.isToSee() || entry.isTracked());
    }

    private void showTracked() {
        List<N4LibraryEntry> shows = new ArrayList<>();
        for (N4LibraryEntry entry : n4Library.getAll()) {
            if (entry.isTv() && entry.isTracked()
                    && n4Filters.accepts(entry.getScore(), entry.getYear())) {
                shows.add(entry);
            }
        }
        Collections.sort(shows, trackedOrder(n4Sort));
        n4Items.clear();
        for (N4LibraryEntry entry : shows) {
            n4Items.add(entry.toMediaItem());
        }
        publish();
    }

    private static Comparator<N4LibraryEntry> trackedOrder(N4SortOption sort) {
        switch (sort) {
            case ALPHABETICAL:
                return (a, b) -> a.getTitle().toLowerCase(Locale.getDefault())
                        .compareTo(b.getTitle().toLowerCase(Locale.getDefault()));
            case NEWEST:
                return (a, b) -> Integer.compare(orZero(b.getYear()), orZero(a.getYear()));
            case MOST_POPULAR:
            case BEST_SCORE:
                return (a, b) -> Integer.compare(orZero(b.getScore()), orZero(a.getScore()));
            case DEFAULT:
            default:
                return (a, b) -> Long.compare(b.getAddedAt(), a.getAddedAt());
        }
    }

    private static int orZero(@Nullable Integer value) {
        return value == null ? 0 : value;
    }

    private void publish() {
        n4State.setValue(new N4State(Collections.unmodifiableList(new ArrayList<>(n4Items)),
                n4Loading, n4Failed));
    }
}
