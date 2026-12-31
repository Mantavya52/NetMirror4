package com.example.netmirror4.ui.discover;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.example.netmirror4.data.model.N4Country;
import com.example.netmirror4.data.model.N4DiscoverRail;
import com.example.netmirror4.data.model.N4MediaCollection;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.model.N4Person;
import com.example.netmirror4.data.model.N4ServiceShowcase;
import com.example.netmirror4.data.model.N4StreamingService;

import java.util.List;

/**
 * One section of the Discover list. Each nested type maps to one view type in N4DiscoverAdapter.
 * Sections are immutable: when data arrives the ViewModel publishes a new item, and
 * {@link #getKey()} / {@link #hasSameContent} let the adapter update just that section.
 */
public abstract class N4DiscoverItem {

    public static final int N4_TYPE_SERVICES_HEADER = 0;
    public static final int N4_TYPE_LINK = 1;
    public static final int N4_TYPE_RAIL = 2;
    public static final int N4_TYPE_PEOPLE = 3;
    public static final int N4_TYPE_SHOWCASES = 4;
    public static final int N4_TYPE_COLLECTIONS = 5;
    public static final int N4_TYPE_PROMO = 6;
    public static final int N4_TYPE_ERROR = 7;

    private N4DiscoverItem() {
    }

    public abstract int getType();

    /** Stays the same for a section while its content changes (e.g. loading -> loaded). */
    @NonNull
    public abstract String getKey();

    /**
     * True when both show the same thing. Lists are compared by reference: the ViewModel
     * creates a new list only when a section's data changes.
     */
    public abstract boolean hasSameContent(@NonNull N4DiscoverItem other);

    /** "Browse Your Services" title, country flag and the picked-service badges. */
    public static final class N4ServicesHeader extends N4DiscoverItem {
        public final List<N4StreamingService> n4Services;
        public final N4Country n4Country;

        public N4ServicesHeader(@NonNull List<N4StreamingService> services, @NonNull N4Country country) {
            this.n4Services = services;
            this.n4Country = country;
        }

        @Override
        public int getType() {
            return N4_TYPE_SERVICES_HEADER;
        }

        @NonNull
        @Override
        public String getKey() {
            return "services";
        }

        @Override
        public boolean hasSameContent(@NonNull N4DiscoverItem other) {
            return other instanceof N4ServicesHeader
                    && n4Services == ((N4ServicesHeader) other).n4Services
                    && n4Country == ((N4ServicesHeader) other).n4Country;
        }
    }

    /** "Movies" / "TV Shows" / "Recently Added to Services" row. */
    public static final class N4Link extends N4DiscoverItem {
        @DrawableRes
        public final int n4IconRes;
        @StringRes
        public final int n4TitleRes;

        public N4Link(@DrawableRes int iconRes, @StringRes int titleRes) {
            this.n4IconRes = iconRes;
            this.n4TitleRes = titleRes;
        }

        @Override
        public int getType() {
            return N4_TYPE_LINK;
        }

        @NonNull
        @Override
        public String getKey() {
            return "link:" + n4TitleRes;
        }

        @Override
        public boolean hasSameContent(@NonNull N4DiscoverItem other) {
            return other instanceof N4Link
                    && n4IconRes == ((N4Link) other).n4IconRes
                    && n4TitleRes == ((N4Link) other).n4TitleRes;
        }
    }

    /** Titled row of poster cards with "View All". Shows placeholder cards while loading. */
    public static final class N4Rail extends N4DiscoverItem {
        public final N4DiscoverRail n4Rail;
        public final List<N4MediaItem> n4Items;
        public final boolean n4Loading;

        public N4Rail(@NonNull N4DiscoverRail rail, @NonNull List<N4MediaItem> items, boolean loading) {
            this.n4Rail = rail;
            this.n4Items = items;
            this.n4Loading = loading;
        }

        @StringRes
        public int getTitleRes() {
            return n4Rail.getTitleRes();
        }

        @Override
        public int getType() {
            return N4_TYPE_RAIL;
        }

        @NonNull
        @Override
        public String getKey() {
            return "rail:" + n4Rail.name();
        }

        @Override
        public boolean hasSameContent(@NonNull N4DiscoverItem other) {
            return other instanceof N4Rail
                    && n4Rail == ((N4Rail) other).n4Rail
                    && n4Loading == ((N4Rail) other).n4Loading
                    && n4Items == ((N4Rail) other).n4Items;
        }
    }

    /** "Popular Actors & Directors" two-row grid. Shows placeholder cards while loading. */
    public static final class N4People extends N4DiscoverItem {
        @StringRes
        public final int n4TitleRes;
        public final List<N4Person> n4People;
        public final boolean n4Loading;

        public N4People(@StringRes int titleRes, @NonNull List<N4Person> people, boolean loading) {
            this.n4TitleRes = titleRes;
            this.n4People = people;
            this.n4Loading = loading;
        }

        @Override
        public int getType() {
            return N4_TYPE_PEOPLE;
        }

        @NonNull
        @Override
        public String getKey() {
            return "people";
        }

        @Override
        public boolean hasSameContent(@NonNull N4DiscoverItem other) {
            return other instanceof N4People
                    && n4TitleRes == ((N4People) other).n4TitleRes
                    && n4Loading == ((N4People) other).n4Loading
                    && n4People == ((N4People) other).n4People;
        }
    }

    /** "Browse by Service" cards. While loading, the cards have empty poster slots. */
    public static final class N4Showcases extends N4DiscoverItem {
        @StringRes
        public final int n4TitleRes;
        public final List<N4ServiceShowcase> n4Showcases;
        public final boolean n4Loading;

        public N4Showcases(@StringRes int titleRes, @NonNull List<N4ServiceShowcase> showcases,
                         boolean loading) {
            this.n4TitleRes = titleRes;
            this.n4Showcases = showcases;
            this.n4Loading = loading;
        }

        @Override
        public int getType() {
            return N4_TYPE_SHOWCASES;
        }

        @NonNull
        @Override
        public String getKey() {
            return "showcases";
        }

        @Override
        public boolean hasSameContent(@NonNull N4DiscoverItem other) {
            return other instanceof N4Showcases
                    && n4TitleRes == ((N4Showcases) other).n4TitleRes
                    && n4Loading == ((N4Showcases) other).n4Loading
                    && n4Showcases == ((N4Showcases) other).n4Showcases;
        }
    }

    /** "Featured Collections" cards. */
    public static final class N4FeaturedCollections extends N4DiscoverItem {
        @StringRes
        public final int n4TitleRes;
        public final List<N4MediaCollection> n4Collections;

        public N4FeaturedCollections(@StringRes int titleRes,
                                   @NonNull List<N4MediaCollection> collections) {
            this.n4TitleRes = titleRes;
            this.n4Collections = collections;
        }

        @Override
        public int getType() {
            return N4_TYPE_COLLECTIONS;
        }

        @NonNull
        @Override
        public String getKey() {
            return "collections";
        }

        @Override
        public boolean hasSameContent(@NonNull N4DiscoverItem other) {
            return other instanceof N4FeaturedCollections
                    && n4TitleRes == ((N4FeaturedCollections) other).n4TitleRes
                    && n4Collections == ((N4FeaturedCollections) other).n4Collections;
        }
    }

    /** Search Party / Roulette card. */
    public static final class N4Promo extends N4DiscoverItem {
        @DrawableRes
        public final int n4IconRes;
        @StringRes
        public final int n4TitleRes;
        @StringRes
        public final int n4BodyRes;
        @StringRes
        public final int n4ButtonRes;

        public N4Promo(@DrawableRes int iconRes, @StringRes int titleRes,
                     @StringRes int bodyRes, @StringRes int buttonRes) {
            this.n4IconRes = iconRes;
            this.n4TitleRes = titleRes;
            this.n4BodyRes = bodyRes;
            this.n4ButtonRes = buttonRes;
        }

        @Override
        public int getType() {
            return N4_TYPE_PROMO;
        }

        @NonNull
        @Override
        public String getKey() {
            return "promo:" + n4TitleRes;
        }

        @Override
        public boolean hasSameContent(@NonNull N4DiscoverItem other) {
            return other instanceof N4Promo
                    && n4IconRes == ((N4Promo) other).n4IconRes
                    && n4TitleRes == ((N4Promo) other).n4TitleRes
                    && n4BodyRes == ((N4Promo) other).n4BodyRes
                    && n4ButtonRes == ((N4Promo) other).n4ButtonRes;
        }
    }

    /** "Couldn't load" message with Retry, shown where the first failed section would be. */
    public static final class N4LoadError extends N4DiscoverItem {
        @Override
        public int getType() {
            return N4_TYPE_ERROR;
        }

        @NonNull
        @Override
        public String getKey() {
            return "error";
        }

        @Override
        public boolean hasSameContent(@NonNull N4DiscoverItem other) {
            return other instanceof N4LoadError;
        }
    }
}
