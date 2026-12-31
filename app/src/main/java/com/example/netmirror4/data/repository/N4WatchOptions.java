package com.example.netmirror4.data.repository;

import android.graphics.Color;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.netmirror4.data.model.N4StreamingService;
import com.example.netmirror4.data.model.N4WatchOption;
import com.example.netmirror4.data.remote.N4TmdbProviders;
import com.example.netmirror4.data.remote.dto.N4TmdbWatchProviders;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Turns TMDB's watch providers for one country (JustWatch data) into the app's services,
 * with the user's own services first.
 */
public final class N4WatchOptions {

    private static final int N4_GENERIC_BADGE = Color.parseColor("#3A3B60");
    private static final int N4_MAX_BADGE_CHARS = 10;

    private N4WatchOptions() {
    }

    /**
     * Every way to watch, one entry per service. Order: the user's services, then
     * subscription, free, rent and buy (TMDB already orders each group by priority).
     *
     * @param keepUnknown also list providers the app has no badge for, with a grey badge
     */
    @NonNull
    public static List<N4WatchOption> build(@Nullable N4TmdbWatchProviders.N4Region region,
                                          @NonNull List<N4StreamingService> picked,
                                          boolean keepUnknown) {
        if (region == null) {
            return Collections.emptyList();
        }
        Map<String, N4StreamingService> services = new LinkedHashMap<>();
        Map<String, Set<N4WatchOption.N4Offer>> offers = new LinkedHashMap<>();
        add(services, offers, region.getFlatrate(), N4WatchOption.N4Offer.SUBSCRIPTION, keepUnknown);
        add(services, offers, region.getAds(), N4WatchOption.N4Offer.ADS, keepUnknown);
        add(services, offers, region.getFree(), N4WatchOption.N4Offer.FREE, keepUnknown);
        add(services, offers, region.getRent(), N4WatchOption.N4Offer.RENT, keepUnknown);
        add(services, offers, region.getBuy(), N4WatchOption.N4Offer.BUY, keepUnknown);

        List<N4WatchOption> mine = new ArrayList<>();
        List<N4WatchOption> others = new ArrayList<>();
        for (Map.Entry<String, N4StreamingService> entry : services.entrySet()) {
            N4WatchOption option = new N4WatchOption(entry.getValue(), offers.get(entry.getKey()));
            if (isPicked(option, picked)) {
                mine.add(option);
            } else {
                others.add(option);
            }
        }
        mine.addAll(others);
        return mine;
    }

    /** The service to show on a poster: the first of {@link #build}, or null when none. */
    @Nullable
    public static N4StreamingService best(@Nullable N4TmdbWatchProviders.N4Region region,
                                        @NonNull List<N4StreamingService> picked) {
        List<N4WatchOption> options = build(region, picked, false);
        return options.isEmpty() ? null : options.get(0).n4Service;
    }

    /** True when the title is included with one of the user's services (or free with the bundle). */
    public static boolean isOnServices(@Nullable N4TmdbWatchProviders.N4Region region,
                                       @NonNull List<N4StreamingService> picked) {
        for (N4WatchOption option : build(region, picked, false)) {
            if (isPicked(option, picked) && (option.isSubscription() || option.isFree())) {
                return true;
            }
        }
        return false;
    }

    /** The user has this service, or it is free and they picked the free bundle. */
    public static boolean isPicked(@NonNull N4WatchOption option,
                                   @NonNull List<N4StreamingService> picked) {
        for (N4StreamingService service : picked) {
            if (service.getId().equals(option.n4Service.getId())
                    || (service.isFreeBundle() && option.isFree())) {
                return true;
            }
        }
        return false;
    }

    private static void add(Map<String, N4StreamingService> services,
                            Map<String, Set<N4WatchOption.N4Offer>> offers,
                            List<N4TmdbWatchProviders.N4Provider> providers,
                            N4WatchOption.N4Offer offer, boolean keepUnknown) {
        N4ServiceRepository repository = N4ServiceRepository.getInstance();
        boolean free = offer == N4WatchOption.N4Offer.FREE || offer == N4WatchOption.N4Offer.ADS;
        Set<Integer> seenProviders = new HashSet<>();
        for (N4TmdbWatchProviders.N4Provider provider : providers) {
            if (!seenProviders.add(provider.getProviderId())) {
                continue;
            }
            String name = N4TmdbProviders.serviceName(provider.getProviderId(), free);
            N4StreamingService service = name != null ? repository.findByName(name) : null;
            if (service == null && keepUnknown && provider.getProviderName() != null) {
                service = generic(provider.getProviderId(), provider.getProviderName());
            }
            if (service == null) {
                continue;
            }
            services.put(service.getId(), service);
            Set<N4WatchOption.N4Offer> set = offers.get(service.getId());
            if (set == null) {
                set = EnumSet.noneOf(N4WatchOption.N4Offer.class);
                offers.put(service.getId(), set);
            }
            set.add(offer);
        }
    }

    /** A provider the app has no badge for (e.g. DIRECTV STREAM): grey badge with its name. */
    private static N4StreamingService generic(int providerId, String providerName) {
        String label = providerName.length() <= N4_MAX_BADGE_CHARS ? providerName
                : providerName.split(" ")[0];
        return new N4StreamingService("tmdb_" + providerId, providerName, null,
                label.toUpperCase(Locale.getDefault()), N4_GENERIC_BADGE, Color.WHITE, false);
    }
}
