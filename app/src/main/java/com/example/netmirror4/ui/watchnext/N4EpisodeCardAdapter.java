package com.example.netmirror4.ui.watchnext;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.util.Consumer;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4EpisodeCard;
import com.example.netmirror4.data.remote.N4TmdbImages;
import com.example.netmirror4.ui.common.N4EpisodeDates;
import com.example.netmirror4.ui.common.N4Images;
import com.example.netmirror4.ui.common.N4ServiceBadges;

/** Watch Next episode cards ({@code item_episode_card}). */
class N4EpisodeCardAdapter extends ListAdapter<N4EpisodeCard, N4EpisodeCardAdapter.N4CardHolder> {

    private static final DiffUtil.ItemCallback<N4EpisodeCard> N4_DIFF =
            new DiffUtil.ItemCallback<N4EpisodeCard>() {
                @Override
                public boolean areItemsTheSame(@NonNull N4EpisodeCard a, @NonNull N4EpisodeCard b) {
                    return a.n4Show.getKey().equals(b.n4Show.getKey());
                }

                @Override
                public boolean areContentsTheSame(@NonNull N4EpisodeCard a, @NonNull N4EpisodeCard b) {
                    return a.n4Episode.getKey().equals(b.n4Episode.getKey())
                            && TextUtils.equals(a.n4Episode.n4Name, b.n4Episode.n4Name)
                            && java.util.Objects.equals(a.n4Service, b.n4Service);
                }
            };

    private final Consumer<N4EpisodeCard> n4OnOpen;
    private final Consumer<N4EpisodeCard> n4OnMarkSeen;
    private boolean n4Upcoming;

    N4EpisodeCardAdapter(@NonNull Consumer<N4EpisodeCard> onOpen,
                       @NonNull Consumer<N4EpisodeCard> onMarkSeen) {
        super(N4_DIFF);
        this.n4OnOpen = onOpen;
        this.n4OnMarkSeen = onMarkSeen;
    }

    /** Coming Soon cards can't be marked seen yet. */
    @android.annotation.SuppressLint("NotifyDataSetChanged")
    void setUpcoming(boolean comingSoon) {
        if (n4Upcoming != comingSoon) {
            n4Upcoming = comingSoon;
            notifyDataSetChanged();
        }
    }

    @NonNull
    @Override
    public N4CardHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new N4CardHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.n4_item_episode_card, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull N4CardHolder holder, int position) {
        N4EpisodeCard card = getItem(position);
        Context context = holder.itemView.getContext();
        holder.n4Show.setText(card.n4Show.getTitle());
        String code = context.getString(R.string.n4_episode_code, card.n4Episode.n4Season,
                card.n4Episode.n4Number);
        holder.n4Episode.setText(TextUtils.isEmpty(card.n4Episode.n4Name) ? code
                : code + " · " + card.n4Episode.n4Name);
        String date = N4EpisodeDates.describe(context, card.n4Episode);
        holder.n4Date.setText(date);
        holder.n4Date.setVisibility(date == null ? View.GONE : View.VISIBLE);
        if (card.n4Service != null) {
            holder.n4Service.setVisibility(View.VISIBLE);
            N4ServiceBadges.apply(holder.n4Service, card.n4Service, R.drawable.n4_bg_poster_service_badge);
        } else {
            holder.n4Service.setVisibility(View.GONE);
        }
        N4Images.load(holder.n4Poster, N4TmdbImages.poster(card.n4Show.getPosterPath(),
                holder.n4Poster.getLayoutParams().width));
        holder.n4Seen.setVisibility(n4Upcoming ? View.GONE : View.VISIBLE);
        holder.n4Seen.setOnClickListener(v -> n4OnMarkSeen.accept(card));
        holder.itemView.setOnClickListener(v -> n4OnOpen.accept(card));
    }

    @Override
    public void onViewRecycled(@NonNull N4CardHolder holder) {
        N4Images.clear(holder.n4Poster);
    }

    static final class N4CardHolder extends RecyclerView.ViewHolder {
        final ImageView n4Poster;
        final TextView n4Show;
        final TextView n4Episode;
        final TextView n4Date;
        final TextView n4Service;
        final View n4Seen;

        N4CardHolder(@NonNull View itemView) {
            super(itemView);
            n4Poster = itemView.findViewById(R.id.n4_episode_card_poster);
            n4Show = itemView.findViewById(R.id.n4_episode_card_show);
            n4Episode = itemView.findViewById(R.id.n4_episode_card_episode);
            n4Date = itemView.findViewById(R.id.n4_episode_card_date);
            n4Service = itemView.findViewById(R.id.n4_episode_card_service);
            n4Seen = itemView.findViewById(R.id.n4_episode_card_seen);
            n4Poster.setClipToOutline(true);
        }
    }
}
