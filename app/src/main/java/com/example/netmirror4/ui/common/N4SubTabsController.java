package com.example.netmirror4.ui.common;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.example.netmirror4.R;

/**
 * Small text tabs with a magenta underline under the selected one ({@code layout_sub_tabs}):
 * "Continue Watching / Coming Soon", "To See / Seen It".
 */
public final class N4SubTabsController {

    private final TextView[] n4Labels = new TextView[2];
    private final View[] n4Lines = new View[2];
    private int n4Selected = -1;

    public N4SubTabsController(@NonNull View root, @StringRes int first, @StringRes int second,
                             @NonNull N4TabBarController.N4Listener listener) {
        n4Labels[0] = root.findViewById(R.id.n4_sub_tab_first);
        n4Labels[1] = root.findViewById(R.id.n4_sub_tab_second);
        n4Lines[0] = root.findViewById(R.id.n4_sub_tab_first_line);
        n4Lines[1] = root.findViewById(R.id.n4_sub_tab_second_line);
        n4Labels[0].setText(first);
        n4Labels[1].setText(second);
        for (int i = 0; i < n4Labels.length; i++) {
            int index = i;
            n4Labels[i].setOnClickListener(v -> {
                if (index != n4Selected) {
                    select(index);
                    listener.onTabSelected(index);
                }
            });
        }
    }

    public void select(int index) {
        n4Selected = index;
        for (int i = 0; i < n4Labels.length; i++) {
            n4Labels[i].setSelected(i == index);
            n4Lines[i].setVisibility(i == index ? View.VISIBLE : View.INVISIBLE);
        }
    }

    public int getSelected() {
        return n4Selected;
    }
}
