package com.example.netmirror4.data.repository;

import android.util.LruCache;

import androidx.annotation.MainThread;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.util.Consumer;

import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.model.N4StreamingService;
import com.example.netmirror4.data.remote.N4RetrofitClient;
import com.example.netmirror4.data.remote.N4TmdbApiService;
import com.example.netmirror4.data.remote.dto.N4TmdbWatchProviders;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Picks the service badge for a title from TMDB's watch providers (JustWatch data).
 * Asked per card as cards appear, so titles nobody scrolls to cost nothing. Answers are kept
 * in memory, and cards asking about the same title share one request. Main thread only.
 */
public final class N4WatchProviderRepository {

    private static final int N4_CACHE_SIZE = 500;

    private static N4WatchProviderRepository n4Instance;

    private final N4TmdbApiService n4Api;
    private final LruCache<String, N4Choice> n4Cache = new LruCache<>(N4_CACHE_SIZE);
    private final Map<String, List<Consumer<N4StreamingService>>> n4Waiting = new HashMap<>();

    private N4WatchProviderRepository() {
        n4Api = N4RetrofitClient.getApiService();
    }

    @NonNull
    public static synchronized N4WatchProviderRepository getInstance() {
        if (n4Instance == null) {
            n4Instance = new N4WatchProviderRepository();
        }
        return n4Instance;
    }

    /**
     * Finds where to watch {@code item} in {@code region} and passes the service to show to
     * {@code onFound}, preferring the user's {@code picked} services. Calls back right away when
     * the answer is cached; never calls back when there's nothing to show or the request fails.
     */
    @MainThread
    public void findService(@NonNull N4MediaItem item, @NonNull String region,
                            @NonNull List<N4StreamingService> picked,
                            @NonNull Consumer<N4StreamingService> onFound) {
        String key = region + '|' + signature(picked) + '|' + item.getKey();
        N4Choice cached = n4Cache.get(key);
        if (cached != null) {
            if (cached.n4Service != null) {
                onFound.accept(cached.n4Service);
            }
            return;
        }
        List<Consumer<N4StreamingService>> callbacks = n4Waiting.get(key);
        if (callbacks != null) {
            callbacks.add(onFound);
            return;
        }
        callbacks = new ArrayList<>();
        callbacks.add(onFound);
        n4Waiting.put(key, callbacks);

        String type = item.isTvShow() ? N4TmdbApiService.N4_TV : N4TmdbApiService.N4_MOVIE;
        n4Api.watchProviders(type, item.getTmdbId()).enqueue(new Callback<N4TmdbWatchProviders>() {
            @Override
            public void onResponse(@NonNull Call<N4TmdbWatchProviders> call,
                                   @NonNull Response<N4TmdbWatchProviders> response) {
                N4TmdbWatchProviders body = response.body();
                if (response.isSuccessful() && body != null) {
                    N4StreamingService service = N4WatchOptions.best(body.getRegion(region), picked);
                    n4Cache.put(key, new N4Choice(service));
                    deliver(key, service);
                } else {
                    // Not cached, so the next card showing this title asks again.
                    deliver(key, null);
                }
            }

            @Override
            public void onFailure(@NonNull Call<N4TmdbWatchProviders> call,
                                  @NonNull Throwable error) {
                deliver(key, null);
            }
        });
    }

    private void deliver(String key, @Nullable N4StreamingService service) {
        List<Consumer<N4StreamingService>> callbacks = n4Waiting.remove(key);
        if (service == null || callbacks == null) {
            return;
        }
        for (Consumer<N4StreamingService> callback : callbacks) {
            callback.accept(service);
        }
    }

    private static String signature(List<N4StreamingService> picked) {
        StringBuilder builder = new StringBuilder();
        for (N4StreamingService service : picked) {
            builder.append(service.getId()).append(',');
        }
        return builder.toString();
    }

    /** A cached answer; {@code service} is null when there's no badge to show. */
    private static final class N4Choice {
        @Nullable
        final N4StreamingService n4Service;

        N4Choice(@Nullable N4StreamingService service) {
            this.n4Service = service;
        }
    }
}
