package com.example.netmirror4.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Where a title can be watched, per country ({@code /movie/{id}/watch/providers}).
 * TMDB gets this data from JustWatch, which has to be credited in the app.
 */
public final class N4TmdbWatchProviders {

    @SerializedName("results")
    private Map<String, N4Region> n4Results;

    /** Offers in one country (ISO 3166-1 code such as "US"), or null when there are none. */
    @Nullable
    public N4Region getRegion(@NonNull String countryCode) {
        return n4Results != null ? n4Results.get(countryCode) : null;
    }

    /** Offers in one country, grouped by how they are paid for. */
    public static final class N4Region {

        /** TMDB page listing every way to watch the title in this country (links to each service). */
        @SerializedName("link")
        private String n4Link;

        /** Subscription services. */
        @SerializedName("flatrate")
        private List<N4Provider> n4Flatrate;

        /** Free without ads (often library services). */
        @SerializedName("free")
        private List<N4Provider> n4Free;

        /** Free with ads. */
        @SerializedName("ads")
        private List<N4Provider> n4Ads;

        @SerializedName("rent")
        private List<N4Provider> n4Rent;

        @SerializedName("buy")
        private List<N4Provider> n4Buy;

        @androidx.annotation.Nullable
        public String getLink() {
            return n4Link;
        }

        @NonNull
        public List<N4Provider> getFlatrate() {
            return orEmpty(n4Flatrate);
        }

        @NonNull
        public List<N4Provider> getFree() {
            return orEmpty(n4Free);
        }

        @NonNull
        public List<N4Provider> getAds() {
            return orEmpty(n4Ads);
        }

        @NonNull
        public List<N4Provider> getRent() {
            return orEmpty(n4Rent);
        }

        @NonNull
        public List<N4Provider> getBuy() {
            return orEmpty(n4Buy);
        }

        private static List<N4Provider> orEmpty(@Nullable List<N4Provider> list) {
            return list != null ? list : Collections.emptyList();
        }
    }

    /** A streaming service, store or channel. TMDB lists them by display priority. */
    public static final class N4Provider {

        @SerializedName("provider_id")
        private int n4ProviderId;

        @SerializedName("provider_name")
        private String n4ProviderName;

        public int getProviderId() {
            return n4ProviderId;
        }

        @Nullable
        public String getProviderName() {
            return n4ProviderName;
        }
    }
}
