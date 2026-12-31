package com.example.netmirror4.data.repository;

import android.graphics.Color;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4ServiceSection;
import com.example.netmirror4.data.model.N4StreamingService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Source of streaming services grouped into sections, matching the order in the reference app.
 * Local data for now (placeholder badges instead of real logos).
 */
public final class N4ServiceRepository {

    private static final String N4_WHITE = "#FFFFFF";
    private static final String N4_BLACK = "#000000";

    private static N4ServiceRepository n4Instance;

    private final List<N4ServiceSection> n4Sections;

    private N4ServiceRepository() {
        n4Sections = Collections.unmodifiableList(Arrays.asList(
                new N4ServiceSection(R.string.n4_section_popular, popular()),
                new N4ServiceSection(R.string.n4_section_free, free()),
                new N4ServiceSection(R.string.n4_section_subscription, subscription()),
                new N4ServiceSection(R.string.n4_section_tv_everywhere, tvEverywhere())
        ));
    }

    @NonNull
    public static synchronized N4ServiceRepository getInstance() {
        if (n4Instance == null) {
            n4Instance = new N4ServiceRepository();
        }
        return n4Instance;
    }

    @NonNull
    public List<N4ServiceSection> getSections() {
        return n4Sections;
    }

    /** First service with this exact display name (e.g. "Tubi (Free)"), or null. */
    @Nullable
    public N4StreamingService findByName(@NonNull String name) {
        for (N4ServiceSection section : n4Sections) {
            for (N4StreamingService service : section.getServices()) {
                if (service.getName().equals(name)) {
                    return service;
                }
            }
        }
        return null;
    }

    // region Section data

    private static List<N4StreamingService> popular() {
        List<N4StreamingService> list = new ArrayList<>();
        list.add(new N4StreamingService("free_bundle", "Free Services Bundle",
                "Over 2,000 shows and movies from services like FOX, CBS, ABC, Crackle, and More. May contain ads.",
                "FREE", Color.TRANSPARENT, Color.WHITE, true));
        list.add(svc("Netflix", "NETFLIX", "#E8E8E8", "#E50914"));
        list.add(svc("Prime Video", "prime video", "#1A242F", "#00A8E1"));
        list.add(svc("Hulu", "hulu", "#1CE783", N4_WHITE));
        list.add(svc("Disney+", "Disney+", "#0E5C6E", N4_WHITE));
        list.add(svc("HBO MAX", "HBO max", N4_BLACK, N4_WHITE));
        list.add(svc("Peacock Premium", "peacock", N4_BLACK, N4_WHITE));
        list.add(svc("Apple TV", "tv", N4_BLACK, N4_WHITE));
        list.add(svc("Paramount+", "Paramount+", "#0064FF", N4_WHITE));
        list.add(svc("Discovery+", "discovery+", "#14171A", N4_WHITE));
        list.add(svc("AMC+", "aMC+", "#0B2730", "#2CD5C4"));
        list.add(svc("Tubi (Free)", "tubi", "#7408FF", "#FFFF13"));
        list.add(svc("PlutoTV (Free)", "pluto tv", N4_BLACK, N4_WHITE));
        list.add(svc("Starz", "STARZ", N4_BLACK, N4_WHITE));
        list.add(svc("Freevee (Free)", "freevee", "#2A0F55", "#E7FF3F"));
        list.add(svc("fuboTV", "fubo", "#FA3D12", N4_WHITE));
        list.add(svc("Philo", "philo", "#14171A", N4_WHITE));
        list.add(svc("Angel Guild", "ANGEL", "#1C2A22", "#E7C26B"));
        list.add(svc("Fawesome", "FAWESOME", "#E5300E", N4_WHITE));
        return list;
    }

    private static List<N4StreamingService> free() {
        return Arrays.asList(
                svc("PlutoTV (Free)", "pluto tv", N4_BLACK, N4_WHITE),
                svc("Tubi (Free)", "tubi", "#7408FF", "#FFFF13"),
                svc("Crackle (Free)", "CRACKLE", "#FF6A1A", N4_WHITE),
                svc("Angel Studios (Free)", "ANGEL", "#14171A", N4_WHITE),
                svc("Crunchyroll (Free)", "crunchyroll", "#F78C25", N4_WHITE),
                svc("Freevee (Free)", "freevee", "#2A0F55", "#E7FF3F"),
                svc("Peacock (Free)", "peacock", N4_BLACK, N4_WHITE),
                svc("Plex (Free)", "plex", N4_BLACK, N4_WHITE),
                svc("Fandango at Home", "FANDANGO", "#14171A", "#3F8CFF"),
                svc("Cineverse (Free)", "CINEVERSE", "#0B1B4A", N4_WHITE),
                svc("The Roku Channel (Free)", "Roku", "#662D91", N4_WHITE),
                svc("PBS (Free)", "PBS", "#2638C4", N4_WHITE),
                svc("The CW (Free)", "CW", "#2AADA5", N4_WHITE),
                svc("CBS (Free)", "CBS", N4_WHITE, "#0B5FE0"),
                svc("YouTube (Free)", "YouTube", "#FF0000", N4_WHITE),
                svc("Fawesome", "FAWESOME", "#E5300E", N4_WHITE)
        );
    }

    private static List<N4StreamingService> subscription() {
        return Arrays.asList(
                svc("FOX ONE", "FOX ONE", N4_BLACK, N4_WHITE),
                svc("AcornTV", "Acorn tv", "#0E3B33", N4_WHITE),
                svc("AMC+", "aMC+", "#0B2730", "#2CD5C4"),
                svc("Apple TV", "tv", N4_BLACK, N4_WHITE),
                svc("BET+", "BET+", "#B00FD6", N4_BLACK),
                svc("BritBox", "britbox", "#1A6E8A", N4_WHITE),
                svc("Cinemax", "CINEMAX", N4_WHITE, N4_BLACK),
                svc("Cineverse", "CINEVERSE", "#0B1B4A", N4_WHITE),
                svc("The Criterion Channel", "CRITERION", N4_BLACK, N4_WHITE),
                svc("Crunchyroll Premium", "crunchyroll", "#F78C25", N4_WHITE),
                svc("Disney+", "Disney+", "#0E5C6E", N4_WHITE),
                svc("Discovery+", "discovery+", "#14171A", N4_WHITE),
                svc("Fandor", "FANDOR", N4_BLACK, N4_WHITE),
                svc("fuboTV", "fubo", "#FA3D12", N4_WHITE),
                svc("Funimation", "funimation", "#5B2E9F", N4_WHITE),
                svc("Hallmark+", "Hallmark+", N4_WHITE, "#5B2A86"),
                svc("HBO MAX", "HBO max", N4_BLACK, N4_WHITE),
                svc("MGM+", "MGM+", N4_BLACK, "#C9A65A"),
                svc("Hoopla", "hoopla", "#1E6FD9", N4_WHITE),
                svc("Hulu", "hulu", "#1CE783", N4_WHITE),
                svc("Netflix", "NETFLIX", "#E8E8E8", "#E50914"),
                svc("Kanopy", "kanopy", N4_BLACK, "#E5443A"),
                svc("Mubi", "MUBI", "#0A1FA0", N4_WHITE),
                svc("Netflix with Ads", "NETFLIX", "#E8E8E8", "#E50914"),
                svc("DIRECTV STREAM", "DIRECTV", N4_WHITE, "#0B5FE0"),
                svc("Peacock Premium", "peacock", N4_BLACK, N4_WHITE),
                svc("Paramount+", "Paramount+", "#0064FF", N4_WHITE),
                svc("Paramount+ Premium", "Paramount+", "#14171A", N4_WHITE),
                svc("Philo", "philo", "#14171A", N4_WHITE),
                svc("Prime Video", "prime video", "#1A242F", "#00A8E1"),
                svc("Shudder", "SHUDDER", "#1E2C3A", "#E5141E"),
                svc("Starz", "STARZ", N4_BLACK, N4_WHITE),
                svc("TVision", "TVISION", "#14171A", "#E20074"),
                svc("IndieFlix", "indieflix", "#E53333", N4_WHITE),
                svc("YouTube Premium", "Premium", "#1E1E1E", N4_WHITE),
                svc("Sundance Now", "SUNDANCE", "#1E2A44", N4_WHITE),
                svc("Angel Guild", "ANGEL", "#1C2A22", "#E7C26B")
        );
    }

    private static List<N4StreamingService> tvEverywhere() {
        return Arrays.asList(
                svc("A&E", "A&E", "#0B5CB5", N4_WHITE),
                svc("ABC", "abc", "#4A2207", N4_WHITE),
                svc("Adult Swim", "[adult swim]", N4_BLACK, N4_WHITE),
                svc("AMC", "aMC", "#D9BD4A", "#1E1E1E"),
                svc("BBC America", "BBC AMERICA", "#1F4E5A", N4_WHITE),
                svc("BET", "BET", N4_BLACK, N4_WHITE),
                svc("Bravo", "Bravo", "#12B8E0", "#1E2C3A"),
                svc("Cartoon Network", "CN", N4_BLACK, N4_WHITE),
                svc("Comedy Central", "COMEDY", "#3A3A3A", "#F2D13A"),
                svc("DisneyNOW", "DisneyNOW", "#C8102E", N4_WHITE),
                svc("FXNOW", "FX", N4_BLACK, N4_WHITE),
                svc("FYI", "fyi,", "#146B55", N4_WHITE),
                svc("Hallmark", "Hallmark", "#1A7BFF", N4_WHITE),
                svc("History", "HISTORY", "#2A2220", N4_WHITE),
                svc("IFC", "IFC", "#7FDDE0", N4_WHITE),
                svc("Lifetime", "lifetime", "#E94B4B", N4_WHITE),
                svc("MTV", "MTV", "#FFF200", N4_BLACK),
                svc("NatGeo", "NATIONAL GEOGRAPHIC", N4_BLACK, N4_WHITE),
                svc("NBC", "NBC", "#2A2626", N4_WHITE),
                svc("Science Channel", "SCI", "#4DA3E0", N4_WHITE),
                svc("Sundance", "SUNDANCE TV", "#9A9A9A", N4_WHITE),
                svc("Syfy", "SYFY", "#DDFF00", N4_BLACK),
                svc("TBS", "tbs", "#FFD400", N4_BLACK),
                svc("TLC", "TLC go", "#E61E2A", N4_WHITE),
                svc("TNT", "TNT", "#7FCDE0", N4_WHITE),
                svc("TruTV", "tru tv", "#1E1F6B", N4_WHITE),
                svc("TVLand", "TV LAND", "#1B4A5E", N4_WHITE),
                svc("USA", "usa", N4_BLACK, N4_WHITE),
                svc("VH1", "VH1", "#4B1466", N4_WHITE),
                svc("Viceland", "VICE", N4_BLACK, N4_WHITE),
                svc("Magnolia Network", "MAGNOLIA", "#EFEBDD", "#2A2A2A"),
                svc("Food Network", "food", "#E03A3E", N4_WHITE),
                svc("HGTV", "HGTV", "#20B5C9", N4_WHITE),
                svc("TCM", "TCM", "#0B3A63", N4_WHITE),
                svc("Travel Channel", "Trvl", "#3B0E2E", "#F5B21B")
        );
    }

    // endregion

    /** Builds a regular service with a flat badge colour (hex strings). */
    private static N4StreamingService svc(String name, String label, String bgHex, String fgHex) {
        String id = name.toLowerCase(Locale.US).replaceAll("[^a-z0-9]+", "_");
        return new N4StreamingService(id, name, null, label,
                Color.parseColor(bgHex), Color.parseColor(fgHex), false);
    }
}
