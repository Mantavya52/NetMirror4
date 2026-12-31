package com.example.netmirror4.ui.common;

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
import com.example.netmirror4.data.model.N4CreditPerson;
import com.example.netmirror4.data.remote.N4TmdbImages;

/** Person rows ({@code item_person_row}): Cast & Crew search results. */
public class N4PersonRowAdapter extends ListAdapter<N4CreditPerson, N4PersonRowAdapter.N4PersonRowHolder> {

    private static final DiffUtil.ItemCallback<N4CreditPerson> N4_DIFF =
            new DiffUtil.ItemCallback<N4CreditPerson>() {
                @Override
                public boolean areItemsTheSame(@NonNull N4CreditPerson a, @NonNull N4CreditPerson b) {
                    return a.n4PersonId == b.n4PersonId;
                }

                @Override
                public boolean areContentsTheSame(@NonNull N4CreditPerson a,
                                                  @NonNull N4CreditPerson b) {
                    return a.n4Name.equals(b.n4Name)
                            && android.text.TextUtils.equals(a.n4Subtitle, b.n4Subtitle)
                            && android.text.TextUtils.equals(a.n4ProfilePath, b.n4ProfilePath);
                }
            };

    private final Consumer<N4CreditPerson> n4OnClick;

    public N4PersonRowAdapter(@NonNull Consumer<N4CreditPerson> onClick) {
        super(N4_DIFF);
        this.n4OnClick = onClick;
    }

    @NonNull
    @Override
    public N4PersonRowHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.n4_item_person_row, parent, false);
        return new N4PersonRowHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull N4PersonRowHolder holder, int position) {
        N4CreditPerson person = getItem(position);
        holder.bind(person);
        holder.itemView.setOnClickListener(v -> n4OnClick.accept(person));
    }

    @Override
    public void onViewRecycled(@NonNull N4PersonRowHolder holder) {
        N4Images.clear(holder.n4Photo);
    }

    /** Binds one row; also used for rows added straight into a layout (details screen). */
    public static final class N4PersonRowHolder extends RecyclerView.ViewHolder {
        final ImageView n4Photo;
        private final TextView n4Initials;
        private final TextView n4Name;
        private final TextView n4Subtitle;
        private final int n4PhotoSizePx;

        public N4PersonRowHolder(@NonNull View itemView) {
            super(itemView);
            n4Photo = itemView.findViewById(R.id.n4_person_row_photo);
            n4Initials = itemView.findViewById(R.id.n4_person_row_initials);
            n4Name = itemView.findViewById(R.id.n4_person_row_name);
            n4Subtitle = itemView.findViewById(R.id.n4_person_row_subtitle);
            n4PhotoSizePx = itemView.getResources().getDimensionPixelSize(R.dimen.n4_person_row_photo);
        }

        public void bind(@NonNull N4CreditPerson person) {
            n4Name.setText(person.n4Name);
            String line = N4Labels.ofPerson(itemView.getContext(), person.n4Subtitle);
            n4Subtitle.setText(line);
            n4Subtitle.setVisibility(line == null ? View.GONE : View.VISIBLE);
            n4Initials.setText(N4Initials.of(person.n4Name));
            N4Images.loadCircle(n4Photo, N4TmdbImages.profile(person.n4ProfilePath, n4PhotoSizePx));
            itemView.setContentDescription(line == null ? person.n4Name
                    : person.n4Name + ", " + line);
        }
    }
}
