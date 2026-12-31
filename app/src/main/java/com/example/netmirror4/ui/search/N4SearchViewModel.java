package com.example.netmirror4.ui.search;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.netmirror4.data.model.N4CreditPerson;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.model.N4PageResult;
import com.example.netmirror4.data.repository.N4LoadCallback;
import com.example.netmirror4.data.repository.N4SearchRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Search as you type (after a short pause): titles and people are searched separately,
 * each only when its tab is open, and each loads more pages as it scrolls.
 */
public class N4SearchViewModel extends ViewModel {

    private static final String N4_TAG = "N4SearchViewModel";
    private static final long N4_DEBOUNCE_MS = 350L;

    public static final int N4_TAB_TITLES = 0;
    public static final int N4_TAB_PEOPLE = 1;

    /** Results of one tab for the current query. */
    public static final class N4Results<T> {
        public final String n4Query;
        public final List<T> n4Items;
        public final boolean n4Loading;
        public final boolean n4Failed;

        N4Results(@NonNull String query, @NonNull List<T> items, boolean loading, boolean failed) {
            this.n4Query = query;
            this.n4Items = items;
            this.n4Loading = loading;
            this.n4Failed = failed;
        }
    }

    private final N4SearchRepository n4Repository = N4SearchRepository.getInstance();
    private final Handler n4Handler = new Handler(Looper.getMainLooper());
    /** True while a search waits for the typing pause. */
    private boolean n4SearchPending;
    private final Runnable n4Search = () -> {
        n4SearchPending = false;
        runSearch();
    };

    private final MutableLiveData<N4Results<N4MediaItem>> n4Titles = new MutableLiveData<>();
    private final MutableLiveData<N4Results<N4CreditPerson>> n4People = new MutableLiveData<>();
    private final N4Paging<N4MediaItem> n4TitlePaging = new N4Paging<>();
    private final N4Paging<N4CreditPerson> n4PeoplePaging = new N4Paging<>();

    private String n4Query = "";
    private int n4Tab = N4_TAB_TITLES;
    private boolean n4Cleared;

    @NonNull
    public LiveData<N4Results<N4MediaItem>> getTitles() {
        return n4Titles;
    }

    @NonNull
    public LiveData<N4Results<N4CreditPerson>> getPeople() {
        return n4People;
    }

    @NonNull
    public String getQuery() {
        return n4Query;
    }

    public int getTab() {
        return n4Tab;
    }

    public void setQuery(@NonNull String text) {
        String trimmed = text.trim();
        if (trimmed.equals(n4Query)) {
            return;
        }
        n4Query = trimmed;
        n4Handler.removeCallbacks(n4Search);
        n4SearchPending = false;
        n4TitlePaging.reset(n4Query);
        n4PeoplePaging.reset(n4Query);
        publishTitles();
        publishPeople();
        n4SearchPending = !n4Query.isEmpty();
        if (n4SearchPending) {
            n4Handler.postDelayed(n4Search, N4_DEBOUNCE_MS);
        }
    }

    public void setTab(int newTab) {
        n4Tab = newTab;
        if (!n4Query.isEmpty() && !n4SearchPending) {
            runSearch();
        }
    }

    /** Searches the open tab, unless it already has results for this query. */
    private void runSearch() {
        if (n4Tab == N4_TAB_TITLES && n4TitlePaging.n4Page == 0) {
            loadMoreTitles();
        } else if (n4Tab == N4_TAB_PEOPLE && n4PeoplePaging.n4Page == 0) {
            loadMorePeople();
        }
    }

    public void loadMoreTitles() {
        if (!n4TitlePaging.canLoad()) {
            return;
        }
        String forQuery = n4Query;
        n4TitlePaging.n4Loading = true;
        publishTitles();
        n4Repository.searchTitles(forQuery, n4TitlePaging.n4Page + 1,
                n4TitlePaging.callback(forQuery, this::publishTitles));
    }

    public void loadMorePeople() {
        if (!n4PeoplePaging.canLoad()) {
            return;
        }
        String forQuery = n4Query;
        n4PeoplePaging.n4Loading = true;
        publishPeople();
        n4Repository.searchPeople(forQuery, n4PeoplePaging.n4Page + 1,
                n4PeoplePaging.callback(forQuery, this::publishPeople));
    }

    public void retry() {
        n4TitlePaging.n4Failed = false;
        n4PeoplePaging.n4Failed = false;
        if (n4Tab == N4_TAB_TITLES) {
            loadMoreTitles();
        } else {
            loadMorePeople();
        }
    }

    private void publishTitles() {
        n4Titles.setValue(n4TitlePaging.snapshot());
    }

    private void publishPeople() {
        n4People.setValue(n4PeoplePaging.snapshot());
    }

    @Override
    protected void onCleared() {
        n4Cleared = true;
        n4Handler.removeCallbacks(n4Search);
    }

    /** Page bookkeeping for one tab. */
    private final class N4Paging<T> {
        String n4Query = "";
        final List<T> n4Items = new ArrayList<>();
        int n4Page;
        boolean n4HasMore = true;
        boolean n4Loading;
        boolean n4Failed;

        void reset(String newQuery) {
            n4Query = newQuery;
            n4Items.clear();
            n4Page = 0;
            n4HasMore = true;
            n4Loading = false;
            n4Failed = false;
        }

        boolean canLoad() {
            return !n4Query.isEmpty() && !n4Loading && !n4Failed && n4HasMore;
        }

        N4Results<T> snapshot() {
            // Before the first page arrives (also during the typing pause) nothing is known yet,
            // so it counts as loading instead of "No results".
            boolean waiting = n4Page == 0 && !n4Failed && !n4Query.isEmpty();
            return new N4Results<>(n4Query, Collections.unmodifiableList(new ArrayList<>(n4Items)),
                    n4Loading || waiting, n4Failed);
        }

        N4LoadCallback<N4PageResult<T>> callback(String forQuery, Runnable publish) {
            return new N4LoadCallback<N4PageResult<T>>() {
                @Override
                public void onLoaded(@NonNull N4PageResult<T> result) {
                    if (n4Cleared || !forQuery.equals(n4Query)) {
                        return;
                    }
                    n4Loading = false;
                    n4Page = result.n4Page;
                    n4HasMore = result.hasMore();
                    n4Items.addAll(result.n4Items);
                    publish.run();
                }

                @Override
                public void onFailed(@NonNull Exception error) {
                    if (n4Cleared || !forQuery.equals(n4Query)) {
                        return;
                    }
                    Log.w(N4_TAG, "Search failed", error);
                    n4Loading = false;
                    n4Failed = true;
                    publish.run();
                }
            };
        }
    }
}
