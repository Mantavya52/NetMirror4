package com.example.netmirror4.ui.discover;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.util.Consumer;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4Person;
import com.example.netmirror4.data.remote.N4TmdbImages;
import com.example.netmirror4.ui.common.N4Images;
import com.example.netmirror4.ui.common.N4Initials;

import java.util.ArrayList;
import java.util.List;

/**
 * "Popular Actors & Directors" cards. The initials show until the profile photo loads,
 * or stay when there is no photo. Empty cards stand in while the row loads.
 */
class N4PersonAdapter extends RecyclerView.Adapter<N4PersonAdapter.N4PersonViewHolder> {

    private final Consumer<N4Person> n4OnClick;
    private final List<N4Person> n4People = new ArrayList<>();
    private int n4PlaceholderCount;

    N4PersonAdapter(@NonNull Consumer<N4Person> onClick) {
        this.n4OnClick = onClick;
    }

    @SuppressLint("NotifyDataSetChanged") // Whole list is swapped when the row is re-bound.
    void submit(@NonNull List<N4Person> newPeople) {
        n4People.clear();
        n4People.addAll(newPeople);
        n4PlaceholderCount = 0;
        notifyDataSetChanged();
    }

    @SuppressLint("NotifyDataSetChanged")
    void showPlaceholders(int count) {
        n4People.clear();
        n4PlaceholderCount = count;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public N4PersonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.n4_item_person_card, parent, false);
        return new N4PersonViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull N4PersonViewHolder holder, int position) {
        if (n4People.isEmpty()) {
            holder.bindPlaceholder();
            holder.itemView.setOnClickListener(null);
        } else {
            N4Person person = n4People.get(position);
            holder.bind(person);
            holder.itemView.setOnClickListener(v -> n4OnClick.accept(person));
        }
    }

    @Override
    public void onViewRecycled(@NonNull N4PersonViewHolder holder) {
        N4Images.clear(holder.n4Photo);
    }

    @Override
    public int getItemCount() {
        return n4People.isEmpty() ? n4PlaceholderCount : n4People.size();
    }

    static final class N4PersonViewHolder extends RecyclerView.ViewHolder {
        final TextView n4Avatar;
        final ImageView n4Photo;
        final TextView n4Name;
        private final int n4PhotoSizePx;

        N4PersonViewHolder(@NonNull View itemView) {
            super(itemView);
            n4Avatar = itemView.findViewById(R.id.n4_person_avatar);
            n4Photo = itemView.findViewById(R.id.n4_person_photo);
            n4Name = itemView.findViewById(R.id.n4_person_name);
            n4PhotoSizePx = itemView.getResources().getDimensionPixelSize(R.dimen.n4_person_avatar_size);
        }

        void bind(@NonNull N4Person person) {
            n4Name.setText(person.getName());
            n4Avatar.setText(N4Initials.of(person.getName()));
            N4Images.loadCircle(n4Photo, N4TmdbImages.profile(person.getProfilePath(), n4PhotoSizePx));
        }

        void bindPlaceholder() {
            n4Name.setText(null);
            n4Avatar.setText(null);
            N4Images.clear(n4Photo);
        }
    }
}
