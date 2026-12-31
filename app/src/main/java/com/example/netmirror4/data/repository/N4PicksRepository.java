package com.example.netmirror4.data.repository;

import androidx.annotation.NonNull;

import com.example.netmirror4.data.model.N4BrowseQuery;
import com.example.netmirror4.data.model.N4FilterState;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.model.N4PageResult;
import com.example.netmirror4.data.model.N4SortOption;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Titles on the user's services for NetMirror4 Roulette and Search Party. */
public final class N4PicksRepository {

    /** Roulette picks from the most popular pages only, so results are recognisable. */
    private static final int N4_ROULETTE_MAX_PAGE = 15;
    private static final int N4_DECK_PAGES = 2;

    private static N4PicksRepository n4Instance;

    private final N4BrowseRepository n4Browse;
    private final Random n4Random = new Random();

    private N4PicksRepository() {
        n4Browse = N4BrowseRepository.getInstance();
    }

    @NonNull
    public static synchronized N4PicksRepository getInstance() {
        if (n4Instance == null) {
            n4Instance = new N4PicksRepository();
        }
        return n4Instance;
    }

    /**
     * One random title on the user's services. Skips titles in {@code exclude} (keys) when it can.
     * Fails with an IOException when nothing matches the filters.
     */
    public void spin(@NonNull N4BrowseQuery.N4Scope scope, @NonNull N4FilterState filters,
                     @NonNull Collection<Integer> providerIds, @NonNull String region,
                     @NonNull Set<String> exclude, @NonNull N4LoadCallback<N4MediaItem> callback) {
        N4TmdbTasks.run(() -> {
            N4BrowseQuery query = N4TmdbQueries.onServices(scope, providerIds, region);
            N4PageResult<N4MediaItem> first = n4Browse.fetchPage(query, N4SortOption.DEFAULT, filters, 1);
            if (first.n4Items.isEmpty()) {
                throw new N4NoMatchException();
            }
            int pages = Math.min(first.n4TotalPages, N4_ROULETTE_MAX_PAGE);
            int page = 1 + n4Random.nextInt(Math.max(1, pages));
            List<N4MediaItem> items = page == 1 ? first.n4Items
                    : n4Browse.fetchPage(query, N4SortOption.DEFAULT, filters, page).n4Items;
            if (items.isEmpty()) {
                items = first.n4Items;
            }
            List<N4MediaItem> fresh = new ArrayList<>();
            for (N4MediaItem item : items) {
                if (!exclude.contains(item.getKey())) {
                    fresh.add(item);
                }
            }
            List<N4MediaItem> pool = fresh.isEmpty() ? items : fresh;
            return pool.get(n4Random.nextInt(pool.size()));
        }, callback);
    }

    /** The cards everyone swipes through in Search Party (same order for every player). */
    public void loadDeck(@NonNull N4BrowseQuery.N4Scope scope, @NonNull N4SortOption sort,
                         @NonNull N4FilterState filters, @NonNull Collection<Integer> providerIds,
                         @NonNull String region, @NonNull N4LoadCallback<List<N4MediaItem>> callback) {
        N4TmdbTasks.run(() -> {
            N4BrowseQuery query = N4TmdbQueries.onServices(scope, providerIds, region);
            List<N4MediaItem> deck = new ArrayList<>();
            for (int page = 1; page <= N4_DECK_PAGES; page++) {
                N4PageResult<N4MediaItem> result = n4Browse.fetchPage(query, sort, filters, page);
                deck.addAll(result.n4Items);
                if (!result.hasMore()) {
                    break;
                }
            }
            if (sort == N4SortOption.DEFAULT) {
                // Default order is a fresh shuffle of popular titles for each party.
                Collections.shuffle(deck, n4Random);
            }
            return deck;
        }, callback);
    }

    /** Nothing on the user's services matches the filters. */
    public static final class N4NoMatchException extends IOException {
        N4NoMatchException() {
            super("No titles match");
        }
    }
}
