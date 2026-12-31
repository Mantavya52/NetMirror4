package com.example.netmirror4.ui.discover;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.util.Consumer;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4Country;
import com.example.netmirror4.data.model.N4DiscoverRail;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.model.N4Person;
import com.example.netmirror4.data.model.N4ServiceShowcase;
import com.example.netmirror4.data.model.N4StreamingService;
import com.example.netmirror4.data.repository.N4DiscoverRepository;
import com.example.netmirror4.data.repository.N4LoadCallback;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Builds the Discover sections, in the same order as the reference app, and loads their
 * content from TMDB. Every section loads on its own: it shows placeholders until its data
 * arrives, and is left out if it comes back empty. If any fail, one error with Retry shows.
 */
public class N4DiscoverViewModel extends ViewModel {

    private static final String N4_TAG = "N4DiscoverViewModel";

    private final N4DiscoverRepository n4Repository;
    private final MutableLiveData<List<N4DiscoverItem>> n4Items = new MutableLiveData<>();
    private final N4DiscoverItem.N4FeaturedCollections n4Collections;

    private N4DiscoverItem.N4ServicesHeader n4Header;
    /** Showcase cards with empty poster slots, shown while their titles load. */
    private List<N4ServiceShowcase> n4ShowcasePlaceholders = Collections.emptyList();
    private List<N4StreamingService> n4ShowcaseServices = Collections.emptyList();
    private String n4Region = "";
    /** Bumped on every reload; answers for an older load are dropped. */
    private int n4Generation;
    /** Country / services version the sections were loaded for. */
    private int n4LoadedVersion = -1;

    private final Map<N4DiscoverRail, N4Section<N4MediaItem>> n4Rails = new EnumMap<>(N4DiscoverRail.class);
    private N4Section<N4Person> n4People = N4Section.loading();
    private N4Section<N4ServiceShowcase> n4Showcases = N4Section.loading();
    private boolean n4Cleared;

    public N4DiscoverViewModel() {
        n4Repository = N4DiscoverRepository.getInstance();
        n4Collections = new N4DiscoverItem.N4FeaturedCollections(R.string.n4_discover_featured_collections,
                n4Repository.getFeaturedCollections());
    }

    /**
     * Loads every section for the picked country and services; called with the selection
     * version, so it reloads only when the user changed them.
     */
    public void loadFor(int selectionVersion) {
        if (selectionVersion == n4LoadedVersion) {
            return;
        }
        n4LoadedVersion = selectionVersion;
        n4Generation++;
        List<N4StreamingService> selectedServices = n4Repository.getSelectedServices();
        N4Country country = n4Repository.getSelectedCountry();
        n4Header = new N4DiscoverItem.N4ServicesHeader(selectedServices, country);

        n4ShowcaseServices = n4Repository.getShowcaseServices(selectedServices);
        List<N4ServiceShowcase> placeholders = new ArrayList<>();
        for (N4StreamingService service : n4ShowcaseServices) {
            placeholders.add(new N4ServiceShowcase(service, Collections.emptyList()));
        }
        n4ShowcasePlaceholders = Collections.unmodifiableList(placeholders);

        n4Region = country.getCode();
        for (N4DiscoverRail rail : N4DiscoverRail.values()) {
            loadRail(rail);
        }
        loadPeople();
        loadShowcases();

        publish();
    }

    /** Loads only the sections that failed again, e.g. once the phone is back online. */
    public void retry() {
        for (N4DiscoverRail rail : N4DiscoverRail.values()) {
            N4Section<N4MediaItem> section = n4Rails.get(rail);
            if (section != null && section.isFailed()) {
                loadRail(rail);
            }
        }
        if (n4People.isFailed()) {
            loadPeople();
        }
        if (n4Showcases.isFailed()) {
            loadShowcases();
        }
        publish();
    }

    private void loadRail(N4DiscoverRail rail) {
        n4Rails.put(rail, N4Section.loading());
        n4Repository.loadRail(rail, n4Region, store(section -> n4Rails.put(rail, section)));
    }

    private void loadPeople() {
        n4People = N4Section.loading();
        n4Repository.loadPopularPeople(store(section -> n4People = section));
    }

    private void loadShowcases() {
        if (n4ShowcaseServices.isEmpty()) {
            n4Showcases = N4Section.loaded(Collections.emptyList());
            return;
        }
        n4Showcases = N4Section.loading();
        n4Repository.loadServiceShowcases(n4ShowcaseServices, n4Region,
                store(section -> n4Showcases = section));
    }

    @NonNull
    public LiveData<List<N4DiscoverItem>> getItems() {
        return n4Items;
    }

    @Override
    protected void onCleared() {
        n4Cleared = true;
    }

    /** Stores a section's result and republishes the list (ignored once the screen is gone). */
    private <T> N4LoadCallback<List<T>> store(Consumer<N4Section<T>> setter) {
        int loadGeneration = n4Generation;
        return new N4LoadCallback<List<T>>() {
            @Override
            public void onLoaded(@NonNull List<T> result) {
                if (!n4Cleared && loadGeneration == n4Generation) {
                    setter.accept(N4Section.loaded(result));
                    publish();
                }
            }

            @Override
            public void onFailed(@NonNull Exception error) {
                Log.w(N4_TAG, "A Discover section failed to load", error);
                if (!n4Cleared && loadGeneration == n4Generation) {
                    setter.accept(N4Section.failed());
                    publish();
                }
            }
        };
    }

    private void publish() {
        List<N4DiscoverItem> list = new ArrayList<>();

        list.add(n4Header);
        list.add(new N4DiscoverItem.N4Link(R.drawable.n4_ic_link_movies, R.string.n4_discover_link_movies));
        list.add(new N4DiscoverItem.N4Link(R.drawable.n4_ic_link_tv, R.string.n4_discover_link_tv));
        list.add(new N4DiscoverItem.N4Link(R.drawable.n4_ic_link_calendar, R.string.n4_discover_link_recent));

        addRail(list, N4DiscoverRail.POPULAR_MOVIES);
        addRail(list, N4DiscoverRail.NEW_TV_SHOWS);
        addRail(list, N4DiscoverRail.TRENDING_TV_SHOWS);
        addRail(list, N4DiscoverRail.NEW_MOVIES);

        list.add(new N4DiscoverItem.N4Promo(R.drawable.n4_ic_promo_group, R.string.n4_promo_group_title,
                R.string.n4_promo_group_body, R.string.n4_promo_group_button));

        addRail(list, N4DiscoverRail.POPULAR_TV_SHOWS);
        addRail(list, N4DiscoverRail.TRENDING_MOVIES);
        addRail(list, N4DiscoverRail.OSCAR_NOMINEES);
        addRail(list, N4DiscoverRail.DRAMA);
        addRail(list, N4DiscoverRail.COMEDY);

        if (n4People.isLoading()) {
            list.add(new N4DiscoverItem.N4People(R.string.n4_discover_popular_people,
                    Collections.emptyList(), true));
        } else if (n4People.hasItems()) {
            list.add(new N4DiscoverItem.N4People(R.string.n4_discover_popular_people, n4People.n4Data, false));
        } else if (n4People.isFailed()) {
            addError(list);
        }

        if (n4Showcases.isLoading()) {
            list.add(new N4DiscoverItem.N4Showcases(R.string.n4_discover_browse_by_service,
                    n4ShowcasePlaceholders, true));
        } else if (n4Showcases.hasItems()) {
            list.add(new N4DiscoverItem.N4Showcases(R.string.n4_discover_browse_by_service,
                    n4Showcases.n4Data, false));
        } else if (n4Showcases.isFailed()) {
            addError(list);
        }

        list.add(n4Collections);

        list.add(new N4DiscoverItem.N4Promo(R.drawable.n4_ic_promo_roulette, R.string.n4_promo_roulette_title,
                R.string.n4_promo_roulette_body, R.string.n4_promo_roulette_button));

        n4Items.setValue(Collections.unmodifiableList(list));
    }

    private void addRail(List<N4DiscoverItem> list, N4DiscoverRail rail) {
        N4Section<N4MediaItem> section = n4Rails.get(rail);
        if (section == null) {
            return;
        }
        if (section.isLoading()) {
            list.add(new N4DiscoverItem.N4Rail(rail, Collections.emptyList(), true));
        } else if (section.hasItems()) {
            list.add(new N4DiscoverItem.N4Rail(rail, section.n4Data, false));
        } else if (section.isFailed()) {
            addError(list);
        }
    }

    /** One error for the whole list, in the place of the first section that failed. */
    private static void addError(List<N4DiscoverItem> list) {
        for (N4DiscoverItem item : list) {
            if (item.getType() == N4DiscoverItem.N4_TYPE_ERROR) {
                return;
            }
        }
        list.add(new N4DiscoverItem.N4LoadError());
    }

    /** Load state of one section's list. */
    private static final class N4Section<T> {

        private enum N4State { LOADING, LOADED, FAILED }

        private final N4State n4State;
        /** Kept as the same list object until the section reloads (see N4DiscoverItem). */
        final List<T> n4Data;

        private N4Section(N4State state, List<T> data) {
            this.n4State = state;
            this.n4Data = data;
        }

        static <T> N4Section<T> loading() {
            return new N4Section<>(N4State.LOADING, Collections.emptyList());
        }

        static <T> N4Section<T> loaded(List<T> data) {
            return new N4Section<>(N4State.LOADED, Collections.unmodifiableList(data));
        }

        static <T> N4Section<T> failed() {
            return new N4Section<>(N4State.FAILED, Collections.emptyList());
        }

        boolean isLoading() {
            return n4State == N4State.LOADING;
        }

        boolean isFailed() {
            return n4State == N4State.FAILED;
        }

        boolean hasItems() {
            return n4State == N4State.LOADED && !n4Data.isEmpty();
        }
    }
}
