package com.example.netmirror4.ui.common;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4EpisodeInfo;
import com.example.netmirror4.ui.language.N4AppLanguage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

/** "Aired Dec 2, 2013" / "Airs today" / "Airs Jan 5, 2027" for an episode. */
public final class N4EpisodeDates {

    private static final DateTimeFormatter N4_FORMAT =
            DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM);

    private N4EpisodeDates() {
    }

    @Nullable
    public static String describe(@NonNull Context context, @NonNull N4EpisodeInfo episode) {
        LocalDate date = episode.getAirLocalDate();
        if (date == null) {
            return null;
        }
        LocalDate today = LocalDate.now();
        if (date.isEqual(today)) {
            return context.getString(R.string.n4_episode_airs_today);
        }
        return context.getString(date.isBefore(today) ? R.string.n4_episode_aired
                : R.string.n4_episode_airs, N4_FORMAT.withLocale(N4AppLanguage.locale(context)).format(date));
    }
}
