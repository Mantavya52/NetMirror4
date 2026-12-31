package com.example.netmirror4.ui.discover;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.example.netmirror4.data.model.N4DiscoverRail;
import com.example.netmirror4.data.model.N4MediaCollection;
import com.example.netmirror4.data.model.N4Person;
import com.example.netmirror4.data.model.N4StreamingService;
import com.example.netmirror4.ui.common.N4PosterAdapter;

/** Every tap on the Discover list; handled by N4DiscoverFragment. */
interface N4DiscoverActions extends N4PosterAdapter.N4Listener {

    void onEditServices();

    void onEditCountry();

    /** "Movies", "TV Shows" or "Recently Added to Services". */
    void onLink(@StringRes int titleRes);

    void onViewAll(@NonNull N4DiscoverRail rail);

    void onPerson(@NonNull N4Person person);

    void onService(@NonNull N4StreamingService service);

    void onCollection(@NonNull N4MediaCollection collection);

    /** The Search Party or Roulette card's button. */
    void onPromo(@StringRes int titleRes, @NonNull View button);

    /** Loads the sections that failed again. */
    void onRetry();
}
