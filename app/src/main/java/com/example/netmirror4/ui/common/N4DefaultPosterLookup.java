package com.example.netmirror4.ui.common;

import androidx.annotation.NonNull;
import androidx.core.util.Consumer;

import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.model.N4StreamingService;
import com.example.netmirror4.data.repository.N4SelectionRepository;
import com.example.netmirror4.data.repository.N4WatchProviderRepository;

/**
 * Poster extras for every screen: badges for the user's current country and services
 * (read on each call, so a change in Settings applies right away).
 */
public final class N4DefaultPosterLookup implements N4PosterLookup {

    private static final N4DefaultPosterLookup N4_INSTANCE = new N4DefaultPosterLookup();

    private N4DefaultPosterLookup() {
    }

    @NonNull
    public static N4PosterLookup get() {
        return N4_INSTANCE;
    }

    @Override
    public void findService(@NonNull N4MediaItem item, @NonNull Consumer<N4StreamingService> onFound) {
        N4SelectionRepository selection = N4SelectionRepository.getInstance();
        N4WatchProviderRepository.getInstance().findService(item, selection.getRegion(),
                selection.getServices(), onFound);
    }
}
