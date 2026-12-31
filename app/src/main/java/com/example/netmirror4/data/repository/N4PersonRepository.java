package com.example.netmirror4.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.netmirror4.data.model.N4PersonDetails;
import com.example.netmirror4.data.remote.N4RetrofitClient;
import com.example.netmirror4.data.remote.N4TmdbApiService;
import com.example.netmirror4.data.remote.N4TmdbMapper;
import com.example.netmirror4.data.remote.dto.N4TmdbMedia;
import com.example.netmirror4.data.remote.dto.N4TmdbPersonDetails;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** An actor's or director's profile and credits. */
public final class N4PersonRepository {

    private static final int N4_KNOWN_FOR_SIZE = 20;
    private static final int N4_LIST_SIZE = 40;

    private static N4PersonRepository n4Instance;

    private final N4TmdbApiService n4Api;

    private N4PersonRepository() {
        n4Api = N4RetrofitClient.getApiService();
    }

    @NonNull
    public static synchronized N4PersonRepository getInstance() {
        if (n4Instance == null) {
            n4Instance = new N4PersonRepository();
        }
        return n4Instance;
    }

    public void loadPerson(int personId, @NonNull N4LoadCallback<N4PersonDetails> callback) {
        N4TmdbTasks.run(() -> fetchPerson(personId), callback);
    }

    private N4PersonDetails fetchPerson(int personId) throws IOException {
        N4TmdbPersonDetails person = N4TmdbTasks.execute(n4Api.person(personId));
        List<N4TmdbMedia> credits = new ArrayList<>(person.getCast());
        credits.addAll(person.getCrew());

        // Most widely rated first for "Known For"; newest first for the full lists.
        List<N4TmdbMedia> byVotes = new ArrayList<>(credits);
        Collections.sort(byVotes, (a, b) -> Integer.compare(b.getVoteCount(), a.getVoteCount()));
        List<N4TmdbMedia> byDate = new ArrayList<>(credits);
        Collections.sort(byDate, Comparator.comparing(N4PersonRepository::dateOf,
                Comparator.nullsLast(Comparator.reverseOrder())));

        List<N4TmdbMedia> movies = new ArrayList<>();
        List<N4TmdbMedia> shows = new ArrayList<>();
        for (N4TmdbMedia media : byDate) {
            if (N4TmdbApiService.N4_MOVIE.equals(media.getMediaType())) {
                movies.add(media);
            } else if (N4TmdbApiService.N4_TV.equals(media.getMediaType())) {
                shows.add(media);
            }
        }

        String name = person.getName() != null ? person.getName() : "";
        return new N4PersonDetails(person.getId(), name, person.getProfilePath(),
                person.getKnownForDepartment(), person.getBirthday(), person.getDeathday(),
                person.getPlaceOfBirth(), emptyToNull(person.getBiography()),
                N4TmdbMapper.toMixedItems(byVotes, N4_KNOWN_FOR_SIZE),
                N4TmdbMapper.toItems(movies, false, N4_LIST_SIZE),
                N4TmdbMapper.toItems(shows, true, N4_LIST_SIZE));
    }

    @Nullable
    private static String dateOf(N4TmdbMedia media) {
        String date = N4TmdbApiService.N4_TV.equals(media.getMediaType())
                ? media.getFirstAirDate() : media.getReleaseDate();
        return date == null || date.isEmpty() ? null : date;
    }

    @Nullable
    private static String emptyToNull(@Nullable String text) {
        return text == null || text.trim().isEmpty() ? null : text.trim();
    }
}
