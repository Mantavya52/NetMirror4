package com.example.netmirror4.data.repository;

import androidx.annotation.NonNull;

import com.example.netmirror4.data.model.N4BrowseQuery;
import com.example.netmirror4.data.model.N4FilterState;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.model.N4PageResult;
import com.example.netmirror4.data.model.N4SortOption;
import com.example.netmirror4.data.remote.N4RetrofitClient;
import com.example.netmirror4.data.remote.N4TmdbApiService;
import com.example.netmirror4.data.remote.N4TmdbMapper;
import com.example.netmirror4.data.remote.dto.N4TmdbMedia;
import com.example.netmirror4.data.remote.dto.N4TmdbPage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;

/** Pages of a browse list, with the Sort By and Filters choices applied by TMDB. */
public final class N4BrowseRepository {

    /** TMDB never serves more than 500 pages. */
    private static final int N4_MAX_PAGES = 500;
    private static final int N4_PAGE_SIZE = 20;
    private static final String N4_TRENDING_WINDOW = "week";

    private static N4BrowseRepository n4Instance;

    private final N4TmdbApiService n4Api;

    private N4BrowseRepository() {
        n4Api = N4RetrofitClient.getApiService();
    }

    @NonNull
    public static synchronized N4BrowseRepository getInstance() {
        if (n4Instance == null) {
            n4Instance = new N4BrowseRepository();
        }
        return n4Instance;
    }

    public void loadPage(@NonNull N4BrowseQuery query, @NonNull N4SortOption sort,
                         @NonNull N4FilterState filters, int page,
                         @NonNull N4LoadCallback<N4PageResult<N4MediaItem>> callback) {
        N4TmdbTasks.run(() -> fetchPage(query, sort, filters, page), callback);
    }

    /** Loads one page right here (call from a background thread). */
    @NonNull
    N4PageResult<N4MediaItem> fetchPage(@NonNull N4BrowseQuery query, @NonNull N4SortOption sort,
                                    @NonNull N4FilterState filters, int page) throws IOException {
        switch (query.getKind()) {
            case TRENDING:
                return trending(query.getScope(), page);
            case FIXED:
                return new N4PageResult<>(moviesById(query.getFixedMovieIds()), 1, 1);
            case DISCOVER:
            default:
                return discover(query, sort, filters, page);
        }
    }

    private N4PageResult<N4MediaItem> discover(N4BrowseQuery query, N4SortOption sort,
                                           N4FilterState filters, int page) throws IOException {
        N4BrowseQuery.N4Scope scope = query.getScope();
        if (scope == N4BrowseQuery.N4Scope.MOVIES) {
            return discoverOne(N4TmdbApiService.N4_MOVIE,
                    params(query.getMovieFilters(), false, sort, filters, page));
        }
        if (scope == N4BrowseQuery.N4Scope.TV) {
            return discoverOne(N4TmdbApiService.N4_TV,
                    params(query.getTvFilters(), true, sort, filters, page));
        }
        N4PageResult<N4MediaItem> movies = discoverOne(N4TmdbApiService.N4_MOVIE,
                params(query.getMovieFilters(), false, sort, filters, page));
        N4PageResult<N4MediaItem> shows = discoverOne(N4TmdbApiService.N4_TV,
                params(query.getTvFilters(), true, sort, filters, page));
        List<N4MediaItem> mixed = N4TmdbMapper.interleave(movies.n4Items, shows.n4Items,
                movies.n4Items.size() + shows.n4Items.size());
        return new N4PageResult<>(mixed, page, Math.max(movies.n4TotalPages, shows.n4TotalPages));
    }

    private N4PageResult<N4MediaItem> discoverOne(String type, Map<String, String> params)
            throws IOException {
        int page = Integer.parseInt(params.get("page"));
        N4TmdbPage<N4TmdbMedia> result = N4TmdbTasks.execute(n4Api.discover(type, params));
        // A page past the end of one type's list comes back empty, which is fine.
        List<N4MediaItem> items = N4TmdbMapper.toItems(result.getResults(),
                N4TmdbApiService.N4_TV.equals(type), N4_PAGE_SIZE);
        return new N4PageResult<>(items, page, Math.min(result.getTotalPages(), N4_MAX_PAGES));
    }

    private N4PageResult<N4MediaItem> trending(N4BrowseQuery.N4Scope scope, int page) throws IOException {
        boolean tv = scope == N4BrowseQuery.N4Scope.TV;
        N4TmdbPage<N4TmdbMedia> result = N4TmdbTasks.execute(
                n4Api.trending(tv ? N4TmdbApiService.N4_TV : N4TmdbApiService.N4_MOVIE, N4_TRENDING_WINDOW, page));
        return new N4PageResult<>(N4TmdbMapper.toItems(result.getResults(), tv, N4_PAGE_SIZE), page,
                Math.min(result.getTotalPages(), N4_MAX_PAGES));
    }

    private List<N4MediaItem> moviesById(int[] ids) throws IOException {
        List<Call<N4TmdbMedia>> calls = new ArrayList<>(ids.length);
        for (int id : ids) {
            calls.add(n4Api.movie(id));
        }
        return N4TmdbMapper.toItems(N4TmdbTasks.executeAll(calls), false, ids.length);
    }

    /** The query's own filters, with the sort, filter ranges and page laid on top. */
    static Map<String, String> params(@NonNull Map<String, String> base, boolean tv,
                                      @NonNull N4SortOption sort, @NonNull N4FilterState filters,
                                      int page) {
        Map<String, String> params = new HashMap<>(base);
        String dateKey = tv ? "first_air_date" : "primary_release_date";
        String today = LocalDate.now().toString();
        switch (sort) {
            case MOST_POPULAR:
                params.put("sort_by", "vote_count.desc");
                break;
            case NEWEST:
                params.put("sort_by", dateKey + ".desc");
                tighten(params, dateKey + ".lte", today, false);
                atLeast(params, "vote_count.gte", 10);
                break;
            case ALPHABETICAL:
                params.put("sort_by", tv ? "name.asc" : "title.asc");
                atLeast(params, "vote_count.gte", 50);
                break;
            case BEST_SCORE:
                params.put("sort_by", "vote_average.desc");
                atLeast(params, "vote_count.gte", tv ? 100 : 300);
                break;
            case DEFAULT:
            default:
                if (!params.containsKey("sort_by")) {
                    params.put("sort_by", N4TmdbQueries.N4_BY_POPULARITY);
                }
                break;
        }
        if (filters.filtersScore()) {
            params.put("vote_average.gte", String.valueOf(filters.getMinScore() / 10.0));
            params.put("vote_average.lte", String.valueOf(filters.getMaxScore() / 10.0));
        }
        if (filters.filtersYear()) {
            tighten(params, dateKey + ".gte", filters.getMinYear() + "-01-01", true);
            tighten(params, dateKey + ".lte", filters.getMaxYear() + "-12-31", false);
        }
        params.put("page", String.valueOf(page));
        return Collections.unmodifiableMap(params);
    }

    /** Keeps the narrower of an existing date bound and a new one (ISO dates sort as text). */
    private static void tighten(Map<String, String> params, String key, String value,
                                boolean lowerBound) {
        String current = params.get(key);
        if (current == null
                || (lowerBound ? value.compareTo(current) > 0 : value.compareTo(current) < 0)) {
            params.put(key, value);
        }
    }

    private static void atLeast(Map<String, String> params, String key, int minimum) {
        String current = params.get(key);
        int value = current != null ? Integer.parseInt(current) : 0;
        params.put(key, String.valueOf(Math.max(value, minimum)));
    }
}
