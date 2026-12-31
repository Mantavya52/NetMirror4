package com.example.netmirror4.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Everything the user picks that is kept on the phone: onboarding choices, the local account
 * (name, email) and the Settings switches. There is no server account.
 * Call {@link #init(Context)} once from Application.onCreate.
 */
public final class N4UserPreferences {

    private static final String N4_FILE = "n4_prefs";
    private static final String N4_KEY_ONBOARDED = "n4_onboarded";
    private static final String N4_KEY_COUNTRY = "n4_country";
    private static final String N4_KEY_SERVICES = "n4_services";
    private static final String N4_KEY_NAME = "n4_full_name";
    private static final String N4_KEY_EMAIL = "n4_email";
    private static final String N4_KEY_PUSH_TO_SEE = "n4_push_to_see";
    private static final String N4_KEY_PUSH_EPISODES = "n4_push_new_episode";
    /** New key: "watch_next_home" could be switched on by mistake, so its old value is ignored. */
    private static final String N4_KEY_WATCH_NEXT_HOME = "n4_watch_next_is_home";
    private static final String N4_KEY_SHOW_LIBRARY_IN_BROWSE = "n4_show_library_in_browse";
    private static final String N4_KEY_ONLY_ON_SERVICES = "n4_only_episodes_on_services";
    private static final String N4_KEY_ASKED_NOTIFICATIONS = "n4_asked_notifications";

    public static final String N4_DEFAULT_COUNTRY = "US";

    @Nullable
    private static N4UserPreferences n4Instance;

    private final SharedPreferences n4Prefs;
    /** Bumped whenever the country or the picked services change. */
    private final MutableLiveData<Integer> n4SelectionVersion = new MutableLiveData<>(0);

    private N4UserPreferences(Context context) {
        n4Prefs = context.getApplicationContext().getSharedPreferences(N4_FILE, Context.MODE_PRIVATE);
    }

    public static synchronized void init(@NonNull Context context) {
        if (n4Instance == null) {
            n4Instance = new N4UserPreferences(context);
        }
    }

    @NonNull
    public static N4UserPreferences getInstance() {
        if (n4Instance == null) {
            throw new IllegalStateException("N4UserPreferences.init() was not called");
        }
        return n4Instance;
    }

    // region Onboarding picks

    public boolean isOnboarded() {
        return n4Prefs.getBoolean(N4_KEY_ONBOARDED, false);
    }

    public void setOnboarded(boolean onboarded) {
        n4Prefs.edit().putBoolean(N4_KEY_ONBOARDED, onboarded).apply();
    }

    @NonNull
    public String getCountryCode() {
        String code = n4Prefs.getString(N4_KEY_COUNTRY, N4_DEFAULT_COUNTRY);
        return code != null ? code : N4_DEFAULT_COUNTRY;
    }

    public void setCountryCode(@NonNull String code) {
        n4Prefs.edit().putString(N4_KEY_COUNTRY, code).apply();
        bumpSelection();
    }

    /** Ids of the picked services (N4StreamingService.getId()). */
    @NonNull
    public Set<String> getServiceIds() {
        Set<String> ids = n4Prefs.getStringSet(N4_KEY_SERVICES, null);
        return ids != null ? Collections.unmodifiableSet(new HashSet<>(ids))
                : Collections.emptySet();
    }

    public void setServiceIds(@NonNull Set<String> ids) {
        n4Prefs.edit().putStringSet(N4_KEY_SERVICES, new HashSet<>(ids)).apply();
        bumpSelection();
    }

    /** Changes whenever the country or services change; screens reload when they see it. */
    @NonNull
    public LiveData<Integer> getSelectionVersion() {
        return n4SelectionVersion;
    }

    private void bumpSelection() {
        Integer current = n4SelectionVersion.getValue();
        n4SelectionVersion.setValue(current == null ? 1 : current + 1);
    }

    // endregion

    // region Local account

    @NonNull
    public String getFullName() {
        return n4Prefs.getString(N4_KEY_NAME, "");
    }

    public void setFullName(@NonNull String name) {
        n4Prefs.edit().putString(N4_KEY_NAME, name).apply();
    }

    @NonNull
    public String getEmail() {
        return n4Prefs.getString(N4_KEY_EMAIL, "");
    }

    public void setEmail(@NonNull String email) {
        n4Prefs.edit().putString(N4_KEY_EMAIL, email).apply();
    }

    // endregion

    // region Notifications (push only)

    public boolean isPushToSee() {
        return n4Prefs.getBoolean(N4_KEY_PUSH_TO_SEE, true);
    }

    public void setPushToSee(boolean push) {
        n4Prefs.edit().putBoolean(N4_KEY_PUSH_TO_SEE, push).apply();
    }

    public boolean isPushNewEpisode() {
        return n4Prefs.getBoolean(N4_KEY_PUSH_EPISODES, true);
    }

    public void setPushNewEpisode(boolean push) {
        n4Prefs.edit().putBoolean(N4_KEY_PUSH_EPISODES, push).apply();
    }

    public boolean wasNotificationPermissionAsked() {
        return n4Prefs.getBoolean(N4_KEY_ASKED_NOTIFICATIONS, false);
    }

    public void setNotificationPermissionAsked() {
        n4Prefs.edit().putBoolean(N4_KEY_ASKED_NOTIFICATIONS, true).apply();
    }

    // endregion

    // region Browse settings

    public boolean isWatchNextHome() {
        return n4Prefs.getBoolean(N4_KEY_WATCH_NEXT_HOME, false);
    }

    public void setWatchNextHome(boolean on) {
        n4Prefs.edit().putBoolean(N4_KEY_WATCH_NEXT_HOME, on).apply();
    }

    /** Off by default: seen, To See and tracked titles are hidden from browse lists. */
    public boolean isShowLibraryInBrowse() {
        return n4Prefs.getBoolean(N4_KEY_SHOW_LIBRARY_IN_BROWSE, false);
    }

    public void setShowLibraryInBrowse(boolean on) {
        n4Prefs.edit().putBoolean(N4_KEY_SHOW_LIBRARY_IN_BROWSE, on).apply();
    }

    /** On by default: Watch Next lists only episodes available on the user's services. */
    public boolean isOnlyEpisodesOnServices() {
        return n4Prefs.getBoolean(N4_KEY_ONLY_ON_SERVICES, true);
    }

    public void setOnlyEpisodesOnServices(boolean on) {
        n4Prefs.edit().putBoolean(N4_KEY_ONLY_ON_SERVICES, on).apply();
    }

    // endregion
}
