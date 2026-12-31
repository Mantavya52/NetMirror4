package com.example.netmirror4.ui.details;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.example.netmirror4.data.model.N4Genre;
import com.example.netmirror4.data.model.N4LibraryEntry;
import com.example.netmirror4.data.model.N4MediaCollection;
import com.example.netmirror4.data.model.N4MediaDetails;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.repository.N4DetailsRepository;
import com.example.netmirror4.data.repository.N4LibraryRepository;
import com.example.netmirror4.data.repository.N4LoadCallback;
import com.example.netmirror4.data.repository.N4SelectionRepository;
import com.example.netmirror4.ui.common.N4CollectionPosters;

import java.util.List;
import java.util.Map;

/**
 * Loads one title's details (and its "More X" row) and applies the user's
 * actions on it: To See / Track, Seen It and Rate It, saved in the on-device library.
 */
public class N4DetailsViewModel extends ViewModel {

    private static final String N4_TAG = "N4DetailsViewModel";

    /** Where loading stands; {@code details} is set once loaded. */
    public static final class N4State {
        @Nullable
        public final N4MediaDetails n4Details;
        public final boolean n4Failed;

        N4State(@Nullable N4MediaDetails details, boolean failed) {
            this.n4Details = details;
            this.n4Failed = failed;
        }
    }

    private final N4DetailsRepository n4Repository = N4DetailsRepository.getInstance();
    private final N4LibraryRepository n4Library = N4LibraryRepository.getInstance();
    private final MutableLiveData<N4State> n4State = new MutableLiveData<>();
    private final MutableLiveData<List<N4MediaItem>> n4MoreOfGenre = new MutableLiveData<>();
    private final N4CollectionPosters n4RelatedPosters = new N4CollectionPosters();
    @Nullable
    private LiveData<N4LibraryEntry> n4Entry;
    @Nullable
    private N4MediaItem n4Item;
    private boolean n4Loading;
    private boolean n4Cleared;

    /** Starts loading {@code start}; later calls (e.g. after rotation) change nothing. */
    public void init(@NonNull N4MediaItem start) {
        if (n4Item != null) {
            return;
        }
        n4Item = start;
        String key = start.getKey();
        n4Entry = Transformations.map(n4Library.getEntries(), entries -> entries.get(key));
        load();
    }

    public void retry() {
        load();
    }

    private void load() {
        if (n4Item == null || n4Loading) {
            return;
        }
        n4Loading = true;
        n4State.setValue(new N4State(null, false));
        N4SelectionRepository selection = N4SelectionRepository.getInstance();
        n4Repository.loadDetails(n4Item.isTvShow(), n4Item.getTmdbId(), selection.getRegion(),
                selection.getServices(), new N4LoadCallback<N4MediaDetails>() {
                    @Override
                    public void onLoaded(@NonNull N4MediaDetails result) {
                        n4Loading = false;
                        if (n4Cleared) {
                            return;
                        }
                        n4State.setValue(new N4State(result, false));
                        // Keep saved library entries up to date with fresh poster / score.
                        n4Library.updateExisting(result.n4Item.getKey(),
                                saved -> saved.updateFrom(result.n4Item));
                        loadMoreOfGenre(result, selection.getRegion());
                    }

                    @Override
                    public void onFailed(@NonNull Exception error) {
                        n4Loading = false;
                        Log.w(N4_TAG, "Details failed to load", error);
                        if (!n4Cleared) {
                            n4State.setValue(new N4State(null, true));
                        }
                    }
                });
    }

    private void loadMoreOfGenre(N4MediaDetails details, String region) {
        if (details.n4Genres.isEmpty()) {
            return;
        }
        N4Genre genre = details.n4Genres.get(0);
        n4Repository.loadMoreOfGenre(details.n4Item.isTvShow(), genre.n4Id, details.n4Item.getTmdbId(),
                region, new N4LoadCallback<List<N4MediaItem>>() {
                    @Override
                    public void onLoaded(@NonNull List<N4MediaItem> result) {
                        if (!n4Cleared) {
                            n4MoreOfGenre.setValue(result);
                        }
                    }

                    @Override
                    public void onFailed(@NonNull Exception error) {
                        Log.w(N4_TAG, "More-of-genre row failed to load", error);
                    }
                });
    }

    @NonNull
    public LiveData<N4State> getState() {
        return n4State;
    }

    @NonNull
    public LiveData<List<N4MediaItem>> getMoreOfGenre() {
        return n4MoreOfGenre;
    }

    /** Posters for the Related Collections cards, by collection id. */
    @NonNull
    public LiveData<Map<String, String>> getRelatedPosters() {
        return n4RelatedPosters.get();
    }

    public void loadRelatedPosters(@NonNull List<N4MediaCollection> collections) {
        n4RelatedPosters.load(collections);
    }

    /** The title's library entry; null value while it isn't in the library. */
    @NonNull
    public LiveData<N4LibraryEntry> getEntry() {
        return n4Entry != null ? n4Entry : new MutableLiveData<>();
    }

    /** The best known version of the title (full details once loaded). */
    @Nullable
    public N4MediaItem getItem() {
        N4State current = n4State.getValue();
        return current != null && current.n4Details != null ? current.n4Details.n4Item : n4Item;
    }

    /** To See for movies, Track for shows. Returns true when it was just turned on. */
    public boolean toggleListed() {
        N4MediaItem current = getItem();
        if (current == null) {
            return false;
        }
        N4LibraryEntry saved = n4Library.get(current.getKey());
        if (current.isTvShow()) {
            boolean on = saved == null || !saved.isTracked();
            n4Library.setTracked(current, on);
            return on;
        }
        boolean on = saved == null || !saved.isToSee();
        n4Library.setToSee(current, on);
        return on;
    }

    public void toggleSeen() {
        N4MediaItem current = getItem();
        if (current != null) {
            N4LibraryEntry saved = n4Library.get(current.getKey());
            n4Library.setSeen(current, saved == null || !saved.isSeen());
        }
    }

    /** 1-5 stars, or 0 to clear. Rating a title also marks it seen. */
    public void rate(int stars) {
        N4MediaItem current = getItem();
        if (current == null) {
            return;
        }
        n4Library.setRating(current, stars);
        if (stars > 0) {
            n4Library.setSeen(current, true);
        }
    }

    public int getRating() {
        N4MediaItem current = getItem();
        N4LibraryEntry saved = current == null ? null : n4Library.get(current.getKey());
        return saved == null ? 0 : saved.getRating();
    }

    @Override
    protected void onCleared() {
        n4Cleared = true;
    }
}
