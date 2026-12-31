package com.example.netmirror4.ui.main;

import android.view.View;

import androidx.annotation.NonNull;

import com.example.netmirror4.R;

import java.util.EnumMap;
import java.util.Map;

/**
 * Wires the three tab views of {@code layout_bottom_nav}. The selected tab is marked with the
 * view's "selected" state, which turns its icon and label magenta (see nav_item_color).
 */
public final class N4BottomNavController {

    public interface N4OnTabSelectedListener {
        void onTabSelected(@NonNull N4MainTab tab);
    }

    private final Map<N4MainTab, View> n4TabViews = new EnumMap<>(N4MainTab.class);

    public N4BottomNavController(@NonNull View navBar, @NonNull N4OnTabSelectedListener listener) {
        n4TabViews.put(N4MainTab.DISCOVER, navBar.findViewById(R.id.n4_nav_discover));
        n4TabViews.put(N4MainTab.WATCH_NEXT, navBar.findViewById(R.id.n4_nav_watch_next));
        n4TabViews.put(N4MainTab.SETTINGS, navBar.findViewById(R.id.n4_nav_settings));
        for (Map.Entry<N4MainTab, View> entry : n4TabViews.entrySet()) {
            N4MainTab tab = entry.getKey();
            entry.getValue().setOnClickListener(v -> listener.onTabSelected(tab));
        }
    }

    public void select(@NonNull N4MainTab selected) {
        for (Map.Entry<N4MainTab, View> entry : n4TabViews.entrySet()) {
            entry.getValue().setSelected(entry.getKey() == selected);
        }
    }
}
