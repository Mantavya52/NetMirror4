package com.example.netmirror4.data.remote;

import com.example.netmirror4.data.remote.dto.N4TmdbDetails;
import com.example.netmirror4.data.remote.dto.N4TmdbMedia;
import com.example.netmirror4.data.remote.dto.N4TmdbPage;
import com.example.netmirror4.data.remote.dto.N4TmdbPerson;
import com.example.netmirror4.data.remote.dto.N4TmdbPersonDetails;
import com.example.netmirror4.data.remote.dto.N4TmdbSeason;
import com.example.netmirror4.data.remote.dto.N4TmdbWatchProviders;

import java.util.Map;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.QueryMap;

/**
 * TMDB endpoints, called through the NetMirror4 Worker. No api_key parameter: the Worker adds it.
 */
public interface N4TmdbApiService {

    String N4_MOVIE = "movie";
    String N4_TV = "tv";

    /** Extra parts loaded with a movie's details. */
    String N4_MOVIE_EXTRAS = "credits,watch/providers,videos,recommendations,release_dates";
    /** Extra parts loaded with a TV show's details. */
    String N4_TV_EXTRAS = "credits,watch/providers,videos,recommendations,content_ratings";

    /** type = {@link #N4_MOVIE} or {@link #N4_TV}; window = "day" or "week". */
    @GET("trending/{type}/{window}")
    Call<N4TmdbPage<N4TmdbMedia>> trending(@Path("type") String type, @Path("window") String window,
                                       @Query("page") int page);

    /**
     * type = {@link #N4_MOVIE} or {@link #N4_TV}. Filters are TMDB's discover parameters,
     * e.g. sort_by, with_genres, watch_region, with_watch_monetization_types, page.
     */
    @GET("discover/{type}")
    Call<N4TmdbPage<N4TmdbMedia>> discover(@Path("type") String type,
                                       @QueryMap Map<String, String> filters);

    @GET("movie/{id}")
    Call<N4TmdbMedia> movie(@Path("id") int id);

    @GET("person/popular")
    Call<N4TmdbPage<N4TmdbPerson>> popularPeople();

    /** type = {@link #N4_MOVIE} or {@link #N4_TV}. Offers for every country. */
    @GET("{type}/{id}/watch/providers")
    Call<N4TmdbWatchProviders> watchProviders(@Path("type") String type, @Path("id") int id);

    /** type = {@link #N4_MOVIE} or {@link #N4_TV}; extras = {@link #N4_MOVIE_EXTRAS} or {@link #N4_TV_EXTRAS}. */
    @GET("{type}/{id}")
    Call<N4TmdbDetails> details(@Path("type") String type, @Path("id") int id,
                              @Query("append_to_response") String extras);

    @GET("tv/{id}/season/{season}")
    Call<N4TmdbSeason> season(@Path("id") int tvId, @Path("season") int seasonNumber);

    @GET("person/{id}?append_to_response=combined_credits")
    Call<N4TmdbPersonDetails> person(@Path("id") int personId);

    /** Movies, shows and people in one list; each result's media_type tells them apart. */
    @GET("search/multi")
    Call<N4TmdbPage<N4TmdbMedia>> searchMulti(@Query("query") String query, @Query("page") int page);

    @GET("search/person")
    Call<N4TmdbPage<N4TmdbPerson>> searchPeople(@Query("query") String query, @Query("page") int page);
}
