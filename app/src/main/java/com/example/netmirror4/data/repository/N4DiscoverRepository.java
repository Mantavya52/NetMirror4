package com.example.netmirror4.data.repository;

import android.graphics.Color;

import androidx.annotation.NonNull;

import com.example.netmirror4.data.model.N4BrowseQuery;
import com.example.netmirror4.data.model.N4Country;
import com.example.netmirror4.data.model.N4DiscoverRail;
import com.example.netmirror4.data.model.N4FilterState;
import com.example.netmirror4.data.model.N4MediaCollection;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.model.N4Person;
import com.example.netmirror4.data.model.N4ServiceShowcase;
import com.example.netmirror4.data.model.N4SortOption;
import com.example.netmirror4.data.model.N4StreamingService;
import com.example.netmirror4.data.remote.N4RetrofitClient;
import com.example.netmirror4.data.remote.N4TmdbApiService;
import com.example.netmirror4.data.remote.N4TmdbProviders;
import com.example.netmirror4.data.remote.dto.N4TmdbMedia;
import com.example.netmirror4.data.remote.dto.N4TmdbPage;
import com.example.netmirror4.data.remote.dto.N4TmdbPerson;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Content for the Discover screen.
 * Poster rows, popular people and "Browse by Service" come from TMDB (through the Worker),
 * for the country and services the user picked. Featured Collections are the app's own list.
 * Loads run on a small background pool and report back on the main thread.
 */
public final class N4DiscoverRepository {

    private static final int N4_ROW_SIZE = 20;
    private static final int N4_SHOWCASE_SIZE = 10;
    /** TMDB's popular people list is noisy: keep people known for a title with this many votes. */
    private static final int N4_MIN_KNOWN_FOR_VOTES = 1000;

    private static N4DiscoverRepository n4Instance;

    private final N4SelectionRepository n4Selection;
    private final N4BrowseRepository n4Browse;
    private final N4TmdbApiService n4Api;

    private N4DiscoverRepository() {
        n4Selection = N4SelectionRepository.getInstance();
        n4Browse = N4BrowseRepository.getInstance();
        n4Api = N4RetrofitClient.getApiService();
    }

    @NonNull
    public static synchronized N4DiscoverRepository getInstance() {
        if (n4Instance == null) {
            n4Instance = new N4DiscoverRepository();
        }
        return n4Instance;
    }

    // region Local data

    /** Badges under "Browse Your Services": the services the user picked. */
    @NonNull
    public List<N4StreamingService> getSelectedServices() {
        return n4Selection.getServices();
    }

    /** Country whose flag is shown on Discover and whose offers are listed. */
    @NonNull
    public N4Country getSelectedCountry() {
        return n4Selection.getCountry();
    }

    /** The services "Browse by Service" can find titles for, out of {@code picked}. */
    @NonNull
    public List<N4StreamingService> getShowcaseServices(@NonNull List<N4StreamingService> picked) {
        List<N4StreamingService> list = new ArrayList<>();
        for (N4StreamingService service : picked) {
            if (service.isFreeBundle() || !N4TmdbProviders.providerIds(service.getName()).isEmpty()) {
                list.add(service);
            }
        }
        return Collections.unmodifiableList(list);
    }

    /** The app's own curated collections (not TMDB "collections", which are film series). */
    @NonNull
    public List<N4MediaCollection> getFeaturedCollections() {
        return Arrays.asList(
                collection("Best Sci-Fi", "#B9636B"),
                collection("Female Directors", "#C27A2E"),
                collection("1980s Movies", "#8E8A4E"),
                collection("Award Winners", "#5E6FB0"));
    }

    // endregion

    // region TMDB loads

    public void loadRail(@NonNull N4DiscoverRail rail, @NonNull String region,
                         @NonNull N4LoadCallback<List<N4MediaItem>> callback) {
        N4TmdbTasks.run(() -> fetchRail(rail, region), callback);
    }

    public void loadPopularPeople(@NonNull N4LoadCallback<List<N4Person>> callback) {
        N4TmdbTasks.run(this::fetchPopularPeople, callback);
    }

    /** One showcase per service that has titles; services without any are left out. */
    public void loadServiceShowcases(@NonNull List<N4StreamingService> showcaseServices,
                                     @NonNull String region,
                                     @NonNull N4LoadCallback<List<N4ServiceShowcase>> callback) {
        N4TmdbTasks.run(() -> fetchShowcases(showcaseServices, region), callback);
    }

    /** A row is the first page of its "View All" list. */
    private List<N4MediaItem> fetchRail(N4DiscoverRail rail, String region) throws IOException {
        N4BrowseQuery query = N4TmdbQueries.rail(rail, region);
        List<N4MediaItem> items = n4Browse.fetchPage(query, N4SortOption.DEFAULT, N4FilterState.any(), 1)
                .n4Items;
        return items.size() > N4_ROW_SIZE ? new ArrayList<>(items.subList(0, N4_ROW_SIZE)) : items;
    }

    private List<N4Person> fetchPopularPeople() throws IOException {
        N4TmdbPage<N4TmdbPerson> page = N4TmdbTasks.execute(n4Api.popularPeople());
        List<N4Person> people = new ArrayList<>();
        for (N4TmdbPerson person : page.getResults()) {
            String name = person.getName();
            if (name != null && isWellKnown(person)) {
                people.add(new N4Person(person.getId(), name, person.getProfilePath()));
            }
        }
        return people;
    }

    /** Actors and directors with a photo who are known for a widely rated title. */
    private static boolean isWellKnown(N4TmdbPerson person) {
        String department = person.getKnownForDepartment();
        if (person.getProfilePath() == null
                || !("Acting".equals(department) || "Directing".equals(department))) {
            return false;
        }
        for (N4TmdbMedia media : person.getKnownFor()) {
            if (media.getVoteCount() >= N4_MIN_KNOWN_FOR_VOTES) {
                return true;
            }
        }
        return false;
    }

    private List<N4ServiceShowcase> fetchShowcases(List<N4StreamingService> showcaseServices,
                                                 String region) throws IOException {
        List<N4ServiceShowcase> list = new ArrayList<>();
        IOException lastError = null;
        for (N4StreamingService service : showcaseServices) {
            N4BrowseQuery query = N4TmdbQueries.service(service, region);
            if (query == null) {
                continue;
            }
            try {
                List<N4MediaItem> items = n4Browse.fetchPage(query, N4SortOption.DEFAULT,
                        N4FilterState.any(), 1).n4Items;
                if (!items.isEmpty()) {
                    list.add(new N4ServiceShowcase(service, items.size() > N4_SHOWCASE_SIZE
                            ? new ArrayList<>(items.subList(0, N4_SHOWCASE_SIZE)) : items));
                }
            } catch (IOException e) {
                lastError = e;
            }
        }
        if (list.isEmpty() && lastError != null) {
            throw lastError;
        }
        return list;
    }

    // endregion

    private static N4MediaCollection collection(String name, String tintHex) {
        return new N4MediaCollection(slug(name), name, Color.parseColor(tintHex));
    }

    private static String slug(String text) {
        return text.toLowerCase(Locale.US).replaceAll("[^a-z0-9]+", "-");
    }
}
