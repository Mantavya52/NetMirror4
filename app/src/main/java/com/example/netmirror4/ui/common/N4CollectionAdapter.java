package com.example.netmirror4.ui.common;

import android.annotation.SuppressLint;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.util.Consumer;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4MediaCollection;
import com.example.netmirror4.data.remote.N4TmdbImages;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Genre and "Featured Collections" cards, tinted with each card's colour or showing a poster. */
public class N4CollectionAdapter extends RecyclerView.Adapter<N4CollectionAdapter.N4CollectionViewHolder> {

    @Nullable
    private final Consumer<N4MediaCollection> n4OnClick;
    private final List<N4MediaCollection> n4Collections = new ArrayList<>();
    /** Poster paths by collection id; cards without one keep their colour. */
    private final Map<String, String> n4Posters = new HashMap<>();

    public N4CollectionAdapter(@Nullable Consumer<N4MediaCollection> onClick) {
        this.n4OnClick = onClick;
    }

    @SuppressLint("NotifyDataSetChanged") // Whole list is swapped when the row is re-bound.
    public void submit(@NonNull List<N4MediaCollection> newCollections) {
        n4Collections.clear();
        n4Collections.addAll(newCollections);
        notifyDataSetChanged();
    }

    /** Adds posters as they arrive; only the cards that changed are redrawn. */
    public void setPosters(@NonNull Map<String, String> newPosters) {
        for (int i = 0; i < n4Collections.size(); i++) {
            String id = n4Collections.get(i).getId();
            String path = newPosters.get(id);
            if (path != null && !Objects.equals(path, n4Posters.put(id, path))) {
                notifyItemChanged(i);
            }
        }
    }

    @NonNull
    @Override
    public N4CollectionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.n4_item_collection_card, parent, false);
        return new N4CollectionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull N4CollectionViewHolder holder, int position) {
        N4MediaCollection collection = n4Collections.get(position);
        holder.n4Title.setText(N4Labels.of(holder.itemView.getContext(), collection.getName()));
        String poster = n4Posters.get(collection.getId());
        // A poster sits on a dark card instead of the colour, so the title stays readable.
        ViewCompat.setBackgroundTintList(holder.itemView, ColorStateList.valueOf(poster == null
                ? collection.getTint()
                : ContextCompat.getColor(holder.itemView.getContext(), R.color.n4_background)));
        holder.itemView.setForeground(poster == null ? holder.n4Split : null);
        holder.n4Poster.setVisibility(poster == null ? View.GONE : View.VISIBLE);
        N4Images.load(holder.n4Poster, N4TmdbImages.poster(poster, holder.itemView.getResources()
                .getDimensionPixelSize(R.dimen.n4_collection_card_width)));
        holder.itemView.setOnClickListener(n4OnClick == null ? null
                : v -> n4OnClick.accept(collection));
    }

    @Override
    public int getItemCount() {
        return n4Collections.size();
    }

    static final class N4CollectionViewHolder extends RecyclerView.ViewHolder {
        final TextView n4Title;
        final ImageView n4Poster;
        @Nullable
        final Drawable n4Split;

        N4CollectionViewHolder(@NonNull View itemView) {
            super(itemView);
            n4Title = itemView.findViewById(R.id.n4_collection_title);
            n4Poster = itemView.findViewById(R.id.n4_collection_poster);
            n4Split = itemView.getForeground();
            itemView.setClipToOutline(true);
        }
    }
}
