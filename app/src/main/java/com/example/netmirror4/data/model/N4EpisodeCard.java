package com.example.netmirror4.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/** A row in Watch Next: a tracked show and its next (or upcoming) episode. */
public final class N4EpisodeCard {

    public final N4MediaItem n4Show;
    public final N4EpisodeInfo n4Episode;
    /** Where to watch it, preferring the user's services; null when unknown. */
    @Nullable
    public final N4StreamingService n4Service;

    public N4EpisodeCard(@NonNull N4MediaItem show, @NonNull N4EpisodeInfo episode,
                       @Nullable N4StreamingService service) {
        this.n4Show = show;
        this.n4Episode = episode;
        this.n4Service = service;
    }
}
