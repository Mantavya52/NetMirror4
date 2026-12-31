package com.example.netmirror4.data.repository;

import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.example.netmirror4.data.model.N4CreditPerson;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.model.N4PageResult;
import com.example.netmirror4.data.remote.N4RetrofitClient;
import com.example.netmirror4.data.remote.N4TmdbApiService;
import com.example.netmirror4.data.remote.N4TmdbMapper;
import com.example.netmirror4.data.remote.dto.N4TmdbMedia;
import com.example.netmirror4.data.remote.dto.N4TmdbPage;
import com.example.netmirror4.data.remote.dto.N4TmdbPerson;

import java.util.ArrayList;
import java.util.List;

/** Search for titles (TV & Movies tab) and people (Cast & Crew tab). */
public final class N4SearchRepository {

    private static final int N4_MAX_PAGES = 500;
    private static final int N4_KNOWN_FOR_SHOWN = 2;

    private static N4SearchRepository n4Instance;

    private final N4TmdbApiService n4Api;

    private N4SearchRepository() {
        n4Api = N4RetrofitClient.getApiService();
    }

    @NonNull
    public static synchronized N4SearchRepository getInstance() {
        if (n4Instance == null) {
            n4Instance = new N4SearchRepository();
        }
        return n4Instance;
    }

    public void searchTitles(@NonNull String query, int page,
                             @NonNull N4LoadCallback<N4PageResult<N4MediaItem>> callback) {
        N4TmdbTasks.run(() -> {
            N4TmdbPage<N4TmdbMedia> result = N4TmdbTasks.execute(n4Api.searchMulti(query, page));
            List<N4MediaItem> items = N4TmdbMapper.toMixedItems(result.getResults(),
                    result.getResults().size());
            return new N4PageResult<>(items, page, Math.min(result.getTotalPages(), N4_MAX_PAGES));
        }, callback);
    }

    public void searchPeople(@NonNull String query, int page,
                             @NonNull N4LoadCallback<N4PageResult<N4CreditPerson>> callback) {
        N4TmdbTasks.run(() -> {
            N4TmdbPage<N4TmdbPerson> result = N4TmdbTasks.execute(n4Api.searchPeople(query, page));
            List<N4CreditPerson> people = new ArrayList<>();
            for (N4TmdbPerson person : result.getResults()) {
                if (person.getName() != null) {
                    people.add(new N4CreditPerson(person.getId(), person.getName(),
                            person.getProfilePath(), knownFor(person)));
                }
            }
            return new N4PageResult<>(people, page, Math.min(result.getTotalPages(), N4_MAX_PAGES));
        }, callback);
    }

    /** "Acting · The Matrix, John Wick". */
    private static String knownFor(N4TmdbPerson person) {
        List<String> titles = new ArrayList<>();
        for (N4TmdbMedia media : person.getKnownFor()) {
            String title = N4TmdbMapper.firstNonEmpty(media.getTitle(), media.getName());
            if (title != null && titles.size() < N4_KNOWN_FOR_SHOWN) {
                titles.add(title);
            }
        }
        String department = person.getKnownForDepartment();
        if (titles.isEmpty()) {
            return department;
        }
        String joined = TextUtils.join(", ", titles);
        return department != null ? department + " · " + joined : joined;
    }
}
