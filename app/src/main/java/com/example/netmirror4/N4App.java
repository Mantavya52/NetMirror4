package com.example.netmirror4;

import android.app.Application;

import androidx.core.content.ContextCompat;

import com.example.netmirror4.data.local.N4UserPreferences;
import com.example.netmirror4.data.remote.N4RetrofitClient;
import com.example.netmirror4.data.repository.N4LibraryRepository;
import com.example.netmirror4.notifications.N4Notifications;
import com.example.netmirror4.notifications.N4UpdatesWorker;

/** Sets up the on-phone stores, the HTTP cache and the daily notification check. */
public class N4App extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        N4UserPreferences.init(this);
        N4LibraryRepository.init(this);
        N4RetrofitClient.init(this);
        N4Notifications.createChannels(ContextCompat.getContextForLanguage(this));
        N4UpdatesWorker.schedule(this);
    }
}
