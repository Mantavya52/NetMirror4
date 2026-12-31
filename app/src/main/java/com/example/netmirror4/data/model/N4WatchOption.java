package com.example.netmirror4.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.example.netmirror4.R;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** One service a title can be watched on, and how (subscription, free, rent, buy). */
public final class N4WatchOption {

    /** TMDB's monetization groups. */
    public enum N4Offer { SUBSCRIPTION, FREE, ADS, RENT, BUY }

    public final N4StreamingService n4Service;
    public final Set<N4Offer> n4Offers;

    public N4WatchOption(@NonNull N4StreamingService service, @NonNull Set<N4Offer> offers) {
        this.n4Service = service;
        this.n4Offers = Collections.unmodifiableSet(EnumSet.copyOf(offers));
    }

    /** Watched without paying extra (free, with ads). */
    public boolean isFree() {
        return n4Offers.contains(N4Offer.FREE) || n4Offers.contains(N4Offer.ADS);
    }

    public boolean isSubscription() {
        return n4Offers.contains(N4Offer.SUBSCRIPTION);
    }

    /** "Subscription", "Free", "Rent", "Buy", "Rent/Buy" or "Multiple". */
    @StringRes
    public int getLabelRes() {
        boolean free = isFree();
        boolean subscription = isSubscription();
        boolean rent = n4Offers.contains(N4Offer.RENT);
        boolean buy = n4Offers.contains(N4Offer.BUY);
        int kinds = (free ? 1 : 0) + (subscription ? 1 : 0) + (rent || buy ? 1 : 0);
        if (kinds > 1) {
            return R.string.n4_offer_multiple;
        }
        if (subscription) {
            return R.string.n4_offer_subscription;
        }
        if (free) {
            return R.string.n4_offer_free;
        }
        if (rent && buy) {
            return R.string.n4_offer_rent_buy;
        }
        return rent ? R.string.n4_offer_rent : R.string.n4_offer_buy;
    }
}
