package com.example.netmirror4.ui.common;

import androidx.annotation.NonNull;

import java.util.Locale;

/** Initials shown on a person's round avatar until (or instead of) their photo. */
public final class N4Initials {

    private N4Initials() {
    }

    /** "Tom Cruise" -> "TC", "Zendaya" -> "Z". */
    @NonNull
    public static String of(@NonNull String name) {
        String[] parts = name.trim().split("\\s+");
        StringBuilder initials = new StringBuilder();
        if (parts.length > 0 && !parts[0].isEmpty()) {
            initials.appendCodePoint(parts[0].codePointAt(0));
        }
        if (parts.length > 1) {
            initials.appendCodePoint(parts[parts.length - 1].codePointAt(0));
        }
        return initials.toString().toUpperCase(Locale.getDefault());
    }
}
