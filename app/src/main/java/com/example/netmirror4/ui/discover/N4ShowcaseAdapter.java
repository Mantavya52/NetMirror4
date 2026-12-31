package com.example.netmirror4.ui.discover;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.util.Consumer;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.model.N4ServiceShowcase;
import com.example.netmirror4.data.model.N4StreamingService;
import com.example.netmirror4.data.remote.N4TmdbImages;
import com.example.netmirror4.ui.common.N4Images;
import com.example.netmirror4.ui.common.N4ServiceBadges;
import com.example.netmirror4.ui.common.N4PosterLookup;

import java.util.ArrayList;
import java.util.List;

/**
 * "Browse by Service" cards: service badge, headline and the service's first two posters.
 * A showcase with no titles yet is still loading, so its poster slots stay grey.
 */
class N4ShowcaseAdapter extends RecyclerView.Adapter<N4ShowcaseAdapter.N4ShowcaseViewHolder> {

    private static final int N4_SLOTS = 2;

    @Nullable
    private final N4PosterLookup n4Lookup;
    private final Consumer<N4StreamingService> n4OnService;
    private final Consumer<N4MediaItem> n4OnPoster;
    private final List<N4ServiceShowcase> n4Showcases = new ArrayList<>();

    N4ShowcaseAdapter(@Nullable N4PosterLookup lookup, @NonNull Consumer<N4StreamingService> onService,
                    @NonNull Consumer<N4MediaItem> onPoster) {
        this.n4Lookup = lookup;
        this.n4OnService = onService;
        this.n4OnPoster = onPoster;
    }

    @SuppressLint("NotifyDataSetChanged") // Whole list is swapped when the row is re-bound.
    void submit(@NonNull List<N4ServiceShowcase> newShowcases) {
        n4Showcases.clear();
        n4Showcases.addAll(newShowcases);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public N4ShowcaseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.n4_item_service_showcase, parent, false);
        return new N4ShowcaseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull N4ShowcaseViewHolder holder, int position) {
        holder.bind(n4Showcases.get(position), n4Lookup, n4OnService, n4OnPoster);
    }

    @Override
    public void onViewRecycled(@NonNull N4ShowcaseViewHolder holder) {
        holder.clearImages();
    }

    @Override
    public int getItemCount() {
        return n4Showcases.size();
    }

    static final class N4ShowcaseViewHolder extends RecyclerView.ViewHolder {
        private final TextView n4Logo;
        private final TextView n4Title;
        private final View[] n4Posters = new View[N4_SLOTS];
        private final ImageView[] n4Images = new ImageView[N4_SLOTS];
        private final TextView[] n4Badges = new TextView[N4_SLOTS];
        /** Title each slot shows now; a badge that arrives for another title is dropped. */
        private final String[] n4BoundKeys = new String[N4_SLOTS];
        private final int n4PosterWidthPx;

        N4ShowcaseViewHolder(@NonNull View itemView) {
            super(itemView);
            n4Logo = itemView.findViewById(R.id.n4_showcase_logo);
            n4Title = itemView.findViewById(R.id.n4_showcase_title);
            n4Posters[0] = itemView.findViewById(R.id.n4_showcase_poster_start);
            n4Posters[1] = itemView.findViewById(R.id.n4_showcase_poster_end);
            n4Images[0] = itemView.findViewById(R.id.n4_showcase_image_start);
            n4Images[1] = itemView.findViewById(R.id.n4_showcase_image_end);
            n4Badges[0] = itemView.findViewById(R.id.n4_showcase_badge_start);
            n4Badges[1] = itemView.findViewById(R.id.n4_showcase_badge_end);
            n4PosterWidthPx = itemView.getResources()
                    .getDimensionPixelSize(R.dimen.n4_showcase_poster_width);
            for (View poster : n4Posters) {
                poster.setClipToOutline(true);
            }
        }

        void bind(@NonNull N4ServiceShowcase showcase, @Nullable N4PosterLookup lookup,
                  @NonNull Consumer<N4StreamingService> onService,
                  @NonNull Consumer<N4MediaItem> onPoster) {
            Context context = itemView.getContext();
            N4StreamingService service = showcase.getService();
            N4ServiceBadges.apply(n4Logo, service, R.drawable.n4_bg_logo_badge);
            itemView.setOnClickListener(v -> onService.accept(service));
            n4Title.setText(service.isFreeBundle()
                    ? context.getString(R.string.n4_showcase_title_free)
                    : context.getString(R.string.n4_showcase_title_service, service.getName()));

            List<N4MediaItem> items = showcase.getItems();
            boolean loading = items.isEmpty();
            for (int i = 0; i < N4_SLOTS; i++) {
                n4Badges[i].setVisibility(View.GONE);
                n4BoundKeys[i] = null;
                if (loading || i >= items.size()) {
                    N4Images.clear(n4Images[i]);
                    n4Posters[i].setContentDescription(null);
                    n4Posters[i].setOnClickListener(null);
                    // A loading slot stays grey; a missing one keeps its space so cards match.
                    n4Posters[i].setVisibility(loading ? View.VISIBLE : View.INVISIBLE);
                    continue;
                }
                N4MediaItem item = items.get(i);
                String key = item.getKey();
                n4BoundKeys[i] = key;
                n4Posters[i].setVisibility(View.VISIBLE);
                n4Posters[i].setContentDescription(item.getTitle());
                n4Posters[i].setOnClickListener(v -> onPoster.accept(item));
                N4Images.load(n4Images[i], N4TmdbImages.poster(item.getPosterPath(), n4PosterWidthPx));
                if (lookup != null) {
                    int slot = i;
                    lookup.findService(item, found -> {
                        if (key.equals(n4BoundKeys[slot])) {
                            n4Badges[slot].setVisibility(View.VISIBLE);
                            N4ServiceBadges.apply(n4Badges[slot], found,
                                    R.drawable.n4_bg_poster_service_badge);
                        }
                    });
                }
            }
        }

        void clearImages() {
            for (ImageView image : n4Images) {
                N4Images.clear(image);
            }
        }
    }
}
