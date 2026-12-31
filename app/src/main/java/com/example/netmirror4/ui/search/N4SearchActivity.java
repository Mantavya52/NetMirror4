package com.example.netmirror4.ui.search;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.ui.base.N4BaseActivity;
import com.example.netmirror4.ui.common.N4DefaultPosterLookup;
import com.example.netmirror4.ui.common.N4EndlessScrollListener;
import com.example.netmirror4.ui.common.N4GridSpacingDecoration;
import com.example.netmirror4.ui.common.N4Navigator;
import com.example.netmirror4.ui.common.N4PersonRowAdapter;
import com.example.netmirror4.ui.common.N4PosterAdapter;
import com.example.netmirror4.ui.common.N4PosterMenu;
import com.example.netmirror4.ui.common.N4StatusAdapter;
import com.example.netmirror4.ui.common.N4TabBarController;

/**
 * Search screen: titles in a poster grid, people in rows. The keyboard opens right away;
 * results follow the text after a short pause.
 */
public class N4SearchActivity extends N4BaseActivity implements N4PosterAdapter.N4Listener {

    private N4SearchViewModel n4ViewModel;
    private RecyclerView n4TitleList;
    private RecyclerView n4PeopleList;
    private View n4Intro;
    private TextView n4IntroText;
    private EditText n4Field;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.n4_activity_search);
        applySystemBarPadding(findViewById(R.id.n4_search_root));
        n4ViewModel = new ViewModelProvider(this).get(N4SearchViewModel.class);

        n4TitleList = findViewById(R.id.n4_search_titles);
        n4PeopleList = findViewById(R.id.n4_search_people);
        n4Intro = findViewById(R.id.n4_search_intro);
        n4IntroText = findViewById(R.id.n4_search_intro_text);
        n4Field = findViewById(R.id.n4_search_field);

        findViewById(R.id.n4_search_close).setOnClickListener(v -> finish());
        setUpPromo(findViewById(R.id.n4_search_promo_party), R.drawable.n4_ic_promo_group,
                R.string.n4_promo_group_title, R.string.n4_promo_group_body,
                R.string.n4_promo_group_button, v -> N4Navigator.searchParty(this));
        setUpPromo(findViewById(R.id.n4_search_promo_roulette), R.drawable.n4_ic_promo_roulette,
                R.string.n4_promo_roulette_title, R.string.n4_promo_roulette_body,
                R.string.n4_promo_roulette_button, v -> N4Navigator.roulette(this));

        N4TabBarController tabs = new N4TabBarController(findViewById(R.id.n4_search_tabs),
                R.string.n4_search_tab_titles, R.string.n4_search_tab_people, index -> {
                    n4ViewModel.setTab(index);
                    render();
                });
        tabs.select(n4ViewModel.getTab(), false);

        setUpTitles();
        setUpPeople();

        n4Field.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                n4ViewModel.setQuery(s.toString());
                render();
            }
        });
        n4Field.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard();
                return true;
            }
            return false;
        });
        if (savedInstanceState == null) {
            n4Field.requestFocus();
        }
        render();
    }

    private void setUpPromo(View card, @DrawableRes int icon, @StringRes int title,
                            @StringRes int body, @StringRes int button,
                            View.OnClickListener onClick) {
        ((ImageView) card.findViewById(R.id.n4_promo_icon)).setImageResource(icon);
        ((TextView) card.findViewById(R.id.n4_promo_title)).setText(title);
        ((TextView) card.findViewById(R.id.n4_promo_body)).setText(body);
        TextView action = card.findViewById(R.id.n4_promo_button);
        action.setText(button);
        action.setOnClickListener(onClick);
    }

    private void setUpTitles() {
        N4PosterAdapter posters = new N4PosterAdapter(N4DefaultPosterLookup.get(), this, true);
        N4StatusAdapter status = new N4StatusAdapter(n4ViewModel::retry);
        int columns = getResources().getInteger(R.integer.n4_poster_grid_columns);
        GridLayoutManager layoutManager = new GridLayoutManager(this, columns);
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return position < posters.getItemCount() ? 1 : columns;
            }
        });
        n4TitleList.setLayoutManager(layoutManager);
        n4TitleList.addItemDecoration(new N4GridSpacingDecoration(
                getResources().getDimensionPixelSize(R.dimen.n4_screen_margin),
                getResources().getDimensionPixelSize(R.dimen.n4_browse_grid_gap)));
        n4TitleList.setAdapter(new ConcatAdapter(posters, status));
        n4TitleList.addOnScrollListener(new N4EndlessScrollListener(n4ViewModel::loadMoreTitles));
        n4TitleList.addOnScrollListener(hideKeyboardOnDrag());

        n4ViewModel.getTitles().observe(this, results -> {
            posters.submit(results.n4Items);
            showStatus(status, results.n4Loading, results.n4Failed,
                    results.n4Items.isEmpty() && !results.n4Query.isEmpty(), results.n4Query);
        });
    }

    private void setUpPeople() {
        N4PersonRowAdapter rows = new N4PersonRowAdapter(
                person -> N4Navigator.person(this, person.n4PersonId, person.n4Name));
        N4StatusAdapter status = new N4StatusAdapter(n4ViewModel::retry);
        n4PeopleList.setLayoutManager(new LinearLayoutManager(this));
        n4PeopleList.setAdapter(new ConcatAdapter(rows, status));
        n4PeopleList.addOnScrollListener(new N4EndlessScrollListener(n4ViewModel::loadMorePeople));
        n4PeopleList.addOnScrollListener(hideKeyboardOnDrag());

        n4ViewModel.getPeople().observe(this, results -> {
            rows.submitList(results.n4Items);
            showStatus(status, results.n4Loading, results.n4Failed,
                    results.n4Items.isEmpty() && !results.n4Query.isEmpty(), results.n4Query);
        });
    }

    private void showStatus(N4StatusAdapter status, boolean loading, boolean failed,
                            boolean empty, String query) {
        if (loading) {
            status.show(N4StatusAdapter.N4State.LOADING, null);
        } else if (failed) {
            status.show(N4StatusAdapter.N4State.ERROR, getString(R.string.n4_error_load));
        } else if (empty) {
            status.show(N4StatusAdapter.N4State.MESSAGE, getString(R.string.n4_search_no_results, query));
        } else {
            status.show(N4StatusAdapter.N4State.HIDDEN, null);
        }
    }

    /** Hint and cards with nothing typed; otherwise the open tab's results. */
    private void render() {
        boolean empty = n4ViewModel.getQuery().isEmpty();
        boolean titles = n4ViewModel.getTab() == N4SearchViewModel.N4_TAB_TITLES;
        n4Intro.setVisibility(empty ? View.VISIBLE : View.GONE);
        n4IntroText.setText(titles ? R.string.n4_search_intro_titles : R.string.n4_search_intro_people);
        n4TitleList.setVisibility(!empty && titles ? View.VISIBLE : View.GONE);
        n4PeopleList.setVisibility(!empty && !titles ? View.VISIBLE : View.GONE);
    }

    private RecyclerView.OnScrollListener hideKeyboardOnDrag() {
        return new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                    hideKeyboard();
                }
            }
        };
    }

    private void hideKeyboard() {
        InputMethodManager keyboard = getSystemService(InputMethodManager.class);
        if (keyboard != null) {
            keyboard.hideSoftInputFromWindow(n4Field.getWindowToken(), 0);
        }
        n4Field.clearFocus();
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
