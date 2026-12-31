package com.example.netmirror4.data.remote;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.netmirror4.BuildConfig;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Cache;
import okhttp3.CacheControl;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Singleton Retrofit client for TMDB.
 *
 * Requests go to the NetMirror4 Cloudflare Worker (BuildConfig.TMDB_BASE_URL), which adds
 * the TMDB API key server-side, so the app itself never holds the key.
 * Answers are kept in an on-phone HTTP cache for as long as the Worker allows, and when the
 * phone is offline the last copy (up to a week old) is shown instead of an error.
 */
public final class N4RetrofitClient {

    private static final long N4_CACHE_BYTES = 30L * 1024 * 1024;
    private static final int N4_OFFLINE_MAX_STALE_DAYS = 7;

    @Nullable
    private static File n4CacheDir;
    private static volatile N4TmdbApiService n4ApiService;

    private N4RetrofitClient() {
    }

    /** Call once from Application.onCreate so the HTTP cache has a folder. */
    public static void init(@NonNull Context context) {
        n4CacheDir = new File(context.getApplicationContext().getCacheDir(), "http");
    }

    public static N4TmdbApiService getApiService() {
        if (n4ApiService == null) {
            synchronized (N4RetrofitClient.class) {
                if (n4ApiService == null) {
                    OkHttpClient.Builder client = new OkHttpClient.Builder()
                            .addInterceptor(new N4OfflineFallback());
                    if (n4CacheDir != null) {
                        client.cache(new Cache(n4CacheDir, N4_CACHE_BYTES));
                    }
                    Retrofit retrofit = new Retrofit.Builder()
                            .baseUrl(BuildConfig.TMDB_BASE_URL)
                            .client(client.build())
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();
                    n4ApiService = retrofit.create(N4TmdbApiService.class);
                }
            }
        }
        return n4ApiService;
    }

    /** When the network fails, answers from the cache even if the copy has expired. */
    private static final class N4OfflineFallback implements Interceptor {
        @NonNull
        @Override
        public Response intercept(@NonNull Chain chain) throws IOException {
            Request request = chain.request();
            try {
                return chain.proceed(request);
            } catch (IOException networkError) {
                if (chain.call().isCanceled()) {
                    throw networkError;
                }
                Request cachedOnly = request.newBuilder()
                        .cacheControl(new CacheControl.Builder()
                                .onlyIfCached()
                                .maxStale(N4_OFFLINE_MAX_STALE_DAYS, TimeUnit.DAYS)
                                .build())
                        .build();
                Response cached = chain.proceed(cachedOnly);
                if (cached.isSuccessful()) {
                    return cached;
                }
                cached.close();
                throw networkError;
            }
        }
    }
}
