package com.example.netmirror4.ui.watchnext;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;

import com.example.netmirror4.data.local.N4UserPreferences;
import com.example.netmirror4.data.model.N4EpisodeCard;
import com.example.netmirror4.data.model.N4LibraryEntry;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.repository.N4LibraryRepository;
import com.example.netmirror4.data.repository.N4LoadCallback;
import com.example.netmirror4.data.repository.N4SelectionRepository;
import com.example.netmirror4.data.repository.N4WatchNextRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Watch Next: next episodes of tracked shows (Continue Watching / Coming Soon) and the user's
 * To See and seen movies. Episodes reload when tracked shows or marked episodes change,
 * or when the country, services or "only on services" setting change.
 */
public class N4WatchNextViewModel extends ViewModel {

    private static final String N4_TAG = "N4WatchNextViewModel";

    /** Episode lists and their load state. */
    public static final class N4EpisodesState {
        public final List<N4EpisodeCard> n4ContinueWatching;
        public final List<N4EpisodeCard> n4ComingSoon;
        public final boolean n4Loading;
        public final boolean n4Failed;

        N4EpisodesState(@NonNull List<N4EpisodeCard> continueWatching,
                      @NonNull List<N4EpisodeCard> comingSoon, boolean loading, boolean failed) {
            this.n4ContinueWatching = continueWatching;
            this.n4ComingSoon = comingSoon;
            this.n4Loading = loading;
            this.n4Failed = failed;
        }
    }

    private final N4LibraryRepository n4Library = N4LibraryRepository.getInstance();
    private final MutableLiveData<N4EpisodesState> n4Episodes = new MutableLiveData<>(
            new N4EpisodesState(Collections.emptyList(), Collections.emptyList(), false, false));
    private final MutableLiveData<List<N4MediaItem>> n4ToSee = new MutableLiveData<>();
    private final MutableLiveData<List<N4MediaItem>> n4Seen = new MutableLiveData<>();
    private final Observer<Map<String, N4LibraryEntry>> n4LibraryObserver = entries -> onLibrary();

    /** What the episode lists were last loaded for; reload when it changes. */
    @Nullable
    private String n4LoadedSignature;
    private int n4Generation;
    private boolean n4Cleared;

    public N4WatchNextViewModel() {
        n4Library.getEntries().observeForever(n4LibraryObserver);
    }

    @NonNull
    public LiveData<N4EpisodesState> getEpisodes() {
        return n4Episodes;
    }

    @NonNull
    public LiveData<List<N4MediaItem>> getToSee() {
        return n4ToSee;
    }

    @NonNull
    public LiveData<List<N4MediaItem>> getSeen() {
        return n4Seen;
    }

    /** Call when the tab shows again: picks up changes made in Settings. */
    public void refresh() {
        onLibrary();
    }

    public void retry() {
        n4LoadedSignature = null;
        onLibrary();
    }

    public void markSeen(@NonNull N4EpisodeCard card) {
        n4Library.setEpisodeWatched(card.n4Show, card.n4Episode.n4Season, card.n4Episode.n4Number, true);
    }

    private void onLibrary() {
        List<N4LibraryEntry> all = n4Library.getAll();
        List<N4LibraryEntry> tracked = new ArrayList<>();
        List<N4LibraryEntry> toSeeMovies = new ArrayList<>();
        List<N4LibraryEntry> seenMovies = new ArrayList<>();
        for (N4LibraryEntry entry : all) {
            if (entry.isTv()) {
                if (entry.isTracked()) {
                    tracked.add(entry);
                }
            } else if (entry.isToSee() && !entry.isSeen()) {
                toSeeMovies.add(entry);
            } else if (entry.isSeen()) {
                seenMovies.add(entry);
            }
        }
        // Most recently added first.
        Collections.sort(tracked, (a, b) -> Long.compare(b.getAddedAt(), a.getAddedAt()));
        Collections.sort(toSeeMovies, (a, b) -> Long.compare(b.getAddedAt(), a.getAddedAt()));
        Collections.sort(seenMovies, (a, b) -> Long.compare(b.getAddedAt(), a.getAddedAt()));
        n4ToSee.setValue(items(toSeeMovies));
        n4Seen.setValue(items(seenMovies));
        loadEpisodes(tracked);
    }

    private static List<N4MediaItem> items(List<N4LibraryEntry> entries) {
        List<N4MediaItem> list = new ArrayList<>();
        for (N4LibraryEntry entry : entries) {
            list.add(entry.toMediaItem());
        }
        return Collections.unmodifiableList(list);
    }

    private void loadEpisodes(List<N4LibraryEntry> tracked) {
        N4SelectionRepository selection = N4SelectionRepository.getInstance();
        boolean onlyOnServices = N4UserPreferences.getInstance().isOnlyEpisodesOnServices();
        String signature = signature(tracked, selection, onlyOnServices);
        if (signature.equals(n4LoadedSignature)) {
            return;
        }
        n4LoadedSignature = signature;
        int loadGeneration = ++n4Generation;
        if (tracked.isEmpty()) {
            n4Episodes.setValue(new N4EpisodesState(Collections.emptyList(),
                    Collections.emptyList(), false, false));
            return;
        }
        N4EpisodesState current = n4Episodes.getValue();
        n4Episodes.setValue(new N4EpisodesState(
                current != null ? current.n4ContinueWatching : Collections.emptyList(),
                current != null ? current.n4ComingSoon : Collections.emptyList(), true, false));
        N4WatchNextRepository.getInstance().load(tracked, selection.getRegion(),
                selection.getServices(), onlyOnServices,
                new N4LoadCallback<N4WatchNextRepository.N4Episodes>() {
                    @Override
                    public void onLoaded(@NonNull N4WatchNextRepository.N4Episodes result) {
                        if (!n4Cleared && loadGeneration == n4Generation) {
                            n4Episodes.setValue(new N4EpisodesState(result.n4ContinueWatching,
                                    result.n4ComingSoon, false, false));
                        }
                    }

                    @Override
                    public void onFailed(@NonNull Exception error) {
                        Log.w(N4_TAG, "Watch Next episodes failed to load", error);
                        if (!n4Cleared && loadGeneration == n4Generation) {
                            n4LoadedSignature = null;
                            N4EpisodesState last = n4Episodes.getValue();
                            n4Episodes.setValue(new N4EpisodesState(
                                    last != null ? last.n4ContinueWatching : Collections.emptyList(),
                                    last != null ? last.n4ComingSoon : Collections.emptyList(),
                                    false, true));
                        }
                    }
                });
    }

    /** Tracked shows with their marked episodes, plus the settings that change the lists. */
    private static String signature(List<N4LibraryEntry> tracked, N4SelectionRepository selection,
                                    boolean onlyOnServices) {
        StringBuilder builder = new StringBuilder();
        builder.append(selection.getRegion()).append('|')
                .append(new TreeSet<>(selection.getServiceIds())).append('|')
                .append(onlyOnServices);
        for (N4LibraryEntry entry : tracked) {
            builder.append('|').append(entry.getKey()).append(':')
                    .append(new TreeSet<>(entry.getWatchedEpisodes()));
        }
        return builder.toString();
    }

    @Override
    protected void onCleared() {
        n4Cleared = true;
        n4Library.getEntries().removeObserver(n4LibraryObserver);
    }
}
