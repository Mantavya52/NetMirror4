package com.example.netmirror4.data.model;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * A streaming service / TV channel (Netflix, Hulu, ...).
 * Until real logos are added, the logo is drawn as a coloured badge using
 * {@link #getBadgeLabel()}, {@link #getBadgeColor()} and {@link #getBadgeTextColor()}.
 */
public final class N4StreamingService {

    private final String n4Id;
    private final String n4Name;
    @Nullable
    private final String n4Description;
    private final String n4BadgeLabel;
    @ColorInt
    private final int n4BadgeColor;
    @ColorInt
    private final int n4BadgeTextColor;
    private final boolean n4FreeBundle;

    public N4StreamingService(@NonNull String id,
                            @NonNull String name,
                            @Nullable String description,
                            @NonNull String badgeLabel,
                            @ColorInt int badgeColor,
                            @ColorInt int badgeTextColor,
                            boolean freeBundle) {
        this.n4Id = id;
        this.n4Name = name;
        this.n4Description = description;
        this.n4BadgeLabel = badgeLabel;
        this.n4BadgeColor = badgeColor;
        this.n4BadgeTextColor = badgeTextColor;
        this.n4FreeBundle = freeBundle;
    }

    @NonNull
    public String getId() {
        return n4Id;
    }

    @NonNull
    public String getName() {
        return n4Name;
    }

    /** Optional second line (only the "Free Services Bundle" has one). */
    @Nullable
    public String getDescription() {
        return n4Description;
    }

    @NonNull
    public String getBadgeLabel() {
        return n4BadgeLabel;
    }

    @ColorInt
    public int getBadgeColor() {
        return n4BadgeColor;
    }

    @ColorInt
    public int getBadgeTextColor() {
        return n4BadgeTextColor;
    }

    /** The "FREE" bundle uses a magenta gradient badge instead of a flat colour. */
    public boolean isFreeBundle() {
        return n4FreeBundle;
    }
}
