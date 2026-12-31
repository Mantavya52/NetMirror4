package com.example.netmirror4.ui.common;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.netmirror4.R;

import java.util.HashMap;
import java.util.Map;

/**
 * Translates the fixed English names that come from TMDB or the app's own lists: genres,
 * collections, countries, jobs. Names it doesn't know (titles, people) are returned unchanged.
 */
public final class N4Labels {

    private static final String N4_JOB_SEPARATOR = ", ";
    private static final String N4_KNOWN_FOR_SEPARATOR = " · ";
    private static final Map<String, Integer> N4_NAMES = new HashMap<>();

    static {
        N4_NAMES.put("Action", R.string.n4_genre_action);
        N4_NAMES.put("Adventure", R.string.n4_genre_adventure);
        N4_NAMES.put("Action & Adventure", R.string.n4_genre_action_adventure);
        N4_NAMES.put("Animation", R.string.n4_genre_animation);
        N4_NAMES.put("Comedy", R.string.n4_genre_comedy);
        N4_NAMES.put("Crime", R.string.n4_genre_crime);
        N4_NAMES.put("Documentary", R.string.n4_genre_documentary);
        N4_NAMES.put("Drama", R.string.n4_genre_drama);
        N4_NAMES.put("Family", R.string.n4_genre_family);
        N4_NAMES.put("Fantasy", R.string.n4_genre_fantasy);
        N4_NAMES.put("History", R.string.n4_genre_history);
        N4_NAMES.put("Horror", R.string.n4_genre_horror);
        N4_NAMES.put("Kids", R.string.n4_genre_kids);
        N4_NAMES.put("Music", R.string.n4_genre_music);
        N4_NAMES.put("Mystery", R.string.n4_genre_mystery);
        N4_NAMES.put("News", R.string.n4_genre_news);
        N4_NAMES.put("Reality", R.string.n4_genre_reality);
        N4_NAMES.put("Romance", R.string.n4_genre_romance);
        N4_NAMES.put("Science Fiction", R.string.n4_genre_science_fiction);
        N4_NAMES.put("Sci-Fi & Fantasy", R.string.n4_genre_sci_fi_fantasy);
        N4_NAMES.put("Soap", R.string.n4_genre_soap);
        N4_NAMES.put("Talk", R.string.n4_genre_talk);
        N4_NAMES.put("Thriller", R.string.n4_genre_thriller);
        N4_NAMES.put("TV Movie", R.string.n4_genre_tv_movie);
        N4_NAMES.put("War", R.string.n4_genre_war);
        N4_NAMES.put("War & Politics", R.string.n4_genre_war_politics);
        N4_NAMES.put("Western", R.string.n4_genre_western);

        N4_NAMES.put("Best Sci-Fi", R.string.n4_collection_sci_fi);
        N4_NAMES.put("Female Directors", R.string.n4_collection_female_directors);
        N4_NAMES.put("1980s Movies", R.string.n4_collection_1980s);
        N4_NAMES.put("Award Winners", R.string.n4_collection_award_winners);

        N4_NAMES.put("United States of America", R.string.n4_country_us);
        N4_NAMES.put("Australia", R.string.n4_country_au);
        N4_NAMES.put("Canada", R.string.n4_country_ca);
        N4_NAMES.put("New Zealand", R.string.n4_country_nz);
        N4_NAMES.put("United Kingdom", R.string.n4_country_gb);

        N4_NAMES.put("Acting", R.string.n4_job_acting);
        N4_NAMES.put("Directing", R.string.n4_job_directing);
        N4_NAMES.put("Writing", R.string.n4_job_writing);
        N4_NAMES.put("Production", R.string.n4_job_production);
        N4_NAMES.put("Sound", R.string.n4_job_sound);
        N4_NAMES.put("Camera", R.string.n4_job_camera);
        N4_NAMES.put("Editing", R.string.n4_job_editing);
        N4_NAMES.put("Art", R.string.n4_job_art);
        N4_NAMES.put("Crew", R.string.n4_job_crew);
        N4_NAMES.put("Director", R.string.n4_job_director);
        N4_NAMES.put("Writer", R.string.n4_job_writer);
        N4_NAMES.put("Screenplay", R.string.n4_job_screenplay);
        N4_NAMES.put("Creator", R.string.n4_job_creator);
    }

    private N4Labels() {
    }

    @NonNull
    public static String of(@NonNull Context context, @NonNull String name) {
        @StringRes Integer label = N4_NAMES.get(name);
        return label == null ? name : context.getString(label);
    }

    /** A person's second line: "Director, Writer", "Acting · The Matrix" or a character. */
    @Nullable
    public static String ofPerson(@NonNull Context context, @Nullable String line) {
        if (line == null) {
            return null;
        }
        int knownFor = line.indexOf(N4_KNOWN_FOR_SEPARATOR);
        if (knownFor > 0) {
            return of(context, line.substring(0, knownFor)) + line.substring(knownFor);
        }
        String[] jobs = line.split(N4_JOB_SEPARATOR);
        for (int i = 0; i < jobs.length; i++) {
            if (!N4_NAMES.containsKey(jobs[i])) {
                return line;
            }
            jobs[i] = of(context, jobs[i]);
        }
        return String.join(N4_JOB_SEPARATOR, jobs);
    }
}
