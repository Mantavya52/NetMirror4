package com.example.netmirror4.ui.common;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.TextViewCompat;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4SortOption;

import java.util.EnumMap;
import java.util.Map;

/**
 * "Sort By" panel ({@code layout_sort_panel}). Picking an option checks it and reports it;
 * the screen decides what else to show or hide while the panel is open.
 */
public final class N4SortPanelController {

    public interface N4Listener {
        void onSortChosen(@NonNull N4SortOption option);

        /** The panel was opened or closed. */
        void onSortPanelShown(boolean shown);
    }

    private final View n4Panel;
    private final N4Listener n4Listener;
    private final Map<N4SortOption, TextView> n4Rows = new EnumMap<>(N4SortOption.class);

    public N4SortPanelController(@NonNull View panel, @NonNull N4Listener listener) {
        this.n4Panel = panel;
        this.n4Listener = listener;
        ViewGroup options = panel.findViewById(R.id.n4_sort_options);
        LayoutInflater inflater = LayoutInflater.from(panel.getContext());
        for (N4SortOption option : N4SortOption.values()) {
            TextView row = (TextView) inflater.inflate(R.layout.n4_item_sort_option, options, false);
            row.setText(option.getLabelRes());
            row.setOnClickListener(v -> {
                select(option);
                listener.onSortChosen(option);
            });
            options.addView(row);
            n4Rows.put(option, row);
        }
        panel.findViewById(R.id.n4_sort_close).setOnClickListener(v -> show(false));
    }

    public void select(@Nullable N4SortOption selected) {
        for (Map.Entry<N4SortOption, TextView> entry : n4Rows.entrySet()) {
            boolean on = entry.getKey() == selected;
            TextView row = entry.getValue();
            row.setSelected(on);
            TextViewCompat.setCompoundDrawablesRelativeWithIntrinsicBounds(row, 0, 0,
                    on ? R.drawable.n4_ic_check_small : 0, 0);
        }
    }

    public boolean isShown() {
        return n4Panel.getVisibility() == View.VISIBLE;
    }

    public void show(boolean shown) {
        if (shown == isShown()) {
            return;
        }
        n4Panel.setVisibility(shown ? View.VISIBLE : View.GONE);
        if (shown) {
            n4Panel.setAlpha(0f);
            n4Panel.animate().alpha(1f).setDuration(N4ViewAnimations.N4_DURATION_SHORT).start();
        }
        n4Listener.onSortPanelShown(shown);
    }
}
