package com.example.netmirror4.ui.details;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4EpisodeInfo;
import com.example.netmirror4.data.model.N4LibraryEntry;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.ui.base.N4BaseActivity;
import com.example.netmirror4.ui.common.N4EpisodeDates;
import com.example.netmirror4.ui.common.N4ItemExtras;
import com.example.netmirror4.ui.common.N4StatusAdapter;
import com.example.netmirror4.ui.common.N4ToolbarController;
import com.example.netmirror4.ui.common.N4ViewAdapter;

import java.util.Collections;
import java.util.List;

/** A season's episodes; tap the circle to mark an episode seen (feeds Watch Next). */
public class N4EpisodesActivity extends N4BaseActivity {

    private static final String N4_EXTRA_SEASON = "n4_season";

    private N4EpisodesViewModel n4ViewModel;
    private N4EpisodeAdapter n4Adapter;
    private TextView n4MarkAll;

    @NonNull
    public static Intent intent(@NonNull Context context, @NonNull N4MediaItem show, int season) {
        Intent intent = new Intent(context, N4EpisodesActivity.class).putExtra(N4_EXTRA_SEASON, season);
        N4ItemExtras.put(intent, show);
        return intent;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        N4MediaItem show = N4ItemExtras.get(getIntent().getExtras());
        if (show == null) {
            finish();
            return;
        }
        int season = getIntent().getIntExtra(N4_EXTRA_SEASON, 1);
        setContentView(R.layout.n4_activity_episodes);
        applySystemBarPadding(findViewById(R.id.n4_episodes_root));
        new N4ToolbarController(findViewById(R.id.n4_episodes_toolbar))
                .setTitle(getString(R.string.n4_details_season_name, season))
                .setNavigation(R.drawable.n4_ic_back, R.string.n4_action_back, v -> finish());

        n4ViewModel = new ViewModelProvider(this).get(N4EpisodesViewModel.class);
        n4ViewModel.init(show, season);

        RecyclerView list = findViewById(R.id.n4_episodes_list);
        // The layout manager goes on first: inflating the header into the list needs it.
        list.setLayoutManager(new LinearLayoutManager(this));
        View header = LayoutInflater.from(this).inflate(R.layout.n4_layout_episodes_header, list, false);
        ((TextView) header.findViewById(R.id.n4_episodes_show)).setText(show.getTitle());
        n4MarkAll = header.findViewById(R.id.n4_episodes_mark_all);
        n4MarkAll.setOnClickListener(v -> n4ViewModel.setSeasonWatched(
                !n4ViewModel.isSeasonWatched(n4ViewModel.getEntry().getValue())));

        n4Adapter = new N4EpisodeAdapter(n4ViewModel::setWatched);
        N4StatusAdapter status = new N4StatusAdapter(n4ViewModel::load);
        list.setAdapter(new ConcatAdapter(new N4ViewAdapter(header), n4Adapter, status));

        n4ViewModel.getEpisodes().observe(this, episodes -> {
            n4Adapter.submitList(episodes == null ? Collections.emptyList() : episodes);
            updateMarkAll();
            if (episodes == null) {
                status.show(Boolean.TRUE.equals(n4ViewModel.getFailed().getValue())
                        ? N4StatusAdapter.N4State.ERROR : N4StatusAdapter.N4State.LOADING,
                        Boolean.TRUE.equals(n4ViewModel.getFailed().getValue())
                                ? getString(R.string.n4_error_load) : null);
            } else {
                status.show(N4StatusAdapter.N4State.HIDDEN, null);
            }
        });
        n4ViewModel.getFailed().observe(this, failed -> {
            if (Boolean.TRUE.equals(failed)) {
                status.show(N4StatusAdapter.N4State.ERROR, getString(R.string.n4_error_load));
            }
        });
        n4ViewModel.getEntry().observe(this, entry -> {
            n4Adapter.setEntry(entry);
            updateMarkAll();
        });
    }

    private void updateMarkAll() {
        List<N4EpisodeInfo> episodes = n4ViewModel.getEpisodes().getValue();
        n4MarkAll.setVisibility(episodes == null || episodes.isEmpty() ? View.GONE : View.VISIBLE);
        n4MarkAll.setText(n4ViewModel.isSeasonWatched(n4ViewModel.getEntry().getValue())
                ? R.string.n4_episodes_unmark_all : R.string.n4_episodes_mark_all);
    }

    /** Episode rows; re-bound when the library's watched set changes. */
    private static final class N4EpisodeAdapter
            extends ListAdapter<N4EpisodeInfo, N4EpisodeAdapter.N4EpisodeHolder> {

        interface N4OnToggle {
            void onToggle(@NonNull N4EpisodeInfo episode, boolean watched);
        }

        private static final DiffUtil.ItemCallback<N4EpisodeInfo> N4_DIFF =
                new DiffUtil.ItemCallback<N4EpisodeInfo>() {
                    @Override
                    public boolean areItemsTheSame(@NonNull N4EpisodeInfo a, @NonNull N4EpisodeInfo b) {
                        return a.getKey().equals(b.getKey());
                    }

                    @Override
                    public boolean areContentsTheSame(@NonNull N4EpisodeInfo a,
                                                      @NonNull N4EpisodeInfo b) {
                        return TextUtils.equals(a.n4Name, b.n4Name)
                                && TextUtils.equals(a.n4AirDate, b.n4AirDate);
                    }
                };

        private final N4OnToggle n4OnToggle;
        @Nullable
        private N4LibraryEntry n4Entry;

        N4EpisodeAdapter(@NonNull N4OnToggle onToggle) {
            super(N4_DIFF);
            this.n4OnToggle = onToggle;
        }

        @android.annotation.SuppressLint("NotifyDataSetChanged") // Every check may change.
        void setEntry(@Nullable N4LibraryEntry newEntry) {
            n4Entry = newEntry;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public N4EpisodeHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new N4EpisodeHolder(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.n4_item_episode_row, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull N4EpisodeHolder holder, int position) {
            N4EpisodeInfo episode = getItem(position);
            Context context = holder.itemView.getContext();
            boolean watched = n4Entry != null
                    && n4Entry.isEpisodeWatched(episode.n4Season, episode.n4Number);
            holder.n4Title.setText(TextUtils.isEmpty(episode.n4Name)
                    ? context.getString(R.string.n4_episode_title_untitled, episode.n4Number)
                    : context.getString(R.string.n4_episode_title, episode.n4Number, episode.n4Name));
            String date = N4EpisodeDates.describe(context, episode);
            holder.n4Meta.setText(date);
            holder.n4Meta.setVisibility(date == null ? View.GONE : View.VISIBLE);
            holder.n4Overview.setText(episode.n4Overview);
            holder.n4Overview.setVisibility(TextUtils.isEmpty(episode.n4Overview)
                    ? View.GONE : View.VISIBLE);
            holder.n4Check.setImageResource(watched ? R.drawable.n4_ic_check_circle
                    : R.drawable.n4_ic_circle_outline);
            holder.n4Check.setContentDescription(context.getString(watched
                    ? R.string.n4_cd_episode_seen : R.string.n4_cd_episode_not_seen));
            holder.n4Check.setOnClickListener(v -> n4OnToggle.onToggle(episode, !watched));
        }

        static final class N4EpisodeHolder extends RecyclerView.ViewHolder {
            final ImageButton n4Check;
            final TextView n4Title;
            final TextView n4Meta;
            final TextView n4Overview;

            N4EpisodeHolder(@NonNull View itemView) {
                super(itemView);
                n4Check = itemView.findViewById(R.id.n4_episode_check);
                n4Title = itemView.findViewById(R.id.n4_episode_title);
                n4Meta = itemView.findViewById(R.id.n4_episode_meta);
                n4Overview = itemView.findViewById(R.id.n4_episode_overview);
            }
        }
    }
}
