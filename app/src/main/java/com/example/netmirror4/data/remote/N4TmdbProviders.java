package com.example.netmirror4.data.remote;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Maps TMDB watch-provider ids (US list, checked 2026-12-26) to the service names used in
 * N4ServiceRepository, so a title's offers can be shown with the app's service badges.
 * Providers the app has no badge for (Google Play, Amazon Video rentals, ...) are left out.
 * Amazon / Apple TV / Roku "channels" map to the service they resell.
 */
public final class N4TmdbProviders {

    private static final Map<Integer, String> N4_NAMES = new HashMap<>();
    /** Names to use instead when the offer is free / free with ads. */
    private static final Map<Integer, String> N4_FREE_NAMES = new HashMap<>();
    /** Service name -> its TMDB provider ids. */
    private static final Map<String, List<Integer>> N4_IDS = new HashMap<>();
    /** Providers that only offer free titles: the "Free Services Bundle" stands for these. */
    private static final List<Integer> N4_FREE_PROVIDERS = Collections.unmodifiableList(
            java.util.Arrays.asList(73, 300, 613, 538, 207, 209, 83, 235, 2409));

    static {
        // Popular / subscription
        map("Netflix", 8, 175);
        map("Netflix with Ads", 1796);
        map("Prime Video", 9, 119, 2100); // 119: AU, CA, NZ, ...
        map("Hulu", 15);
        map("Disney+", 337);
        map("HBO MAX", 1899, 1825);
        map("Peacock Premium", 386, 387, 2553);
        map("Apple TV", 350, 2, 2243);
        map("Paramount+", 2616, 582, 633, 1853);
        map("Paramount+ Premium", 2303);
        map("Discovery+", 520, 584);
        map("AMC+", 526, 528, 635, 1854);
        map("Starz", 43, 634, 1794, 1855);
        map("fuboTV", 257);
        map("Philo", 2383);
        map("FOX ONE", 2545, 2554);
        map("AcornTV", 87, 196, 2034);
        map("BritBox", 151, 197, 1852);
        map("Cinemax", 289, 2061);
        map("The Criterion Channel", 258);
        map("Fandor", 25, 199);
        map("Hallmark+", 290, 2058);
        map("MGM+", 34, 583, 636);
        map("Hoopla", 212);
        map("Kanopy", 191);
        map("Mubi", 11, 201);
        map("Shudder", 99, 204, 2049);
        map("IndieFlix", 368);
        map("YouTube Premium", 188);
        map("Sundance Now", 143, 205, 2048);
        map("Crunchyroll Premium", 283, 1968);
        map("Angel Guild", 1956);
        map("Cineverse", 1957, 2704);
        map("Fandango at Home", 7, 332);

        // Free
        map("Tubi (Free)", 73);
        map("PlutoTV (Free)", 300);
        map("Freevee (Free)", 613);
        map("Plex (Free)", 538);
        map("The Roku Channel (Free)", 207);
        map("PBS (Free)", 209);
        map("The CW (Free)", 83);
        map("YouTube (Free)", 235);
        map("Fawesome", 2409);
        mapFree("Crunchyroll (Free)", 283);
        mapFree("Angel Studios (Free)", 1956);
        mapFree("Cineverse (Free)", 1957);

        // TV Everywhere channels
        map("A&E", 156);
        map("ABC", 148);
        map("Adult Swim", 318);
        map("AMC", 80);
        map("BBC America", 397);
        map("Bravo", 365);
        map("DisneyNOW", 508);
        map("FXNOW", 123);
        map("FYI", 1962);
        map("History", 155);
        map("Lifetime", 157);
        map("NatGeo", 1964);
        map("NBC", 79);
        map("Science Channel", 411);
        map("TBS", 506);
        map("TLC", 412);
        map("TNT", 363);
        map("TruTV", 507);
        map("USA", 322);
        map("VH1", 422);
        map("Viceland", 458);
        map("Magnolia Network", 2417);
        map("Food Network", 366);
        map("HGTV", 406);
        map("TCM", 361);
        map("Travel Channel", 413);
    }

    private N4TmdbProviders() {
    }

    /**
     * The app's service name for a TMDB provider, or null when the app has no badge for it.
     *
     * @param freeOffer true when the title is offered free or free with ads by this provider
     */
    @Nullable
    public static String serviceName(int providerId, boolean freeOffer) {
        if (freeOffer) {
            String freeName = N4_FREE_NAMES.get(providerId);
            if (freeName != null) {
                return freeName;
            }
        }
        return N4_NAMES.get(providerId);
    }

    /** TMDB provider ids for one of the app's services; empty when TMDB doesn't list it. */
    @NonNull
    public static List<Integer> providerIds(@NonNull String serviceName) {
        List<Integer> ids = N4_IDS.get(serviceName);
        return ids != null ? Collections.unmodifiableList(ids) : Collections.emptyList();
    }

    /** TMDB ids of the free-only services (Tubi, Pluto TV, Freevee, Plex, Roku Channel, ...). */
    @NonNull
    public static List<Integer> freeProviderIds() {
        return N4_FREE_PROVIDERS;
    }

    private static void map(String serviceName, int... providerIds) {
        List<Integer> ids = new ArrayList<>(providerIds.length);
        for (int id : providerIds) {
            N4_NAMES.put(id, serviceName);
            ids.add(id);
        }
        N4_IDS.put(serviceName, ids);
    }

    /** A provider whose free offers have their own service entry, e.g. "Crunchyroll (Free)". */
    private static void mapFree(String serviceName, int providerId) {
        N4_FREE_NAMES.put(providerId, serviceName);
        N4_IDS.put(serviceName, Collections.singletonList(providerId));
    }
}
