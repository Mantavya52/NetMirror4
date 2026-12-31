package com.example.netmirror4.ui.party;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4BrowseQuery;
import com.example.netmirror4.data.model.N4FilterState;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.model.N4SortOption;
import com.example.netmirror4.data.model.N4StreamingService;
import com.example.netmirror4.data.remote.N4TmdbImages;
import com.example.netmirror4.data.repository.N4SelectionRepository;
import com.example.netmirror4.ui.base.N4NavActivity;
import com.example.netmirror4.ui.common.N4DefaultPosterLookup;
import com.example.netmirror4.ui.common.N4FilterPanelController;
import com.example.netmirror4.ui.common.N4GridSpacingDecoration;
import com.example.netmirror4.ui.common.N4Images;
import com.example.netmirror4.ui.common.N4Navigator;
import com.example.netmirror4.ui.common.N4Ratings;
import com.example.netmirror4.ui.common.N4PosterAdapter;
import com.example.netmirror4.ui.common.N4PosterMenu;
import com.example.netmirror4.ui.common.N4ServiceBadges;
import com.example.netmirror4.ui.common.N4SortPanelController;
import com.example.netmirror4.ui.common.N4TabBarController;
import com.example.netmirror4.ui.common.N4ToolbarController;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Search Party, "pass the phone" style: friends are added by name, then each takes a turn
 * swiping the same cards. Titles everyone liked show under Matches.
 */
public class N4SearchPartyActivity extends N4NavActivity implements N4PosterAdapter.N4Listener {

    private static final int N4_TAB_MATCHES = 1;
    /** Drag past this share of the card's width to vote. */
    private static final float N4_SWIPE_THRESHOLD = 0.3f;
    private static final float N4_MAX_ROTATION = 12f;

    private N4SearchPartyViewModel n4ViewModel;
    private N4TabBarController n4Tabs;
    private N4SortPanelController n4SortPanel;
    private N4FilterPanelController n4FilterPanel;
    private View n4SortFilterButton;
    private View n4SwipePage;
    private View n4MatchesPage;
    private View n4Card;
    private boolean n4CardLeaving;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.n4_activity_search_party);
        applySystemBarPadding(findViewById(R.id.n4_party_root));
        setUpBottomNav(findViewById(R.id.n4_party_bottom_nav));
        new N4ToolbarController(findViewById(R.id.n4_party_toolbar))
                .setTitle(R.string.n4_party_title)
                .setNavigation(R.drawable.n4_ic_back, R.string.n4_action_back, v -> finish());

        n4ViewModel = new ViewModelProvider(this).get(N4SearchPartyViewModel.class);
        n4ViewModel.init(getString(R.string.n4_party_you));

        n4SwipePage = findViewById(R.id.n4_party_swipe_page);
        n4MatchesPage = findViewById(R.id.n4_party_matches_page);
        n4Card = findViewById(R.id.n4_party_card);

        findViewById(R.id.n4_party_invite).setOnClickListener(v -> showPlayersDialog());
        findViewById(R.id.n4_party_chips).setOnClickListener(v -> N4Navigator.editServices(this));
        setUpPanels();

        n4Tabs = new N4TabBarController(findViewById(R.id.n4_party_tabs), R.string.n4_party_tab_swipe,
                R.string.n4_party_tab_matches, this::showTab);
        n4Tabs.select(0, false);
        showTab(0);

        setUpSwiping();
        setUpMatches();

        N4SelectionRepository.getInstance().getVersion().observe(this, version -> bindChips());
        n4ViewModel.getPlayers().observe(this, this::bindPlayers);
        n4ViewModel.getRound().observe(this, this::renderRound);
        n4ViewModel.getNewMatch().observe(this, match -> {
            if (match != null) {
                Toast.makeText(this, getString(R.string.n4_party_match_toast, match.getTitle()),
                        Toast.LENGTH_SHORT).show();
                n4ViewModel.matchShown();
            }
        });
    }

    private void showTab(int index) {
        n4SwipePage.setVisibility(index == N4_TAB_MATCHES ? View.GONE : View.VISIBLE);
        n4MatchesPage.setVisibility(index == N4_TAB_MATCHES ? View.VISIBLE : View.GONE);
    }

    // ---- Settings ----

    private void bindChips() {
        LinearLayout chips = findViewById(R.id.n4_party_chips);
        chips.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        List<N4StreamingService> services = N4SelectionRepository.getInstance().getServices();
        for (N4StreamingService service : services) {
            TextView chip = (TextView) inflater.inflate(R.layout.n4_item_service_chip, chips, false);
            N4ServiceBadges.apply(chip, service, R.drawable.n4_bg_logo_badge);
            chip.setContentDescription(service.getName());
            chips.addView(chip);
        }
        findViewById(R.id.n4_party_chips_scroll)
                .setVisibility(services.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void bindPlayers(@Nullable List<String> names) {
        TextView players = findViewById(R.id.n4_party_players);
        if (names == null || names.size() < 2) {
            players.setVisibility(View.GONE);
            return;
        }
        players.setVisibility(View.VISIBLE);
        players.setText(TextUtils.join(", ", names));
    }

    /** "Sort & Filter" opens both panels; closing either closes both. */
    private void setUpPanels() {
        n4SortFilterButton = findViewById(R.id.n4_party_sort_filter);
        n4SortPanel = new N4SortPanelController(findViewById(R.id.n4_party_sort_panel),
                new N4SortPanelController.N4Listener() {
                    @Override
                    public void onSortChosen(@NonNull N4SortOption option) {
                        n4SortPanel.select(option);
                        n4ViewModel.setSort(option);
                    }

                    @Override
                    public void onSortPanelShown(boolean shown) {
                        if (!shown) {
                            closePanels();
                        }
                    }
                });
        n4FilterPanel = new N4FilterPanelController(findViewById(R.id.n4_party_filter_panel), true,
                new N4FilterPanelController.N4Listener() {
                    @Override
                    public void onFiltersSet(@NonNull N4FilterState filters,
                                             @Nullable N4BrowseQuery.N4Scope scope) {
                        n4ViewModel.setFilters(filters,
                                scope != null ? scope : N4BrowseQuery.N4Scope.BOTH);
                    }

                    @Override
                    public void onFilterPanelShown(boolean shown) {
                        if (!shown) {
                            closePanels();
                        }
                    }
                });
        n4SortPanel.select(n4ViewModel.getSort());
        n4SortFilterButton.setOnClickListener(v -> {
            n4SortFilterButton.setVisibility(View.GONE);
            n4SortPanel.select(n4ViewModel.getSort());
            n4FilterPanel.bind(n4ViewModel.getFilters(), n4ViewModel.getScope());
            n4SortPanel.show(true);
            n4FilterPanel.show(true);
        });
    }

    private void closePanels() {
        n4SortPanel.show(false);
        n4FilterPanel.show(false);
        n4SortFilterButton.setVisibility(View.VISIBLE);
    }

    /** Add or remove players; any change starts a new round. */
    @SuppressLint("InflateParams") // A dialog view has no parent yet.
    private void showPlayersDialog() {
        List<String> names = new ArrayList<>();
        List<String> current = n4ViewModel.getPlayers().getValue();
        if (current != null) {
            names.addAll(current);
        }
        View content = LayoutInflater.from(this).inflate(R.layout.n4_dialog_players, null);
        LinearLayout list = content.findViewById(R.id.n4_players_list);
        EditText field = content.findViewById(R.id.n4_players_name);
        Runnable[] render = new Runnable[1];
        render[0] = () -> {
            list.removeAllViews();
            for (int i = 0; i < names.size(); i++) {
                View row = LayoutInflater.from(this).inflate(R.layout.n4_item_player_row, list, false);
                ((TextView) row.findViewById(R.id.n4_player_name)).setText(names.get(i));
                View remove = row.findViewById(R.id.n4_player_remove);
                int index = i;
                remove.setContentDescription(getString(R.string.n4_cd_remove_player, names.get(i)));
                // The phone's owner always plays.
                remove.setVisibility(i == 0 ? View.INVISIBLE : View.VISIBLE);
                remove.setOnClickListener(v -> {
                    names.remove(index);
                    render[0].run();
                });
                list.addView(row);
            }
        };
        render[0].run();
        Runnable add = () -> {
            String name = field.getText().toString().trim();
            if (!name.isEmpty() && !names.contains(name)) {
                names.add(name);
                render[0].run();
            }
            field.setText(null);
        };
        content.findViewById(R.id.n4_players_add).setOnClickListener(v -> add.run());
        field.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                add.run();
                return true;
            }
            return false;
        });
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.n4_party_players_title)
                .setView(content)
                .setNegativeButton(R.string.n4_action_cancel, null)
                .setPositiveButton(R.string.n4_action_done, (dialog, which) -> {
                    add.run();
                    n4ViewModel.setPlayers(names);
                    n4Tabs.select(0, true);
                    showTab(0);
                })
                .show();
    }

    // ---- Swiping ----

    private void setUpSwiping() {
        findViewById(R.id.n4_party_message_button).setOnClickListener(v -> {
            N4SearchPartyViewModel.N4Round round = n4ViewModel.getRound().getValue();
            if (round != null && round.n4Phase == N4SearchPartyViewModel.N4Phase.DONE) {
                n4Tabs.select(N4_TAB_MATCHES, true);
                showTab(N4_TAB_MATCHES);
            } else {
                n4ViewModel.start();
            }
        });
        findViewById(R.id.n4_party_message_second_button)
                .setOnClickListener(v -> n4ViewModel.resetRound());
        findViewById(R.id.n4_party_status_retry).setOnClickListener(v -> n4ViewModel.start());
        findViewById(R.id.n4_party_like).setOnClickListener(v -> flingCard(true));
        findViewById(R.id.n4_party_dislike).setOnClickListener(v -> flingCard(false));
        n4Card.setOnClickListener(v -> {
            N4SearchPartyViewModel.N4Round round = n4ViewModel.getRound().getValue();
            if (round != null && round.n4Current != null) {
                N4Navigator.details(this, round.n4Current);
            }
        });
        n4Card.setOnTouchListener(new N4CardDragListener());
    }

    private void renderRound(@Nullable N4SearchPartyViewModel.N4Round round) {
        if (round == null) {
            return;
        }
        View message = findViewById(R.id.n4_party_message_card);
        View swipeArea = findViewById(R.id.n4_party_swipe_area);
        View status = findViewById(R.id.n4_party_status);
        TextView text = findViewById(R.id.n4_party_message_text);
        TextView bold = findViewById(R.id.n4_party_message_bold);
        TextView button = findViewById(R.id.n4_party_message_button);
        View secondButton = findViewById(R.id.n4_party_message_second_button);
        List<String> names = n4ViewModel.getPlayers().getValue();
        String playerName = names != null && round.n4Player < names.size()
                ? names.get(round.n4Player) : getString(R.string.n4_party_you);

        message.setVisibility(View.GONE);
        swipeArea.setVisibility(View.GONE);
        status.setVisibility(View.GONE);
        secondButton.setVisibility(View.GONE);
        switch (round.n4Phase) {
            case INTRO:
                message.setVisibility(View.VISIBLE);
                text.setText(R.string.n4_party_intro);
                bold.setText(R.string.n4_party_intro_bold);
                button.setText(R.string.n4_party_start);
                break;
            case PASS:
                message.setVisibility(View.VISIBLE);
                text.setText(getString(R.string.n4_party_pass_body, playerName));
                bold.setText(getString(R.string.n4_party_pass_title, playerName));
                button.setText(R.string.n4_party_start);
                break;
            case DONE:
                message.setVisibility(View.VISIBLE);
                text.setText(R.string.n4_party_done_body);
                bold.setText(R.string.n4_party_done_title);
                button.setText(R.string.n4_party_see_matches);
                secondButton.setVisibility(View.VISIBLE);
                break;
            case LOADING:
            case EMPTY:
            case FAILED:
                status.setVisibility(View.VISIBLE);
                boolean loading = round.n4Phase == N4SearchPartyViewModel.N4Phase.LOADING;
                findViewById(R.id.n4_party_status_progress)
                        .setVisibility(loading ? View.VISIBLE : View.GONE);
                TextView statusText = findViewById(R.id.n4_party_status_text);
                statusText.setVisibility(loading ? View.GONE : View.VISIBLE);
                statusText.setText(round.n4Phase == N4SearchPartyViewModel.N4Phase.EMPTY
                        ? R.string.n4_party_deck_empty : R.string.n4_error_load);
                findViewById(R.id.n4_party_status_retry).setVisibility(
                        round.n4Phase == N4SearchPartyViewModel.N4Phase.FAILED
                                ? View.VISIBLE : View.GONE);
                break;
            case SWIPING:
            default:
                swipeArea.setVisibility(View.VISIBLE);
                ((TextView) findViewById(R.id.n4_party_turn))
                        .setText(getString(R.string.n4_party_now_swiping, playerName));
                ((TextView) findViewById(R.id.n4_party_progress)).setText(getString(
                        R.string.n4_party_progress, round.n4Card + 1, round.n4DeckSize));
                if (round.n4Current != null) {
                    bindCard(round.n4Current);
                }
                break;
        }
    }

    private void bindCard(@NonNull N4MediaItem item) {
        ImageView poster = findViewById(R.id.n4_party_card_poster);
        poster.setClipToOutline(true);
        N4Images.load(poster, N4TmdbImages.poster(item.getPosterPath(),
                getResources().getDimensionPixelSize(R.dimen.n4_swipe_card_width)));
        ((TextView) findViewById(R.id.n4_party_card_title)).setText(item.getTitle());
        List<String> meta = new ArrayList<>();
        meta.add(getString(item.isTvShow() ? R.string.n4_filter_type_tv : R.string.n4_filter_type_movies));
        if (item.getYear() != null) {
            meta.add(String.valueOf(item.getYear()));
        }
        String rating = N4Ratings.of(item.getScore());
        if (rating != null) {
            meta.add(getString(R.string.n4_rating_meta, rating));
        }
        ((TextView) findViewById(R.id.n4_party_card_meta)).setText(String.join(" · ", meta));
        n4Card.setContentDescription(item.getTitle());
        // Bring the next card in from the centre.
        n4Card.animate().cancel();
        n4Card.setTranslationX(0f);
        n4Card.setRotation(0f);
        n4Card.setAlpha(0f);
        n4Card.setScaleX(0.94f);
        n4Card.setScaleY(0.94f);
        n4Card.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(180L).start();
        n4CardLeaving = false;
    }

    /** Throws the card off one side, then records the vote. */
    private void flingCard(boolean like) {
        if (n4CardLeaving) {
            return;
        }
        n4CardLeaving = true;
        float distance = ((View) n4Card.getParent()).getWidth() + n4Card.getWidth();
        n4Card.animate()
                .translationX(like ? distance : -distance)
                .rotation(like ? N4_MAX_ROTATION : -N4_MAX_ROTATION)
                .alpha(0f)
                .setDuration(220L)
                .withEndAction(() -> n4ViewModel.vote(like))
                .start();
    }

    /** Drag the card sideways; let go past the threshold to vote, else it springs back. */
    private final class N4CardDragListener implements View.OnTouchListener {
        private float n4DownX;
        private boolean n4Dragging;

        @SuppressLint("ClickableViewAccessibility") // Taps fall through to performClick().
        @Override
        public boolean onTouch(View view, MotionEvent event) {
            if (n4CardLeaving) {
                return true;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    n4DownX = event.getRawX();
                    n4Dragging = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = event.getRawX() - n4DownX;
                    if (!n4Dragging && Math.abs(dx) > view.getWidth() * 0.04f) {
                        n4Dragging = true;
                        view.getParent().requestDisallowInterceptTouchEvent(true);
                    }
                    if (n4Dragging) {
                        view.setTranslationX(dx);
                        view.setRotation(N4_MAX_ROTATION * dx / Math.max(1, view.getWidth()));
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    if (!n4Dragging) {
                        view.performClick();
                        return true;
                    }
                    float moved = view.getTranslationX();
                    if (Math.abs(moved) > view.getWidth() * N4_SWIPE_THRESHOLD) {
                        flingCard(moved > 0);
                    } else {
                        springBack(view);
                    }
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    springBack(view);
                    return true;
                default:
                    return false;
            }
        }

        private void springBack(View view) {
            view.animate().translationX(0f).rotation(0f).setDuration(160L).start();
        }
    }

    // ---- Matches ----

    private void setUpMatches() {
        N4PosterAdapter posters = new N4PosterAdapter(N4DefaultPosterLookup.get(), this, true);
        RecyclerView list = findViewById(R.id.n4_party_matches);
        list.setLayoutManager(new GridLayoutManager(this,
                getResources().getInteger(R.integer.n4_poster_grid_columns)));
        list.addItemDecoration(new N4GridSpacingDecoration(
                getResources().getDimensionPixelSize(R.dimen.n4_screen_margin),
                getResources().getDimensionPixelSize(R.dimen.n4_browse_grid_gap)));
        list.setAdapter(posters);
        TextView empty = findViewById(R.id.n4_party_matches_empty);
        n4ViewModel.getMatches().observe(this, matches -> {
            posters.submit(matches);
            n4Tabs.setSecondText(getString(R.string.n4_party_tab_matches, matches.size()));
            empty.setVisibility(matches.isEmpty() ? View.VISIBLE : View.GONE);
            empty.setText(n4ViewModel.isRoundDone() ? R.string.n4_party_no_matches_done
                    : R.string.n4_party_no_matches);
        });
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
