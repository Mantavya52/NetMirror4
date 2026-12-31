package com.example.netmirror4.ui.country;

import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4Country;
import com.example.netmirror4.ui.common.N4Labels;
import com.example.netmirror4.ui.common.N4SelectableRowViewHolder;

import java.util.List;

/** Country cards: flag, name and a single-choice radio. */
public class N4CountryAdapter extends RecyclerView.Adapter<N4SelectableRowViewHolder> {

    public interface N4OnCountryClickListener {
        void onCountryClick(@NonNull N4Country country);
    }

    private static final Object N4_PAYLOAD_SELECTION = new Object();

    private final List<N4Country> n4Countries;
    private final N4OnCountryClickListener n4Listener;
    @Nullable
    private String n4SelectedCode;

    public N4CountryAdapter(@NonNull List<N4Country> countries, @NonNull N4OnCountryClickListener listener) {
        this.n4Countries = countries;
        this.n4Listener = listener;
    }

    /** Updates only the rows whose state changed, so the selection cross-fade can play. */
    public void setSelectedCode(@Nullable String code) {
        String previous = n4SelectedCode;
        n4SelectedCode = code;
        for (int i = 0; i < n4Countries.size(); i++) {
            String itemCode = n4Countries.get(i).getCode();
            if (itemCode.equals(previous) || itemCode.equals(code)) {
                notifyItemChanged(i, N4_PAYLOAD_SELECTION);
            }
        }
    }

    @NonNull
    @Override
    public N4SelectableRowViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return N4SelectableRowViewHolder.create(parent);
    }

    @Override
    public void onBindViewHolder(@NonNull N4SelectableRowViewHolder holder, int position) {
        N4Country country = n4Countries.get(position);
        holder.bindText(N4Labels.of(holder.itemView.getContext(), country.getName()), null,
                R.style.TextAppearance_NetMirror4_RowTitle);
        holder.showFlag(country.getFlagRes());
        holder.setChecked(country.getCode().equals(n4SelectedCode));
        holder.itemView.setOnClickListener(v -> n4Listener.onCountryClick(country));
    }

    @Override
    public void onBindViewHolder(@NonNull N4SelectableRowViewHolder holder, int position,
                                 @NonNull List<Object> payloads) {
        if (payloads.contains(N4_PAYLOAD_SELECTION)) {
            holder.setChecked(n4Countries.get(position).getCode().equals(n4SelectedCode));
        } else {
            super.onBindViewHolder(holder, position, payloads);
        }
    }

    @Override
    public int getItemCount() {
        return n4Countries.size();
    }
}
