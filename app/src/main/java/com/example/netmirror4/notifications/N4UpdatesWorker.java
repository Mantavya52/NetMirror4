package com.example.netmirror4.notifications;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.netmirror4.R;
import com.example.netmirror4.data.local.N4UserPreferences;
import com.example.netmirror4.data.model.N4EpisodeInfo;
import com.example.netmirror4.data.model.N4LibraryEntry;
import com.example.netmirror4.data.model.N4StreamingService;
import com.example.netmirror4.data.remote.N4RetrofitClient;
import com.example.netmirror4.data.remote.N4TmdbApiService;
import com.example.netmirror4.data.remote.dto.N4TmdbDetails;
import com.example.netmirror4.data.remote.dto.N4TmdbWatchProviders;
import com.example.netmirror4.data.repository.N4LibraryRepository;
import com.example.netmirror4.data.repository.N4SelectionRepository;
import com.example.netmirror4.data.repository.N4WatchOptions;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;

import retrofit2.Response;

/**
 * Daily background check (the app has no server to push from):
 * - a tracked show has a newly aired episode -> "New Episode" notification;
 * - a To See movie became available on the user's services -> "To See Movie Available".
 * The first check of each title only records its state, so nothing old is announced.
 */
public class N4UpdatesWorker extends Worker {

    private static final String N4_WORK_NAME = "n4_daily-updates";
    /** An episode older than this when first noticed isn't announced as new. */
    private static final int N4_NEW_EPISODE_DAYS = 3;

    public N4UpdatesWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    /** Schedules the daily check once; later calls keep the existing schedule. */
    public static void schedule(@NonNull Context context) {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(N4UpdatesWorker.class,
                1, TimeUnit.DAYS)
                .setConstraints(constraints)
                .build();
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(N4_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP, request);
    }

    @NonNull
    @Override
    public Result doWork() {
        N4UserPreferences prefs = N4UserPreferences.getInstance();
        if (!prefs.isOnboarded()) {
            return Result.success();
        }
        N4LibraryRepository library = N4LibraryRepository.getInstance();
        N4SelectionRepository selection = N4SelectionRepository.getInstance();
        N4TmdbApiService api = N4RetrofitClient.getApiService();
        String region = selection.getRegion();
        List<N4StreamingService> picked = selection.getServices();

        int failures = 0;
        int checks = 0;
        for (N4LibraryEntry entry : library.getAll()) {
            try {
                if (entry.isTv() && entry.isTracked() && prefs.isPushNewEpisode()) {
                    checks++;
                    checkEpisodes(api, library, entry);
                } else if (!entry.isTv() && entry.isToSee() && !entry.isSeen()
                        && prefs.isPushToSee()) {
                    checks++;
                    checkAvailability(api, library, entry, region, picked);
                }
            } catch (IOException e) {
                failures++;
            }
        }
        return checks > 0 && failures == checks ? Result.retry() : Result.success();
    }

    private void checkEpisodes(N4TmdbApiService api, N4LibraryRepository library, N4LibraryEntry entry)
            throws IOException {
        Response<N4TmdbDetails> response = api.details(N4TmdbApiService.N4_TV, entry.getTmdbId(), null)
                .execute();
        N4TmdbDetails show = response.body();
        if (!response.isSuccessful() || show == null) {
            throw new IOException("HTTP " + response.code());
        }
        N4TmdbDetails.N4Episode last = show.getLastEpisodeToAir();
        if (last == null) {
            return;
        }
        String key = N4EpisodeInfo.keyOf(last.getSeasonNumber(), last.getEpisodeNumber());
        String notified = entry.getNotifiedEpisode();
        if (key.equals(notified)) {
            return;
        }
        LocalDate aired = N4EpisodeInfo.parseDate(last.getAirDate());
        boolean fresh = aired != null && !aired.isBefore(LocalDate.now().minusDays(N4_NEW_EPISODE_DAYS));
        if (notified != null && fresh) {
            Context context = ContextCompat.getContextForLanguage(getApplicationContext());
            N4Notifications.show(context, entry.toMediaItem(),
                    context.getString(R.string.n4_notification_new_episode_title, entry.getTitle()),
                    context.getString(R.string.n4_notification_new_episode_text,
                            last.getSeasonNumber(), last.getEpisodeNumber()));
        }
        library.updateExisting(entry.getKey(), e -> e.setNotifiedEpisode(key));
    }

    private void checkAvailability(N4TmdbApiService api, N4LibraryRepository library,
                                   N4LibraryEntry entry, String region,
                                   List<N4StreamingService> picked) throws IOException {
        Response<N4TmdbWatchProviders> response =
                api.watchProviders(N4TmdbApiService.N4_MOVIE, entry.getTmdbId()).execute();
        N4TmdbWatchProviders providers = response.body();
        if (!response.isSuccessful() || providers == null) {
            throw new IOException("HTTP " + response.code());
        }
        boolean available = N4WatchOptions.isOnServices(providers.getRegion(region), picked);
        Boolean before = entry.getAvailableOnServices();
        if (before != null && !before && available) {
            Context context = ContextCompat.getContextForLanguage(getApplicationContext());
            N4Notifications.show(context, entry.toMediaItem(),
                    context.getString(R.string.n4_notification_available_title),
                    context.getString(R.string.n4_notification_available_text, entry.getTitle()));
        }
        if (before == null || before != available) {
            library.updateExisting(entry.getKey(), e -> e.setAvailableOnServices(available));
        }
    }
}
