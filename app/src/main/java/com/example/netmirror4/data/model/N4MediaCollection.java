package com.example.netmirror4.data.model;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;

/** A curated group of titles ("Best Sci-Fi", "Female Directors", ...). */
public final class N4MediaCollection {

    private final String n4Id;
    private final String n4Name;
    @ColorInt
    private final int n4Tint;

    public N4MediaCollection(@NonNull String id, @NonNull String name, @ColorInt int tint) {
        this.n4Id = id;
        this.n4Name = name;
        this.n4Tint = tint;
    }

    @NonNull
    public String getId() {
        return n4Id;
    }

    @NonNull
    public String getName() {
        return n4Name;
    }

    /** Card colour (the reference app tints the collection artwork with it). */
    @ColorInt
    public int getTint() {
        return n4Tint;
    }
}
