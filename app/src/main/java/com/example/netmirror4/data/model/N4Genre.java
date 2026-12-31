package com.example.netmirror4.data.model;

import androidx.annotation.NonNull;

/** A TMDB genre of one title ("Family", id 10751). */
public final class N4Genre {

    public final int n4Id;
    public final String n4Name;

    public N4Genre(int id, @NonNull String name) {
        this.n4Id = id;
        this.n4Name = name;
    }
}
