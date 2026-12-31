package com.example.netmirror4.ui.watchnext;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4EpisodeCard;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.remote.N4TmdbImages;
import com.example.netmirror4.ui.common.N4DefaultPosterLookup;
import com.example.netmirror4.ui.common.N4GridSpacingDecoration;
import com.example.netmirror4.ui.common.N4Images;
import com.example.netmirror4.ui.common.N4Navigator;
import com.example.netmirror4.ui.common.N4PosterAdapter;
import com.example.netmirror4.ui.common.N4PosterMenu;
import com.example.netmirror4.ui.common.N4StatusAdapter;
import com.example.netmirror4.ui.common.N4SubTabsController;
import com.example.netmirror4.ui.common.N4TabBarController;
import com.example.netmirror4.ui.common.N4ToolbarController;
import com.example.netmirror4.ui.common.N4ViewAdapter;

import java.util.Collections;
import java.util.List;

/**
 * Watch Next tab. TV: All Tracked TV, then next episodes to watch (Continue Watching) or
 * upcoming ones (Coming Soon). Movies: To See and Seen It grids.
 */
public class N4WatchNextFragment extends Fragment implements N4PosterAdapter.N4Listener {

    private static final int N4_TAB_TV = 0;
    /** Wide TMDB pictures for the empty lists: Rick and Morty, and Stranger Things. */
    private static final String N4_ART_CONTINUE = "/iFOkrSrJRwE27PwbyQeYLlMJXzw.jpg";
    private static final String N4_ART_COMING_SOON = "/9P4IIMYY3HifqeruZq0ZZ9g7YUi.jpg";

    private N4WatchNextViewModel n4ViewModel;
    private RecyclerView n4TvList;
    private RecyclerView n4MovieList;

    private N4EpisodeCardAdapter n4Cards;
    private N4StatusAdapter n4EpisodeStatus;
    private N4ViewAdapter n4TvEmpty;
    private TextView n4TvEmptyText;
    private ImageView n4TvEmptyArt;
    private TextView n4TvEmptyCaption;
    private N4SubTabsController n4EpisodeTabs;

    private N4PosterAdapter n4Movies;
    private N4ViewAdapter n4MovieEmpty;
    private TextView n4MovieEmptyText;
    private N4SubTabsController n4MovieTabs;

    public N4WatchNextFragment() {
        super(R.layout.n4_fragment_watch_next);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        n4ViewModel = new ViewModelProvider(this).get(N4WatchNextViewModel.class);
        new N4ToolbarController(view.findViewById(R.id.n4_watch_next_toolbar))
                .setTitle(R.string.n4_nav_watch_next);

        n4TvList = view.findViewById(R.id.n4_watch_next_tv);
        n4MovieList = view.findViewById(R.id.n4_watch_next_movies);
        N4TabBarController tabs = new N4TabBarController(view.findViewById(R.id.n4_watch_next_tabs),
                R.string.n4_watch_next_tab_tv, R.string.n4_watch_next_tab_movies, this::showTab);
        tabs.select(N4_TAB_TV, false);

        setUpTv();
        setUpMovies();
        showTab(N4_TAB_TV);

        n4ViewModel.getEpisodes().observe(getViewLifecycleOwner(), state -> renderEpisodes());
        n4ViewModel.getToSee().observe(getViewLifecycleOwner(), items -> renderMovies());
        n4ViewModel.getSeen().observe(getViewLifecycleOwner(), items -> renderMovies());
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden && n4ViewModel != null) {
            n4ViewModel.refresh();
        }
    }

    private void showTab(int index) {
        n4TvList.setVisibility(index == N4_TAB_TV ? View.VISIBLE : View.GONE);
        n4MovieList.setVisibility(index == N4_TAB_TV ? View.GONE : View.VISIBLE);
    }

    private void setUpTv() {
        // The layout manager goes on first: inflating rows into the list needs it.
        n4TvList.setLayoutManager(new LinearLayoutManager(requireContext()));
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        View header = inflater.inflate(R.layout.n4_layout_watch_next_tv_header, n4TvList, false);
        header.findViewById(R.id.n4_watch_next_all_tracked)
                .setOnClickListener(v -> N4Navigator.trackedTv(requireContext()));
        n4EpisodeTabs = new N4SubTabsController(header.findViewById(R.id.n4_watch_next_episode_tabs),
                R.string.n4_watch_next_continue, R.string.n4_watch_next_coming_soon,
                index -> renderEpisodes());
        n4EpisodeTabs.select(0);

        View empty = inflater.inflate(R.layout.n4_layout_watch_next_empty, n4TvList, false);
        n4TvEmptyText = empty.findViewById(R.id.n4_empty_text);
        n4TvEmptyArt = empty.findViewById(R.id.n4_art_poster);
        n4TvEmptyArt.setClipToOutline(true);
        n4TvEmptyArt.setScaleType(ImageView.ScaleType.CENTER_CROP);
        n4TvEmptyCaption = empty.findViewById(R.id.n4_art_caption);
        n4TvEmpty = new N4ViewAdapter(empty);

        n4Cards = new N4EpisodeCardAdapter(card -> N4Navigator.details(requireContext(), card.n4Show),
                n4ViewModel::markSeen);
        n4EpisodeStatus = new N4StatusAdapter(n4ViewModel::retry);
        n4TvList.setAdapter(new ConcatAdapter(new N4ViewAdapter(header), n4Cards, n4EpisodeStatus,
                n4TvEmpty));
    }

    private void setUpMovies() {
        n4Movies = new N4PosterAdapter(N4DefaultPosterLookup.get(), this, true);
        // The layout manager goes on first: inflating rows into the list needs it.
        int columns = getResources().getInteger(R.integer.n4_poster_grid_columns);
        GridLayoutManager layoutManager = new GridLayoutManager(requireContext(), columns);
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                boolean poster = position >= 1 && position <= n4Movies.getItemCount();
                return poster ? 1 : columns;
            }
        });
        n4MovieList.setLayoutManager(layoutManager);

        LayoutInflater inflater = LayoutInflater.from(requireContext());
        View header = inflater.inflate(R.layout.n4_layout_watch_next_movies_header, n4MovieList, false);
        n4MovieTabs = new N4SubTabsController(header.findViewById(R.id.n4_watch_next_movie_tabs),
                R.string.n4_watch_next_to_see, R.string.n4_watch_next_seen, index -> renderMovies());
        n4MovieTabs.select(0);

        View empty = inflater.inflate(R.layout.n4_layout_watch_next_empty, n4MovieList, false);
        empty.findViewById(R.id.n4_empty_art).setVisibility(View.GONE);
        n4MovieEmptyText = empty.findViewById(R.id.n4_empty_text);
        n4MovieEmpty = new N4ViewAdapter(empty);

        n4MovieList.addItemDecoration(new N4GridSpacingDecoration(
                getResources().getDimensionPixelSize(R.dimen.n4_screen_margin),
                getResources().getDimensionPixelSize(R.dimen.n4_browse_grid_gap)));
        n4MovieList.setAdapter(new ConcatAdapter(new N4ViewAdapter(header), n4Movies, n4MovieEmpty));
    }

    private void renderEpisodes() {
        N4WatchNextViewModel.N4EpisodesState state = n4ViewModel.getEpisodes().getValue();
        if (state == null) {
            return;
        }
        boolean comingSoon = n4EpisodeTabs.getSelected() == 1;
        List<N4EpisodeCard> list = comingSoon ? state.n4ComingSoon : state.n4ContinueWatching;
        n4Cards.setUpcoming(comingSoon);
        n4Cards.submitList(list);

        if (state.n4Loading && list.isEmpty()) {
            n4EpisodeStatus.show(N4StatusAdapter.N4State.LOADING, null);
        } else if (state.n4Failed && list.isEmpty()) {
            n4EpisodeStatus.show(N4StatusAdapter.N4State.ERROR, getString(R.string.n4_error_load));
        } else {
            n4EpisodeStatus.show(N4StatusAdapter.N4State.HIDDEN, null);
        }
        boolean empty = list.isEmpty() && !state.n4Loading && !state.n4Failed;
        n4TvEmpty.setVisible(empty);
        n4TvEmptyText.setText(comingSoon ? R.string.n4_watch_next_empty_soon
                : R.string.n4_watch_next_empty_tv);
        if (empty) {
            n4TvEmptyCaption.setText(comingSoon ? R.string.n4_art_track_show_soon
                    : R.string.n4_art_track_show);
            N4Images.load(n4TvEmptyArt, N4TmdbImages.backdrop(
                    comingSoon ? N4_ART_COMING_SOON : N4_ART_CONTINUE,
                    getResources().getDimensionPixelSize(R.dimen.n4_art_track_poster_width)));
        }
    }

    private void renderMovies() {
        boolean seenTab = n4MovieTabs.getSelected() == 1;
        List<N4MediaItem> list = seenTab ? n4ViewModel.getSeen().getValue()
                : n4ViewModel.getToSee().getValue();
        if (list == null) {
            list = Collections.emptyList();
        }
        n4Movies.submit(list);
        n4MovieEmpty.setVisible(list.isEmpty());
        n4MovieEmptyText.setText(seenTab ? R.string.n4_watch_next_empty_seen
                : R.string.n4_watch_next_empty_to_see);
    }

    @Override
    public void onPosterClick(@NonNull N4MediaItem item) {
        N4Navigator.details(requireContext(), item);
    }

    @Override
    public void onPosterMenu(@NonNull View anchor, @NonNull N4MediaItem item) {
        N4PosterMenu.show(anchor, item);
    }
}
