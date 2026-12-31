package com.example.netmirror4.ui.discover;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4BrowseQuery;
import com.example.netmirror4.data.model.N4DiscoverRail;
import com.example.netmirror4.data.model.N4MediaCollection;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.model.N4Person;
import com.example.netmirror4.data.model.N4StreamingService;
import com.example.netmirror4.data.repository.N4SelectionRepository;
import com.example.netmirror4.data.repository.N4TmdbQueries;
import com.example.netmirror4.ui.common.N4DefaultPosterLookup;
import com.example.netmirror4.ui.common.N4Navigator;
import com.example.netmirror4.ui.common.N4PosterMenu;

/**
 * Discover tab: pinned search bar and a vertical list of sections
 * (services, browse links, poster rows, Search Party, actors, services, collections, Roulette).
 * Content comes from TMDB and reloads when the user changes their country or services.
 */
public class N4DiscoverFragment extends Fragment implements N4DiscoverActions {

    private N4DiscoverViewModel n4ViewModel;

    public N4DiscoverFragment() {
        super(R.layout.n4_fragment_discover);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        n4ViewModel = new ViewModelProvider(this).get(N4DiscoverViewModel.class);

        view.findViewById(R.id.n4_discover_search_bar)
                .setOnClickListener(v -> N4Navigator.search(requireContext()));

        RecyclerView list = view.findViewById(R.id.n4_discover_list);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        // Rows are re-bound in place when their data arrives. The default cross-fade
        // would build a second copy of each row (and its inner list) instead.
        RecyclerView.ItemAnimator animator = list.getItemAnimator();
        if (animator instanceof SimpleItemAnimator) {
            ((SimpleItemAnimator) animator).setSupportsChangeAnimations(false);
        }
        N4DiscoverAdapter adapter = new N4DiscoverAdapter(N4DefaultPosterLookup.get(), this);
        list.setAdapter(adapter);

        n4ViewModel.getItems().observe(getViewLifecycleOwner(), adapter::submitList);
        N4SelectionRepository.getInstance().getVersion()
                .observe(getViewLifecycleOwner(), n4ViewModel::loadFor);
    }

    private String region() {
        return N4SelectionRepository.getInstance().getRegion();
    }

    @Override
    public void onPosterClick(@NonNull N4MediaItem item) {
        N4Navigator.details(requireContext(), item);
    }

    @Override
    public void onPosterMenu(@NonNull View anchor, @NonNull N4MediaItem item) {
        N4PosterMenu.show(anchor, item);
    }

    @Override
    public void onEditServices() {
        N4Navigator.editServices(requireContext());
    }

    @Override
    public void onEditCountry() {
        N4Navigator.editCountry(requireContext());
    }

    @Override
    public void onLink(@StringRes int titleRes) {
        if (titleRes == R.string.n4_discover_link_movies) {
            N4Navigator.browse(requireContext(), N4TmdbQueries.allMovies(region()),
                    getString(R.string.n4_browse_title_movies));
        } else if (titleRes == R.string.n4_discover_link_tv) {
            N4Navigator.browse(requireContext(), N4TmdbQueries.allTv(region()),
                    getString(R.string.n4_browse_title_tv));
        } else {
            N4Navigator.browse(requireContext(), N4TmdbQueries.recentlyAdded(region()),
                    getString(R.string.n4_browse_title_recent));
        }
    }

    @Override
    public void onViewAll(@NonNull N4DiscoverRail rail) {
        N4Navigator.browse(requireContext(), N4TmdbQueries.rail(rail, region()),
                getString(rail.getTitleRes()));
    }

    @Override
    public void onPerson(@NonNull N4Person person) {
        N4Navigator.person(requireContext(), person.getTmdbId(), person.getName());
    }

    @Override
    public void onService(@NonNull N4StreamingService service) {
        N4BrowseQuery query = N4TmdbQueries.service(service, region());
        if (query == null) {
            return;
        }
        N4Navigator.browse(requireContext(), query,
                service.isFreeBundle() ? getString(R.string.n4_showcase_title_free)
                        : getString(R.string.n4_showcase_title_service, service.getName()));
    }

    @Override
    public void onCollection(@NonNull N4MediaCollection collection) {
        N4Navigator.collection(requireContext(), collection);
    }

    @Override
    public void onPromo(@StringRes int titleRes, @NonNull View button) {
        if (titleRes == R.string.n4_promo_group_title) {
            N4Navigator.searchParty(requireContext());
        } else {
            N4Navigator.roulette(requireContext());
        }
    }

    @Override
    public void onRetry() {
        n4ViewModel.retry();
    }
}
