package com.example.netmirror4.ui.base;

import android.view.View;

import androidx.annotation.NonNull;

import com.example.netmirror4.ui.common.N4NavHost;
import com.example.netmirror4.ui.common.N4Navigator;
import com.example.netmirror4.ui.main.N4BottomNavController;
import com.example.netmirror4.ui.main.N4MainTab;

/**
 * A screen opened from a tab that still shows the bottom navigation bar (browse lists,
 * Roulette, Search Party). Its tab stays selected; tapping any tab goes back home to it.
 */
public abstract class N4NavActivity extends N4BaseActivity implements N4NavHost {

    /** Name of the {@link N4MainTab} the screen was opened from. */
    public static final String N4_EXTRA_NAV_TAB = "n4_nav_tab";

    /** Call once the layout with {@code layout_bottom_nav} is set. */
    protected void setUpBottomNav(@NonNull View navBar) {
        N4BottomNavController controller =
                new N4BottomNavController(navBar, tab -> N4Navigator.tab(this, tab));
        controller.select(getNavTab());
    }

    @NonNull
    @Override
    public N4MainTab getNavTab() {
        String name = getIntent().getStringExtra(N4_EXTRA_NAV_TAB);
        if (name != null) {
            try {
                return N4MainTab.valueOf(name);
            } catch (IllegalArgumentException ignored) {
                // Fall through to Discover.
            }
        }
        return N4MainTab.DISCOVER;
    }
}
