package com.example.netmirror4.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * What a browse list shows (All Movies, a genre, a Discover row's "View All", ...).
 * Built by N4TmdbQueries and passed to the browse screen, so it is Serializable.
 */
public final class N4BrowseQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Which kinds of titles the list mixes. */
    public enum N4Scope { MOVIES, TV, BOTH }

    /** Where the titles come from. Only DISCOVER lists can be sorted and filtered by TMDB. */
    public enum N4Kind { DISCOVER, TRENDING, FIXED }

    private final N4Kind n4Kind;
    private final N4Scope n4Scope;
    private final HashMap<String, String> n4MovieFilters;
    private final HashMap<String, String> n4TvFilters;
    private final int[] n4FixedMovieIds;
    private final boolean n4ShowGenres;

    private N4BrowseQuery(N4Kind kind, N4Scope scope, @Nullable Map<String, String> movieFilters,
                        @Nullable Map<String, String> tvFilters, @Nullable int[] fixedMovieIds,
                        boolean showGenres) {
        this.n4Kind = kind;
        this.n4Scope = scope;
        this.n4MovieFilters = movieFilters != null ? new HashMap<>(movieFilters) : new HashMap<>();
        this.n4TvFilters = tvFilters != null ? new HashMap<>(tvFilters) : new HashMap<>();
        this.n4FixedMovieIds = fixedMovieIds != null ? fixedMovieIds.clone() : new int[0];
        this.n4ShowGenres = showGenres;
    }

    /** TMDB discover lists; filters include the default sort_by. Pass null for an unused type. */
    @NonNull
    public static N4BrowseQuery discover(@NonNull N4Scope scope,
                                       @Nullable Map<String, String> movieFilters,
                                       @Nullable Map<String, String> tvFilters,
                                       boolean showGenres) {
        return new N4BrowseQuery(N4Kind.DISCOVER, scope, movieFilters, tvFilters, null, showGenres);
    }

    /** TMDB's weekly trending list for movies or TV. */
    @NonNull
    public static N4BrowseQuery trending(@NonNull N4Scope scope) {
        return new N4BrowseQuery(N4Kind.TRENDING, scope, null, null, null, false);
    }

    /** A hand-picked list of movies (by TMDB id), shown in this order. */
    @NonNull
    public static N4BrowseQuery fixedMovies(@NonNull int[] movieIds) {
        return new N4BrowseQuery(N4Kind.FIXED, N4Scope.MOVIES, null, null, movieIds, false);
    }

    @NonNull
    public N4Kind getKind() {
        return n4Kind;
    }

    @NonNull
    public N4Scope getScope() {
        return n4Scope;
    }

    @NonNull
    public Map<String, String> getMovieFilters() {
        return Collections.unmodifiableMap(n4MovieFilters);
    }

    @NonNull
    public Map<String, String> getTvFilters() {
        return Collections.unmodifiableMap(n4TvFilters);
    }

    @NonNull
    public int[] getFixedMovieIds() {
        return n4FixedMovieIds.clone();
    }

    /** True for All Movies / All TV / Recently Added, which start with the genre cards. */
    public boolean showsGenres() {
        return n4ShowGenres;
    }

    /** Sort and Filters are offered only where TMDB can do them. */
    public boolean isSortable() {
        return n4Kind == N4Kind.DISCOVER;
    }
}
