package com.example.netmirror4.ui.common;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.netmirror4.data.local.N4UserPreferences;
import com.example.netmirror4.data.model.N4FilterState;
import com.example.netmirror4.data.model.N4LibraryEntry;
import com.example.netmirror4.data.model.N4MediaCollection;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.model.N4PageResult;
import com.example.netmirror4.data.model.N4SortOption;
import com.example.netmirror4.data.repository.N4BrowseRepository;
import com.example.netmirror4.data.repository.N4LibraryRepository;
import com.example.netmirror4.data.repository.N4LoadCallback;
import com.example.netmirror4.data.repository.N4SelectionRepository;
import com.example.netmirror4.data.repository.N4TmdbQueries;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Posters for collection cards: each card gets the first title of the list it opens. */
public final class N4CollectionPosters {

    private static final String N4_TAG = "N4CollectionPosters";

    private final Map<String, String> n4Found = new HashMap<>();
    private final MutableLiveData<Map<String, String>> n4Posters = new MutableLiveData<>();
    private boolean n4Requested;

    /** Poster paths by collection id, growing as they arrive. */
    @NonNull
    public LiveData<Map<String, String>> get() {
        return n4Posters;
    }

    /** Loads once; later calls (e.g. after rotation) change nothing. */
    public void load(@NonNull List<N4MediaCollection> collections) {
        if (n4Requested) {
            return;
        }
        n4Requested = true;
        String region = N4SelectionRepository.getInstance().getRegion();
        for (N4MediaCollection collection : collections) {
            N4BrowseRepository.getInstance().loadPage(
                    N4TmdbQueries.forCollection(collection, region), N4SortOption.DEFAULT,
                    N4FilterState.any(), 1, new N4LoadCallback<N4PageResult<N4MediaItem>>() {
                        @Override
                        public void onLoaded(@NonNull N4PageResult<N4MediaItem> result) {
                            String poster = firstPoster(result.n4Items);
                            if (poster != null) {
                                n4Found.put(collection.getId(), poster);
                                n4Posters.setValue(new HashMap<>(n4Found));
                            }
                        }

                        @Override
                        public void onFailed(@NonNull Exception error) {
                            // The card keeps its colour.
                            Log.w(N4_TAG, "Collection poster failed to load", error);
                        }
                    });
        }
    }

    /** Skips titles the opened list would hide because they are in the user's library. */
    @Nullable
    private static String firstPoster(List<N4MediaItem> titles) {
        boolean showLibrary = N4UserPreferences.getInstance().isShowLibraryInBrowse();
        for (N4MediaItem title : titles) {
            if (title.getPosterPath() != null && (showLibrary || !isInLibrary(title))) {
                return title.getPosterPath();
            }
        }
        return null;
    }

    private static boolean isInLibrary(N4MediaItem item) {
        N4LibraryEntry entry = N4LibraryRepository.getInstance().get(item.getKey());
        return entry != null && (entry.isSeen() || entry.isToSee() || entry.isTracked());
    }
}
