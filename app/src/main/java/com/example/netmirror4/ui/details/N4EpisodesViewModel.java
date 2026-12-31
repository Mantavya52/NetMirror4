package com.example.netmirror4.ui.details;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.example.netmirror4.data.model.N4EpisodeInfo;
import com.example.netmirror4.data.model.N4LibraryEntry;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.repository.N4DetailsRepository;
import com.example.netmirror4.data.repository.N4LibraryRepository;
import com.example.netmirror4.data.repository.N4LoadCallback;

import java.util.ArrayList;
import java.util.List;

/** One season's episodes, and marking them seen in the on-device library. */
public class N4EpisodesViewModel extends ViewModel {

    private static final String N4_TAG = "N4EpisodesViewModel";

    private final N4LibraryRepository n4Library = N4LibraryRepository.getInstance();
    /** Null while loading; empty list with {@link #failed} set when it failed. */
    private final MutableLiveData<List<N4EpisodeInfo>> n4Episodes = new MutableLiveData<>();
    private final MutableLiveData<Boolean> n4Failed = new MutableLiveData<>(false);
    @Nullable
    private LiveData<N4LibraryEntry> n4Entry;
    @Nullable
    private N4MediaItem n4Show;
    private int n4Season;
    private boolean n4Cleared;

    public void init(@NonNull N4MediaItem showItem, int seasonNumber) {
        if (n4Show != null) {
            return;
        }
        n4Show = showItem;
        n4Season = seasonNumber;
        String key = showItem.getKey();
        n4Entry = Transformations.map(n4Library.getEntries(), entries -> entries.get(key));
        load();
    }

    public void load() {
        if (n4Show == null) {
            return;
        }
        n4Failed.setValue(false);
        n4Episodes.setValue(null);
        N4DetailsRepository.getInstance().loadSeason(n4Show.getTmdbId(), n4Season,
                new N4LoadCallback<List<N4EpisodeInfo>>() {
                    @Override
                    public void onLoaded(@NonNull List<N4EpisodeInfo> result) {
                        if (!n4Cleared) {
                            n4Episodes.setValue(result);
                        }
                    }

                    @Override
                    public void onFailed(@NonNull Exception error) {
                        Log.w(N4_TAG, "Season failed to load", error);
                        if (!n4Cleared) {
                            n4Failed.setValue(true);
                        }
                    }
                });
    }

    @NonNull
    public LiveData<List<N4EpisodeInfo>> getEpisodes() {
        return n4Episodes;
    }

    @NonNull
    public LiveData<Boolean> getFailed() {
        return n4Failed;
    }

    @NonNull
    public LiveData<N4LibraryEntry> getEntry() {
        return n4Entry != null ? n4Entry : new MutableLiveData<>();
    }

    public void setWatched(@NonNull N4EpisodeInfo episode, boolean watched) {
        if (n4Show != null) {
            n4Library.setEpisodeWatched(n4Show, episode.n4Season, episode.n4Number, watched);
        }
    }

    /** True when every loaded episode is marked seen. */
    public boolean isSeasonWatched(@Nullable N4LibraryEntry saved) {
        List<N4EpisodeInfo> list = n4Episodes.getValue();
        if (saved == null || list == null || list.isEmpty()) {
            return false;
        }
        for (N4EpisodeInfo episode : list) {
            if (!saved.isEpisodeWatched(episode.n4Season, episode.n4Number)) {
                return false;
            }
        }
        return true;
    }

    /** Marks every episode that has aired (all of them when unmarking). */
    public void setSeasonWatched(boolean watched) {
        List<N4EpisodeInfo> list = n4Episodes.getValue();
        if (n4Show == null || list == null) {
            return;
        }
        List<Integer> numbers = new ArrayList<>();
        for (N4EpisodeInfo episode : list) {
            if (!watched || episode.hasAired()) {
                numbers.add(episode.n4Number);
            }
        }
        n4Library.setEpisodesWatched(n4Show, n4Season, numbers, watched);
    }

    @Override
    protected void onCleared() {
        n4Cleared = true;
    }
}
