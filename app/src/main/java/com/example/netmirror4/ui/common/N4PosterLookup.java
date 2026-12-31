package com.example.netmirror4.ui.common;

import androidx.annotation.NonNull;
import androidx.core.util.Consumer;

import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.model.N4StreamingService;

/** Finds the extra a poster card shows after it appears: its service badge. */
public interface N4PosterLookup {

    /**
     * Passes the service to show for {@code item} to {@code onFound} on the main thread,
     * possibly right away. Not called when there is nothing to show.
     */
    void findService(@NonNull N4MediaItem item, @NonNull Consumer<N4StreamingService> onFound);
}
