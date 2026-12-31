package com.example.netmirror4.ui.common;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

import com.example.netmirror4.R;

/**
 * Two-tab bar ({@code layout_tab_bar}): selected label is white, the other grey, and the magenta
 * bar slides under the selected tab.
 */
public final class N4TabBarController {

    public interface N4Listener {
        void onTabSelected(int index);
    }

    private final TextView[] n4Tabs = new TextView[2];
    private final View n4Indicator;
    private int n4Selected = -1;

    public N4TabBarController(@NonNull View bar, @StringRes int first, @StringRes int second,
                            @NonNull N4Listener listener) {
        n4Tabs[0] = bar.findViewById(R.id.n4_tab_first);
        n4Tabs[1] = bar.findViewById(R.id.n4_tab_second);
        n4Indicator = bar.findViewById(R.id.n4_tab_indicator);
        n4Tabs[0].setText(first);
        n4Tabs[1].setText(second);
        for (int i = 0; i < n4Tabs.length; i++) {
            int index = i;
            n4Tabs[i].setOnClickListener(v -> {
                if (index != n4Selected) {
                    select(index, true);
                    listener.onTabSelected(index);
                }
            });
        }
        // The indicator is half the bar wide; place it once the bar has a size.
        bar.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            int width = (r - l) / 2;
            ViewGroup.LayoutParams params = n4Indicator.getLayoutParams();
            if (params.width != width) {
                params.width = width;
                n4Indicator.setLayoutParams(params);
                n4Indicator.setTranslationX(offsetFor(n4Selected, width));
            }
        });
    }

    public int getSelected() {
        return n4Selected;
    }

    /** Changes the second label (e.g. "Matches (3)"). */
    public void setSecondText(@NonNull CharSequence text) {
        n4Tabs[1].setText(text);
    }

    public void select(int index, boolean animate) {
        n4Selected = index;
        for (int i = 0; i < n4Tabs.length; i++) {
            n4Tabs[i].setSelected(i == index);
        }
        float target = offsetFor(index, n4Indicator.getLayoutParams().width);
        n4Indicator.animate().cancel();
        if (animate) {
            n4Indicator.animate()
                    .translationX(target)
                    .setDuration(N4ViewAnimations.N4_DURATION_SHORT)
                    .setInterpolator(new FastOutSlowInInterpolator())
                    .start();
        } else {
            n4Indicator.setTranslationX(target);
        }
    }

    private float offsetFor(int index, int width) {
        if (index <= 0) {
            return 0f;
        }
        boolean rtl = n4Indicator.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        return rtl ? -width : width;
    }
}
