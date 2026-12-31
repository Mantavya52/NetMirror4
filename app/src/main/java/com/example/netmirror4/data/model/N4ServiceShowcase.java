package com.example.netmirror4.data.model;

import androidx.annotation.NonNull;

import java.util.Collections;
import java.util.List;

/** "Browse by Service" entry: one of the user's services and some of its titles. */
public final class N4ServiceShowcase {

    private final N4StreamingService n4Service;
    private final List<N4MediaItem> n4Items;

    public N4ServiceShowcase(@NonNull N4StreamingService service, @NonNull List<N4MediaItem> items) {
        this.n4Service = service;
        this.n4Items = Collections.unmodifiableList(items);
    }

    @NonNull
    public N4StreamingService getService() {
        return n4Service;
    }

    /** Empty while the titles are loading. */
    @NonNull
    public List<N4MediaItem> getItems() {
        return n4Items;
    }
}
