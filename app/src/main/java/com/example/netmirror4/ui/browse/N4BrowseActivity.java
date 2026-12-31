package com.example.netmirror4.ui.browse;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4BrowseQuery;
import com.example.netmirror4.data.model.N4FilterState;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.model.N4SortOption;
import com.example.netmirror4.data.repository.N4TmdbQueries;
import com.example.netmirror4.ui.base.N4NavActivity;
import com.example.netmirror4.ui.common.N4CollectionAdapter;
import com.example.netmirror4.ui.common.N4DefaultPosterLookup;
import com.example.netmirror4.ui.common.N4EndlessScrollListener;
import com.example.netmirror4.ui.common.N4FilterPanelController;
import com.example.netmirror4.ui.common.N4GridSpacingDecoration;
import com.example.netmirror4.ui.common.N4HorizontalSpaceDecoration;
import com.example.netmirror4.ui.common.N4Navigator;
import com.example.netmirror4.ui.common.N4PosterAdapter;
import com.example.netmirror4.ui.common.N4PosterMenu;
import com.example.netmirror4.ui.common.N4SortPanelController;
import com.example.netmirror4.ui.common.N4StatusAdapter;
import com.example.netmirror4.ui.common.N4ToolbarController;
import com.example.netmirror4.ui.common.N4ViewAdapter;

/**
 * A browse list: All Movies / All TV / Recently Added (with genre cards), a genre,
 * a collection, a Discover row's "View All", a service, or All Tracked TV.
 * Sort and Filters open panels in place of their buttons; the grid loads more as you scroll.
 */
public class N4BrowseActivity extends N4NavActivity implements N4PosterAdapter.N4Listener {

    static final String N4_EXTRA_QUERY = "n4_query";
    static final String N4_EXTRA_TITLE = "n4_title";
    static final String N4_EXTRA_TRACKED = "n4_tracked";

    private N4BrowseViewModel n4ViewModel;
    private View n4SortButton;
    private View n4FiltersButton;
    private N4SortPanelController n4SortPanel;
    private N4FilterPanelController n4FilterPanel;

    @NonNull
    public static Intent intent(@NonNull Context context, @NonNull N4BrowseQuery query,
                                @NonNull String title) {
        return new Intent(context, N4BrowseActivity.class)
                .putExtra(N4_EXTRA_QUERY, query)
                .putExtra(N4_EXTRA_TITLE, title);
    }

    /** The user's tracked shows ("All Tracked TV"). */
    @NonNull
    public static Intent trackedIntent(@NonNull Context context) {
        return new Intent(context, N4BrowseActivity.class)
                .putExtra(N4_EXTRA_TRACKED, true)
                .putExtra(N4_EXTRA_TITLE, context.getString(R.string.n4_watch_next_all_tracked));
    }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        reopen(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.n4_activity_browse);
        applySystemBarPadding(findViewById(R.id.n4_browse_root));
        setUpBottomNav(findViewById(R.id.n4_browse_bottom_nav));

        String title = getIntent().getStringExtra(N4_EXTRA_TITLE);
        new N4ToolbarController(findViewById(R.id.n4_browse_toolbar))
                .setTitle(title != null ? title : "")
                .setNavigation(R.drawable.n4_ic_back, R.string.n4_action_back, v -> finish())
                .setAction(R.drawable.n4_ic_group, R.string.n4_cd_search_party,
                        v -> N4Navigator.searchParty(this));

        n4ViewModel = new ViewModelProvider(this).get(N4BrowseViewModel.class);

        RecyclerView list = findViewById(R.id.n4_browse_list);
        N4PosterAdapter posters = new N4PosterAdapter(N4DefaultPosterLookup.get(), this, true);
        N4StatusAdapter status = new N4StatusAdapter(n4ViewModel::retry);

        // The layout manager goes on first: inflating the header into the list needs it.
        int columns = getResources().getInteger(R.integer.n4_poster_grid_columns);
        GridLayoutManager layoutManager = new GridLayoutManager(this, columns);
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                // Header first, status last: both span the full width.
                boolean poster = position >= 1 && position <= posters.getItemCount();
                return poster ? 1 : columns;
            }
        });
        list.setLayoutManager(layoutManager);

        View header = LayoutInflater.from(this).inflate(R.layout.n4_layout_browse_header, list, false);
        setUpHeader(header);
        ConcatAdapter adapter = new ConcatAdapter(new N4ViewAdapter(header), posters, status);

        list.addItemDecoration(new N4GridSpacingDecoration(
                getResources().getDimensionPixelSize(R.dimen.n4_screen_margin),
                getResources().getDimensionPixelSize(R.dimen.n4_browse_grid_gap)));
        list.setAdapter(adapter);
        list.addOnScrollListener(new N4EndlessScrollListener(n4ViewModel::loadMore));

        n4ViewModel.getState().observe(this, state -> {
            posters.submit(state.n4Items);
            if (state.n4Loading) {
                status.show(N4StatusAdapter.N4State.LOADING, null);
            } else if (state.n4Failed) {
                status.show(N4StatusAdapter.N4State.ERROR, getString(R.string.n4_error_load));
            } else if (state.n4Items.isEmpty()) {
                status.show(N4StatusAdapter.N4State.MESSAGE, getString(R.string.n4_empty_filters));
            } else {
                status.show(N4StatusAdapter.N4State.HIDDEN, null);
            }
        });
    }

    private void setUpHeader(@NonNull View header) {
        boolean genres = n4ViewModel.showsGenres();
        header.findViewById(R.id.n4_browse_genres_title).setVisibility(genres ? View.VISIBLE : View.GONE);
        RecyclerView genreList = header.findViewById(R.id.n4_browse_genres);
        genreList.setVisibility(genres ? View.VISIBLE : View.GONE);
        if (genres) {
            genreList.setLayoutManager(
                    new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
            genreList.addItemDecoration(new N4HorizontalSpaceDecoration(
                    getResources().getDimensionPixelSize(R.dimen.n4_collection_card_gap)));
            N4CollectionAdapter cards = new N4CollectionAdapter(
                    collection -> N4Navigator.collection(this, collection));
            cards.submit(N4TmdbQueries.genresFor(n4ViewModel.getScope()));
            genreList.setItemAnimator(null); // Posters fade in by themselves.
            genreList.setAdapter(cards);
            n4ViewModel.getGenrePosters().observe(this, cards::setPosters);
        }

        n4SortButton = header.findViewById(R.id.n4_browse_sort);
        n4FiltersButton = header.findViewById(R.id.n4_browse_filters);
        boolean sortable = n4ViewModel.isSortable();

        n4SortPanel = new N4SortPanelController(header.findViewById(R.id.n4_browse_sort_panel),
                new N4SortPanelController.N4Listener() {
                    @Override
                    public void onSortChosen(@NonNull N4SortOption option) {
                        n4ViewModel.setSort(option);
                        n4SortPanel.show(false);
                    }

                    @Override
                    public void onSortPanelShown(boolean shown) {
                        // The open panel takes the place of both buttons.
                        n4SortButton.setVisibility(shown || !sortable ? View.GONE : View.VISIBLE);
                        n4FiltersButton.setVisibility(shown ? View.GONE : View.VISIBLE);
                        if (shown) {
                            n4FilterPanel.show(false);
                        }
                    }
                });
        n4SortPanel.select(n4ViewModel.getSort());

        n4FilterPanel = new N4FilterPanelController(header.findViewById(R.id.n4_browse_filter_panel),
                false, new N4FilterPanelController.N4Listener() {
                    @Override
                    public void onFiltersSet(@NonNull N4FilterState filters,
                                             @Nullable N4BrowseQuery.N4Scope scope) {
                        n4ViewModel.setFilters(filters);
                    }

                    @Override
                    public void onFilterPanelShown(boolean shown) {
                        n4FiltersButton.setVisibility(shown ? View.GONE : View.VISIBLE);
                        if (shown) {
                            n4SortPanel.show(false);
                            n4FilterPanel.bind(n4ViewModel.getFilters(), null);
                        }
                    }
                });

        n4SortButton.setVisibility(sortable ? View.VISIBLE : View.GONE);
        n4SortButton.setOnClickListener(v -> n4SortPanel.show(true));
        n4FiltersButton.setOnClickListener(v -> n4FilterPanel.show(true));
    }

    @Override
    public void onPosterClick(@NonNull N4MediaItem item) {
        N4Navigator.details(this, item);
    }

    @Override
    public void onPosterMenu(@NonNull View anchor, @NonNull N4MediaItem item) {
        N4PosterMenu.show(anchor, item);
    }
}
