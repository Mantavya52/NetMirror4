package com.example.netmirror4.ui.person;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4EpisodeInfo;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.model.N4PersonDetails;
import com.example.netmirror4.data.remote.N4TmdbImages;
import com.example.netmirror4.ui.base.N4BaseActivity;
import com.example.netmirror4.ui.common.N4DefaultPosterLookup;
import com.example.netmirror4.ui.common.N4HorizontalSpaceDecoration;
import com.example.netmirror4.ui.common.N4Images;
import com.example.netmirror4.ui.common.N4Initials;
import com.example.netmirror4.ui.common.N4Navigator;
import com.example.netmirror4.ui.common.N4Labels;
import com.example.netmirror4.ui.common.N4PosterAdapter;
import com.example.netmirror4.ui.language.N4AppLanguage;
import com.example.netmirror4.ui.common.N4PosterMenu;
import com.example.netmirror4.ui.common.N4ToolbarController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;

/** An actor's or director's page, opened from cast rows, search or Popular Actors. */
public class N4PersonActivity extends N4BaseActivity implements N4PosterAdapter.N4Listener {

    private static final String N4_EXTRA_ID = "n4_person_id";
    private static final String N4_EXTRA_NAME = "n4_person_name";
    private static final int N4_BIO_LINES = 5;

    private boolean n4BioExpanded;

    @NonNull
    public static Intent intent(@NonNull Context context, int personId, @NonNull String name) {
        return new Intent(context, N4PersonActivity.class)
                .putExtra(N4_EXTRA_ID, personId)
                .putExtra(N4_EXTRA_NAME, name);
    }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        reopen(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.n4_activity_person);
        applySystemBarPadding(findViewById(R.id.n4_person_root));

        String name = getIntent().getStringExtra(N4_EXTRA_NAME);
        new N4ToolbarController(findViewById(R.id.n4_person_toolbar))
                .setTitle(name != null ? name : "")
                .setNavigation(R.drawable.n4_ic_back, R.string.n4_action_back, v -> finish());
        ((TextView) findViewById(R.id.n4_person_name)).setText(name);
        ((TextView) findViewById(R.id.n4_person_initials)).setText(
                name != null ? N4Initials.of(name) : null);

        N4PersonViewModel viewModel = new ViewModelProvider(this).get(N4PersonViewModel.class);
        viewModel.init(getIntent().getIntExtra(N4_EXTRA_ID, 0));
        findViewById(R.id.n4_person_retry).setOnClickListener(v -> viewModel.load());

        viewModel.getPerson().observe(this, this::bind);
        viewModel.getFailed().observe(this, failed -> {
            boolean error = Boolean.TRUE.equals(failed);
            if (viewModel.getPerson().getValue() == null) {
                findViewById(R.id.n4_person_progress).setVisibility(error ? View.GONE : View.VISIBLE);
                findViewById(R.id.n4_person_error).setVisibility(error ? View.VISIBLE : View.GONE);
                findViewById(R.id.n4_person_retry).setVisibility(error ? View.VISIBLE : View.GONE);
            }
        });
    }

    private void bind(@NonNull N4PersonDetails person) {
        findViewById(R.id.n4_person_status).setVisibility(View.GONE);
        ((TextView) findViewById(R.id.n4_person_name)).setText(person.n4Name);
        ((TextView) findViewById(R.id.n4_person_initials)).setText(N4Initials.of(person.n4Name));
        ImageView photo = findViewById(R.id.n4_person_photo);
        N4Images.loadCircle(photo, N4TmdbImages.profile(person.n4ProfilePath,
                getResources().getDimensionPixelSize(R.dimen.n4_person_photo_size)));

        TextView department = findViewById(R.id.n4_person_department);
        department.setText(N4Labels.ofPerson(this, person.n4Department));
        department.setVisibility(TextUtils.isEmpty(person.n4Department) ? View.GONE : View.VISIBLE);

        TextView born = findViewById(R.id.n4_person_born);
        String bornText = bornLine(person);
        born.setText(bornText);
        born.setVisibility(bornText == null ? View.GONE : View.VISIBLE);

        TextView bio = findViewById(R.id.n4_person_bio);
        TextView toggle = findViewById(R.id.n4_person_bio_toggle);
        bio.setText(person.n4Biography);
        bio.setVisibility(TextUtils.isEmpty(person.n4Biography) ? View.GONE : View.VISIBLE);
        bio.post(() -> {
            boolean longText = bio.getLayout() != null
                    && (bio.getLineCount() > N4_BIO_LINES
                    || bio.getLayout().getEllipsisCount(bio.getLineCount() - 1) > 0);
            toggle.setVisibility(longText ? View.VISIBLE : View.GONE);
        });
        toggle.setOnClickListener(v -> {
            n4BioExpanded = !n4BioExpanded;
            bio.setMaxLines(n4BioExpanded ? Integer.MAX_VALUE : N4_BIO_LINES);
            toggle.setText(n4BioExpanded ? R.string.n4_person_read_less : R.string.n4_person_read_more);
        });

        bindRail(R.id.n4_person_known_for, R.string.n4_person_known_for, person.n4KnownFor);
        bindRail(R.id.n4_person_movies, R.string.n4_person_movies, person.n4Movies);
        bindRail(R.id.n4_person_shows, R.string.n4_person_shows, person.n4Shows);
    }

    @Nullable
    private String bornLine(N4PersonDetails person) {
        LocalDate birthday = N4EpisodeInfo.parseDate(person.n4Birthday);
        LocalDate deathday = N4EpisodeInfo.parseDate(person.n4Deathday);
        if (birthday == null) {
            return null;
        }
        DateTimeFormatter format = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
                .withLocale(N4AppLanguage.locale(this));
        String born = TextUtils.isEmpty(person.n4PlaceOfBirth)
                ? getString(R.string.n4_person_born, format.format(birthday))
                : getString(R.string.n4_person_born_in, format.format(birthday), person.n4PlaceOfBirth);
        return deathday == null ? born
                : born + "\n" + getString(R.string.n4_person_died, format.format(deathday));
    }

    private void bindRail(int railId, @StringRes int titleRes, List<N4MediaItem> items) {
        View rail = findViewById(railId);
        rail.setVisibility(items.isEmpty() ? View.GONE : View.VISIBLE);
        if (items.isEmpty()) {
            return;
        }
        ((TextView) rail.findViewById(R.id.n4_rail_title)).setText(titleRes);
        RecyclerView list = rail.findViewById(R.id.n4_rail_list);
        if (list.getAdapter() == null) {
            list.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
            list.addItemDecoration(new N4HorizontalSpaceDecoration(
                    getResources().getDimensionPixelSize(R.dimen.n4_poster_card_gap)));
            list.setAdapter(new N4PosterAdapter(N4DefaultPosterLookup.get(), this));
        }
        ((N4PosterAdapter) list.getAdapter()).submit(items);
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
