package com.example.netmirror4.ui.common;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.remote.N4TmdbImages;

import java.util.ArrayList;
import java.util.List;

/**
 * Poster cards: fixed-width cards in horizontal rows ({@code item_poster_card}) or cards that
 * fill a grid column ({@code item_poster_grid}). Shows grey placeholder cards while loading.
 * Shows the TMDB user rating; the service badge is looked up once a card is shown.
 */
public class N4PosterAdapter extends RecyclerView.Adapter<N4PosterAdapter.N4PosterViewHolder> {

    /** Taps on a card and on its "more" button. */
    public interface N4Listener {
        void onPosterClick(@NonNull N4MediaItem item);

        void onPosterMenu(@NonNull View anchor, @NonNull N4MediaItem item);
    }

    @Nullable
    private final N4PosterLookup n4Lookup;
    @Nullable
    private final N4Listener n4Listener;
    private final boolean n4Grid;
    private final List<N4MediaItem> n4Items = new ArrayList<>();
    private int n4PlaceholderCount;

    /** Horizontal row cards. */
    public N4PosterAdapter(@Nullable N4PosterLookup lookup, @Nullable N4Listener listener) {
        this(lookup, listener, false);
    }

    /**
     * @param lookup finds badges and ratings; null shows neither
     * @param grid   true for cards that fill a grid column
     */
    public N4PosterAdapter(@Nullable N4PosterLookup lookup, @Nullable N4Listener listener,
                         boolean grid) {
        this.n4Lookup = lookup;
        this.n4Listener = listener;
        this.n4Grid = grid;
    }

    /**
     * Shows {@code newItems}. When the new list only adds titles after the current ones
     * (the next page), just the new cards are inserted.
     */
    @SuppressLint("NotifyDataSetChanged")
    public void submit(@NonNull List<N4MediaItem> newItems) {
        int oldSize = n4Items.size();
        boolean appended = n4PlaceholderCount == 0 && oldSize > 0 && newItems.size() > oldSize
                && startsWith(newItems, n4Items);
        n4Items.clear();
        n4Items.addAll(newItems);
        n4PlaceholderCount = 0;
        if (appended) {
            notifyItemRangeInserted(oldSize, newItems.size() - oldSize);
        } else {
            notifyDataSetChanged();
        }
    }

    /** Empty grey cards while the row loads. */
    @SuppressLint("NotifyDataSetChanged")
    public void showPlaceholders(int count) {
        n4Items.clear();
        n4PlaceholderCount = count;
        notifyDataSetChanged();
    }

    private static boolean startsWith(List<N4MediaItem> list, List<N4MediaItem> prefix) {
        for (int i = 0; i < prefix.size(); i++) {
            if (list.get(i) != prefix.get(i)) {
                return false;
            }
        }
        return true;
    }

    @NonNull
    @Override
    public N4PosterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(
                n4Grid ? R.layout.n4_item_poster_grid : R.layout.n4_item_poster_card, parent, false);
        return new N4PosterViewHolder(view, n4Grid);
    }

    @Override
    public void onBindViewHolder(@NonNull N4PosterViewHolder holder, int position) {
        if (n4Items.isEmpty()) {
            holder.bindPlaceholder();
        } else {
            holder.bind(n4Items.get(position), n4Lookup, n4Listener);
        }
    }

    @Override
    public void onViewRecycled(@NonNull N4PosterViewHolder holder) {
        holder.clearImage();
    }

    @Override
    public int getItemCount() {
        return n4Items.isEmpty() ? n4PlaceholderCount : n4Items.size();
    }

    public static final class N4PosterViewHolder extends RecyclerView.ViewHolder {

        private final ImageView n4Poster;
        private final TextView n4TvBadge;
        private final TextView n4ServiceBadge;
        private final TextView n4Title;
        private final View n4Scores;
        private final TextView n4Rating;
        private final View n4Menu;
        private final int n4PosterWidthPx;
        /** Title this card shows now; a badge or rating for another title is dropped. */
        @Nullable
        private String n4BoundKey;

        N4PosterViewHolder(@NonNull View itemView, boolean grid) {
            super(itemView);
            n4Poster = itemView.findViewById(R.id.n4_poster_image);
            n4TvBadge = itemView.findViewById(R.id.n4_poster_tv_badge);
            n4ServiceBadge = itemView.findViewById(R.id.n4_poster_service_badge);
            n4Title = itemView.findViewById(R.id.n4_poster_title);
            n4Scores = itemView.findViewById(R.id.n4_poster_scores);
            n4Rating = itemView.findViewById(R.id.n4_poster_rating);
            n4Menu = itemView.findViewById(R.id.n4_poster_menu);
            if (grid) {
                int columns = itemView.getResources().getInteger(R.integer.n4_poster_grid_columns);
                n4PosterWidthPx = itemView.getResources().getDisplayMetrics().widthPixels / columns;
            } else {
                n4PosterWidthPx = itemView.getResources()
                        .getDimensionPixelSize(R.dimen.n4_poster_card_width);
            }
            // Clip the poster and the info strip to the card's rounded corners.
            itemView.setClipToOutline(true);
        }

        void bind(@NonNull N4MediaItem item, @Nullable N4PosterLookup lookup,
                  @Nullable N4Listener listener) {
            Context context = itemView.getContext();
            String key = item.getKey();
            n4BoundKey = key;

            n4Title.setText(item.getTitle());
            n4Scores.setVisibility(View.VISIBLE);
            n4Menu.setVisibility(View.VISIBLE);
            n4TvBadge.setVisibility(item.isTvShow() ? View.VISIBLE : View.GONE);
            N4Images.load(n4Poster, N4TmdbImages.poster(item.getPosterPath(), n4PosterWidthPx));

            if (listener != null) {
                itemView.setOnClickListener(v -> listener.onPosterClick(item));
                n4Menu.setOnClickListener(v -> listener.onPosterMenu(n4Menu, item));
            } else {
                itemView.setOnClickListener(null);
                n4Menu.setOnClickListener(null);
            }

            n4ServiceBadge.setVisibility(View.GONE);
            if (lookup != null) {
                lookup.findService(item, service -> {
                    if (key.equals(n4BoundKey)) {
                        n4ServiceBadge.setVisibility(View.VISIBLE);
                        N4ServiceBadges.apply(n4ServiceBadge, service, R.drawable.n4_bg_poster_service_badge);
                    }
                });
            }

            String value = N4Ratings.of(item.getScore());
            if (value == null) {
                n4Rating.setText(R.string.n4_poster_no_rating);
                itemView.setContentDescription(item.getTitle());
            } else {
                n4Rating.setText(value);
                itemView.setContentDescription(
                        context.getString(R.string.n4_cd_poster, item.getTitle(), value));
            }
        }

        void bindPlaceholder() {
            n4BoundKey = null;
            clearImage();
            n4Title.setText(null);
            n4Scores.setVisibility(View.INVISIBLE);
            n4Menu.setVisibility(View.INVISIBLE);
            n4TvBadge.setVisibility(View.GONE);
            n4ServiceBadge.setVisibility(View.GONE);
            itemView.setOnClickListener(null);
            itemView.setContentDescription(null);
        }

        void clearImage() {
            N4Images.clear(n4Poster);
        }
    }
}
