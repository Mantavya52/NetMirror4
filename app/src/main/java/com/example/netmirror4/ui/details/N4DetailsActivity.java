package com.example.netmirror4.ui.details;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4CreditPerson;
import com.example.netmirror4.data.model.N4Genre;
import com.example.netmirror4.data.model.N4LibraryEntry;
import com.example.netmirror4.data.model.N4MediaCollection;
import com.example.netmirror4.data.model.N4MediaDetails;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.model.N4SeasonSummary;
import com.example.netmirror4.data.model.N4WatchOption;
import com.example.netmirror4.data.repository.N4SelectionRepository;
import com.example.netmirror4.data.repository.N4TmdbQueries;
import com.example.netmirror4.ui.base.N4BaseActivity;
import com.example.netmirror4.ui.common.N4CollectionAdapter;
import com.example.netmirror4.ui.common.N4DefaultPosterLookup;
import com.example.netmirror4.ui.common.N4HorizontalSpaceDecoration;
import com.example.netmirror4.ui.common.N4ItemExtras;
import com.example.netmirror4.ui.common.N4Labels;
import com.example.netmirror4.ui.common.N4Navigator;
import com.example.netmirror4.ui.common.N4PersonRowAdapter;
import com.example.netmirror4.ui.common.N4PosterAdapter;
import com.example.netmirror4.ui.common.N4PosterMenu;
import com.example.netmirror4.ui.common.N4Ratings;
import com.example.netmirror4.ui.common.N4ServiceApps;
import com.example.netmirror4.ui.common.N4ServiceBadges;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * A movie's or show's details (see {@code activity_details}). The poster-card data shows at
 * once; the rest fills in when TMDB answers. Actions are saved in the on-device library.
 */
public class N4DetailsActivity extends N4BaseActivity implements N4PosterAdapter.N4Listener {

    /** Rows of "Play On ..." shown before "All N Watch Options". */
    private static final int N4_PLAY_ROWS = 3;

    private N4DetailsViewModel n4ViewModel;

    private TextView n4Title;
    private TextView n4TmdbRating;
    private View n4Status;

    private View n4ListAction;
    private View n4SeenAction;
    private View n4RateAction;
    private View n4TrailerAction;

    private N4PosterAdapter n4Recommended;
    private N4PosterAdapter n4More;
    private N4CollectionAdapter n4Related;
    private View n4RelatedRail;
    private View n4RecommendedRail;
    private View n4MoreRail;
    /** Details shown on screen; rebuilt only when a new object arrives. */
    @Nullable
    private N4MediaDetails n4Shown;

    @NonNull
    public static Intent intent(@NonNull Context context, @NonNull N4MediaItem item) {
        Intent intent = new Intent(context, N4DetailsActivity.class);
        N4ItemExtras.put(intent, item);
        return intent;
    }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        reopen(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        N4MediaItem item = N4ItemExtras.get(getIntent().getExtras());
        if (item == null) {
            finish();
            return;
        }
        setContentView(R.layout.n4_activity_details);
        applySystemBarPadding(findViewById(R.id.n4_details_root));

        n4ViewModel = new ViewModelProvider(this).get(N4DetailsViewModel.class);
        n4ViewModel.init(item);

        n4Title = findViewById(R.id.n4_details_title);
        n4TmdbRating = findViewById(R.id.n4_details_rating);
        n4Status = findViewById(R.id.n4_details_status);

        findViewById(R.id.n4_details_close).setOnClickListener(v -> finish());
        findViewById(R.id.n4_details_share).setOnClickListener(v -> share());
        findViewById(R.id.n4_details_retry).setOnClickListener(v -> n4ViewModel.retry());
        findViewById(R.id.n4_details_feedback).setOnClickListener(v -> N4Navigator.feedback(this));

        setUpActions(item.isTvShow());
        setUpRails();
        bindBasics(item);

        n4ViewModel.getState().observe(this, this::render);
        n4ViewModel.getRelatedPosters().observe(this, n4Related::setPosters);
        n4ViewModel.getEntry().observe(this, this::bindEntry);
        n4ViewModel.getMoreOfGenre().observe(this, items -> {
            n4More.submit(items);
            n4MoreRail.setVisibility(items.isEmpty() ? View.GONE : View.VISIBLE);
        });
    }

    // region Setup

    private void setUpActions(boolean tv) {
        LinearLayout actions = findViewById(R.id.n4_details_actions);
        n4ListAction = addAction(actions, R.drawable.n4_ic_plus,
                tv ? R.string.n4_details_track : R.string.n4_details_to_see, v -> {
                    if (n4ViewModel.toggleListed()) {
                        askNotificationsOnce();
                    }
                });
        n4SeenAction = addAction(actions, R.drawable.n4_ic_check, R.string.n4_details_seen,
                v -> n4ViewModel.toggleSeen());
        n4RateAction = addAction(actions, R.drawable.n4_ic_star, R.string.n4_details_rate,
                v -> showRateDialog());
        n4TrailerAction = addAction(actions, R.drawable.n4_ic_play, R.string.n4_details_trailer,
                v -> playTrailer());
    }

    private View addAction(LinearLayout parent, @DrawableRes int icon, @StringRes int label,
                           View.OnClickListener onClick) {
        View action = LayoutInflater.from(this).inflate(R.layout.n4_item_details_action, parent, false);
        ((ImageView) action.findViewById(R.id.n4_action_icon)).setImageResource(icon);
        ((TextView) action.findViewById(R.id.n4_action_label)).setText(label);
        action.setOnClickListener(onClick);
        parent.addView(action);
        return action;
    }

    private void setUpRails() {
        n4RelatedRail = findViewById(R.id.n4_details_related);
        n4RecommendedRail = findViewById(R.id.n4_details_recommended);
        n4MoreRail = findViewById(R.id.n4_details_more);
        int posterGap = getResources().getDimensionPixelSize(R.dimen.n4_poster_card_gap);

        n4Related = new N4CollectionAdapter(collection -> N4Navigator.collection(this, collection));
        setUpRail(n4RelatedRail, R.string.n4_details_related, n4Related,
                getResources().getDimensionPixelSize(R.dimen.n4_collection_card_gap));
        n4Recommended = new N4PosterAdapter(N4DefaultPosterLookup.get(), this);
        setUpRail(n4RecommendedRail, R.string.n4_details_people_watched, n4Recommended, posterGap);
        n4More = new N4PosterAdapter(N4DefaultPosterLookup.get(), this);
        setUpRail(n4MoreRail, 0, n4More, posterGap);
    }

    private void setUpRail(View rail, @StringRes int titleRes,
                           RecyclerView.Adapter<?> adapter, int gap) {
        if (titleRes != 0) {
            ((TextView) rail.findViewById(R.id.n4_rail_title)).setText(titleRes);
        }
        RecyclerView list = rail.findViewById(R.id.n4_rail_list);
        list.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
        list.addItemDecoration(new N4HorizontalSpaceDecoration(gap));
        if (adapter == n4Related) {
            list.setItemAnimator(null); // Posters fade in by themselves.
        }
        list.setAdapter(adapter);
    }

    // endregion

    // region Binding

    private void render(@NonNull N4DetailsViewModel.N4State state) {
        boolean loaded = state.n4Details != null;
        n4Status.setVisibility(loaded ? View.GONE : View.VISIBLE);
        findViewById(R.id.n4_details_progress).setVisibility(state.n4Failed || loaded
                ? View.GONE : View.VISIBLE);
        findViewById(R.id.n4_details_error).setVisibility(state.n4Failed ? View.VISIBLE : View.GONE);
        findViewById(R.id.n4_details_retry).setVisibility(state.n4Failed ? View.VISIBLE : View.GONE);
        if (state.n4Details != null && state.n4Details != n4Shown) {
            n4Shown = state.n4Details;
            bindDetails(state.n4Details);
        }
        setDetailsVisible(loaded);
    }

    /** Hides everything below the title block until the details arrive. */
    private void setDetailsVisible(boolean visible) {
        int[] ids = {R.id.n4_details_actions, R.id.n4_details_play, R.id.n4_details_feedback_prompt,
                R.id.n4_details_feedback};
        for (int id : ids) {
            findViewById(id).setVisibility(visible ? View.VISIBLE : View.GONE);
        }
    }

    private void bindBasics(N4MediaItem item) {
        n4Title.setText(item.getTitle());
        String value = N4Ratings.of(item.getScore());
        n4TmdbRating.setText(value != null ? value : getString(R.string.n4_poster_no_rating));
        TextView year = findViewById(R.id.n4_details_year);
        year.setText(item.getYear() != null ? String.valueOf(item.getYear()) : null);
    }

    private void bindDetails(@NonNull N4MediaDetails details) {
        N4MediaItem item = details.n4Item;
        bindBasics(item);

        TextView cert = findViewById(R.id.n4_details_cert);
        cert.setText(details.n4Certification);
        cert.setVisibility(TextUtils.isEmpty(details.n4Certification) ? View.GONE : View.VISIBLE);

        List<String> genreNames = new ArrayList<>();
        for (N4Genre genre : details.n4Genres) {
            genreNames.add(N4Labels.of(this, genre.n4Name));
        }
        ((TextView) findViewById(R.id.n4_details_genres)).setText(TextUtils.join(", ", genreNames));

        ((TextView) findViewById(R.id.n4_details_year)).setText(yearAndLength(details));
        TextView overview = findViewById(R.id.n4_details_overview);
        overview.setText(details.n4Overview);
        overview.setVisibility(TextUtils.isEmpty(details.n4Overview) ? View.GONE : View.VISIBLE);

        n4TrailerAction.setAlpha(details.n4TrailerKey == null ? 0.4f : 1f);
        bindWatchOptions(details);
        bindSeasons(details);
        bindRails(details);
        bindCredits(details.n4Credits);
    }

    @NonNull
    private String yearAndLength(N4MediaDetails details) {
        List<String> parts = new ArrayList<>();
        if (details.n4Item.getYear() != null) {
            parts.add(String.valueOf(details.n4Item.getYear()));
        }
        if (details.n4SeasonCount != null && details.n4SeasonCount > 0) {
            parts.add(getResources().getQuantityString(R.plurals.n4_details_seasons,
                    details.n4SeasonCount, details.n4SeasonCount));
        } else if (details.n4RuntimeMinutes != null && details.n4RuntimeMinutes > 0) {
            int hours = details.n4RuntimeMinutes / 60;
            int minutes = details.n4RuntimeMinutes % 60;
            if (hours == 0) {
                parts.add(getString(R.string.n4_details_runtime_m, minutes));
            } else if (minutes == 0) {
                parts.add(getString(R.string.n4_details_runtime_h, hours));
            } else {
                parts.add(getString(R.string.n4_details_runtime_hm, hours, minutes));
            }
        }
        return TextUtils.join("    ", parts);
    }

    private void bindWatchOptions(N4MediaDetails details) {
        LinearLayout play = findViewById(R.id.n4_details_play);
        play.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        int count = Math.min(N4_PLAY_ROWS, details.n4WatchOptions.size());
        for (int i = 0; i < count; i++) {
            N4WatchOption option = details.n4WatchOptions.get(i);
            View row = inflater.inflate(R.layout.n4_item_play_row, play, false);
            N4ServiceBadges.apply(row.findViewById(R.id.n4_play_logo), option.n4Service,
                    R.drawable.n4_bg_logo_badge);
            ((TextView) row.findViewById(R.id.n4_play_title))
                    .setText(getString(R.string.n4_details_play_on, option.n4Service.getName()));
            ((TextView) row.findViewById(R.id.n4_play_offer)).setText(option.getLabelRes());
            row.setOnClickListener(v -> N4ServiceApps.play(this, option.n4Service, details.n4WatchLink));
            play.addView(row);
        }

        TextView allOptions = findViewById(R.id.n4_details_all_options);
        boolean hasMore = details.n4WatchOptions.size() > N4_PLAY_ROWS;
        allOptions.setVisibility(hasMore ? View.VISIBLE : View.GONE);
        allOptions.setText(getResources().getQuantityString(R.plurals.n4_details_all_options,
                details.n4WatchOptions.size(), details.n4WatchOptions.size()));
        allOptions.setOnClickListener(v -> {
            if (getSupportFragmentManager().findFragmentByTag(N4AllOptionsSheet.N4_TAG) == null) {
                new N4AllOptionsSheet().show(getSupportFragmentManager(), N4AllOptionsSheet.N4_TAG);
            }
        });

        TextView notStreaming = findViewById(R.id.n4_details_not_streaming);
        boolean none = details.n4WatchOptions.isEmpty();
        notStreaming.setVisibility(none ? View.VISIBLE : View.GONE);
        notStreaming.setText(getString(R.string.n4_details_not_streaming,
                N4Labels.of(this, N4SelectionRepository.getInstance().getCountry().getName())));
        findViewById(R.id.n4_details_streaming_credit).setVisibility(none ? View.GONE : View.VISIBLE);
    }

    private void bindSeasons(N4MediaDetails details) {
        LinearLayout seasons = findViewById(R.id.n4_details_seasons);
        seasons.removeAllViews();
        boolean any = details.n4Item.isTvShow() && !details.n4Seasons.isEmpty();
        findViewById(R.id.n4_details_seasons_title).setVisibility(any ? View.VISIBLE : View.GONE);
        if (!any) {
            return;
        }
        LayoutInflater inflater = LayoutInflater.from(this);
        for (N4SeasonSummary season : details.n4Seasons) {
            View row = inflater.inflate(R.layout.n4_item_season_row, seasons, false);
            row.setTag(season);
            row.setOnClickListener(v -> startActivity(
                    N4EpisodesActivity.intent(this, details.n4Item, season.n4Number)));
            seasons.addView(row);
        }
        bindSeasonProgress(n4ViewModel.getEntry().getValue());
    }

    /** Season names and "N episodes · M seen", refreshed when episodes are marked. */
    private void bindSeasonProgress(@Nullable N4LibraryEntry entry) {
        LinearLayout seasons = findViewById(R.id.n4_details_seasons);
        for (int i = 0; i < seasons.getChildCount(); i++) {
            View row = seasons.getChildAt(i);
            N4SeasonSummary season = (N4SeasonSummary) row.getTag();
            int seen = entry != null
                    ? Math.min(entry.getWatchedCount(season.n4Number), season.n4EpisodeCount) : 0;
            ((TextView) row.findViewById(R.id.n4_season_title)).setText(
                    TextUtils.isEmpty(season.n4Name)
                            ? getString(R.string.n4_details_season_name, season.n4Number)
                            : season.n4Name);
            ((TextView) row.findViewById(R.id.n4_season_meta)).setText(
                    getResources().getQuantityString(R.plurals.n4_details_season_meta,
                            season.n4EpisodeCount, season.n4EpisodeCount, seen));
        }
    }

    private void bindRails(N4MediaDetails details) {
        List<N4MediaCollection> cards = new ArrayList<>();
        for (N4Genre genre : details.n4Genres) {
            N4MediaCollection card = N4TmdbQueries.genreCard(details.n4Item.isTvShow(), genre);
            if (card != null && !cards.contains(card)) {
                cards.add(card);
            }
        }
        n4Related.submit(cards);
        n4ViewModel.loadRelatedPosters(cards);
        n4RelatedRail.setVisibility(cards.isEmpty() ? View.GONE : View.VISIBLE);

        n4Recommended.submit(details.n4Recommendations);
        n4RecommendedRail.setVisibility(details.n4Recommendations.isEmpty() ? View.GONE : View.VISIBLE);

        if (!details.n4Genres.isEmpty()) {
            String genre = N4Labels.of(this, details.n4Genres.get(0).n4Name);
            ((TextView) n4MoreRail.findViewById(R.id.n4_rail_title)).setText(details.n4Item.isTvShow()
                    ? getString(R.string.n4_details_more_shows, genre)
                    : getString(R.string.n4_details_more_movies, genre));
        }
    }

    private void bindCredits(List<N4CreditPerson> credits) {
        ViewGroup cast = findViewById(R.id.n4_details_cast);
        cast.removeAllViews();
        findViewById(R.id.n4_details_cast_title).setVisibility(credits.isEmpty()
                ? View.GONE : View.VISIBLE);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (N4CreditPerson person : credits) {
            View row = inflater.inflate(R.layout.n4_item_person_row, cast, false);
            new N4PersonRowAdapter.N4PersonRowHolder(row).bind(person);
            row.setOnClickListener(v -> N4Navigator.person(this, person.n4PersonId, person.n4Name));
            cast.addView(row);
        }
    }

    private void bindEntry(@Nullable N4LibraryEntry entry) {
        N4MediaItem item = n4ViewModel.getItem();
        boolean tv = item != null && item.isTvShow();
        boolean listed = entry != null && (tv ? entry.isTracked() : entry.isToSee());
        n4ListAction.setActivated(listed);
        ((ImageView) n4ListAction.findViewById(R.id.n4_action_icon))
                .setImageResource(listed ? R.drawable.n4_ic_check : R.drawable.n4_ic_plus);
        ((TextView) n4ListAction.findViewById(R.id.n4_action_label)).setText(tv
                ? (listed ? R.string.n4_details_tracking : R.string.n4_details_track)
                : R.string.n4_details_to_see);

        n4SeenAction.setActivated(entry != null && entry.isSeen());

        int rating = entry == null ? 0 : entry.getRating();
        n4RateAction.setActivated(rating > 0);
        ((TextView) n4RateAction.findViewById(R.id.n4_action_label)).setText(rating > 0
                ? getString(R.string.n4_details_rated, rating) : getString(R.string.n4_details_rate));

        bindSeasonProgress(entry);
    }

    // endregion

    // region Actions

    private void showRateDialog() {
        N4MediaItem item = n4ViewModel.getItem();
        if (item == null) {
            return;
        }
        View view = LayoutInflater.from(this).inflate(R.layout.n4_dialog_rate, null, false);
        RatingBar stars = view.findViewById(R.id.n4_rate_stars);
        stars.setRating(n4ViewModel.getRating());
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.n4_rate_title, item.getTitle()))
                .setView(view)
                .setPositiveButton(R.string.n4_action_save,
                        (dialog, which) -> n4ViewModel.rate(Math.round(stars.getRating())))
                .setNeutralButton(R.string.n4_action_clear, (dialog, which) -> n4ViewModel.rate(0))
                .setNegativeButton(R.string.n4_action_cancel, null)
                .show();
    }

    private void playTrailer() {
        String key = n4Shown != null ? n4Shown.n4TrailerKey : null;
        if (key == null) {
            Toast.makeText(this, R.string.n4_details_no_trailer, Toast.LENGTH_SHORT).show();
            return;
        }
        N4Navigator.trailer(this, key);
    }

    private void share() {
        N4MediaItem item = n4ViewModel.getItem();
        if (item == null) {
            return;
        }
        String link = n4Shown != null && n4Shown.n4WatchLink != null ? n4Shown.n4WatchLink
                : "https://www.themoviedb.org/" + (item.isTvShow() ? "tv/" : "movie/")
                + item.getTmdbId();
        Intent send = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, getString(R.string.n4_share_text, item.getTitle(), link));
        startActivity(Intent.createChooser(send, getString(R.string.n4_share_chooser)));
    }

    @Override
    public void onPosterClick(@NonNull N4MediaItem item) {
        N4Navigator.details(this, item);
    }

    @Override
    public void onPosterMenu(@NonNull View anchor, @NonNull N4MediaItem item) {
        N4PosterMenu.show(anchor, item);
    }

    // endregion
}
