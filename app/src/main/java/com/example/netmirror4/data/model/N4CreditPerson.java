package com.example.netmirror4.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/** A person in a list row: cast & crew on a title, or a Cast & Crew search result. */
public final class N4CreditPerson {

    public final int n4PersonId;
    public final String n4Name;
    @Nullable
    public final String n4ProfilePath;
    /** Second line: the role they played, their job, or what they're known for. */
    @Nullable
    public final String n4Subtitle;

    public N4CreditPerson(int personId, @NonNull String name, @Nullable String profilePath,
                        @Nullable String subtitle) {
        this.n4PersonId = personId;
        this.n4Name = name;
        this.n4ProfilePath = profilePath;
        this.n4Subtitle = subtitle;
    }
}
