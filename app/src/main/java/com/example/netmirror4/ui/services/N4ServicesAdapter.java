package com.example.netmirror4.ui.services;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4StreamingService;
import com.example.netmirror4.ui.common.N4SelectableRowViewHolder;

import java.util.Collections;
import java.util.List;
import java.util.Set;

/** Multi-type adapter: intro block, section headers and selectable service cards. */
public class N4ServicesAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    /** Taps on the list; handled by N4SelectServicesActivity. */
    public interface N4Listener {
        void onServiceClick(@NonNull N4StreamingService service);

        /** A section's "+ Add All". */
        void onAddAll(@NonNull List<N4StreamingService> services);

        /** "+ Add All Your Installed Services". */
        void onAddInstalled();
    }

    private static final Object N4_PAYLOAD_SELECTION = new Object();

    private final List<N4ServiceListItem> n4Items;
    private final N4Listener n4Listener;
    private Set<String> n4SelectedIds = Collections.emptySet();

    public N4ServicesAdapter(@NonNull List<N4ServiceListItem> items, @NonNull N4Listener listener) {
        this.n4Items = items;
        this.n4Listener = listener;
    }

    /** Refreshes only rows whose checked state changed. */
    public void setSelectedIds(@NonNull Set<String> ids) {
        Set<String> previous = n4SelectedIds;
        n4SelectedIds = ids;
        for (int i = 0; i < n4Items.size(); i++) {
            N4StreamingService service = n4Items.get(i).getService();
            if (service != null
                    && previous.contains(service.getId()) != ids.contains(service.getId())) {
                notifyItemChanged(i, N4_PAYLOAD_SELECTION);
            }
        }
    }

    @Override
    public int getItemViewType(int position) {
        return n4Items.get(position).getType();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        switch (viewType) {
            case N4ServiceListItem.N4_TYPE_INTRO:
                return new N4IntroHolder(
                        inflater.inflate(R.layout.n4_item_services_intro, parent, false), n4Listener);
            case N4ServiceListItem.N4_TYPE_HEADER:
                return new N4HeaderHolder(inflater.inflate(R.layout.n4_item_section_header, parent, false));
            case N4ServiceListItem.N4_TYPE_SERVICE:
            default:
                return N4SelectableRowViewHolder.create(parent);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        N4ServiceListItem item = n4Items.get(position);
        if (holder instanceof N4HeaderHolder) {
            N4HeaderHolder header = (N4HeaderHolder) holder;
            header.n4Title.setText(item.getHeaderTitleRes());
            header.n4AddAll.setOnClickListener(v -> n4Listener.onAddAll(item.getSectionServices()));
        } else if (holder instanceof N4SelectableRowViewHolder) {
            bindService((N4SelectableRowViewHolder) holder, item.getService());
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position,
                                 @NonNull List<Object> payloads) {
        N4StreamingService service = n4Items.get(position).getService();
        if (payloads.contains(N4_PAYLOAD_SELECTION) && service != null
                && holder instanceof N4SelectableRowViewHolder) {
            ((N4SelectableRowViewHolder) holder).setChecked(n4SelectedIds.contains(service.getId()));
        } else {
            super.onBindViewHolder(holder, position, payloads);
        }
    }

    private void bindService(N4SelectableRowViewHolder holder, N4StreamingService service) {
        Context context = holder.itemView.getContext();
        boolean bundle = service.isFreeBundle();
        holder.bindText(bundle ? context.getString(R.string.n4_free_bundle_name) : service.getName(),
                bundle ? context.getString(R.string.n4_free_bundle_about) : service.getDescription(),
                R.style.TextAppearance_NetMirror4_RowTitle_Bold);
        holder.showBadge(service.getBadgeLabel(), service.getBadgeColor(),
                service.getBadgeTextColor(), service.isFreeBundle());
        holder.setChecked(n4SelectedIds.contains(service.getId()));
        holder.itemView.setOnClickListener(v -> n4Listener.onServiceClick(service));
    }

    @Override
    public int getItemCount() {
        return n4Items.size();
    }

    /** Static text; only the "installed services" link is tappable. */
    static class N4IntroHolder extends RecyclerView.ViewHolder {
        N4IntroHolder(@NonNull View itemView, @NonNull N4Listener listener) {
            super(itemView);
            itemView.findViewById(R.id.n4_services_add_installed)
                    .setOnClickListener(v -> listener.onAddInstalled());
        }
    }

    static class N4HeaderHolder extends RecyclerView.ViewHolder {
        final TextView n4Title;
        final View n4AddAll;

        N4HeaderHolder(@NonNull View itemView) {
            super(itemView);
            n4Title = itemView.findViewById(R.id.n4_section_title);
            n4AddAll = itemView.findViewById(R.id.n4_section_add_all);
        }
    }
}
