package com.example.netmirror4.ui.main;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.netmirror4.R;
import com.example.netmirror4.data.local.N4UserPreferences;
import com.example.netmirror4.ui.base.N4BaseActivity;
import com.example.netmirror4.ui.common.N4NavHost;
import com.example.netmirror4.ui.discover.N4DiscoverFragment;
import com.example.netmirror4.ui.settings.N4SettingsFragment;
import com.example.netmirror4.ui.watchnext.N4WatchNextFragment;

/**
 * Home screen after onboarding: hosts the Discover / Watch Next / Settings tabs.
 * Tabs are kept alive (shown/hidden), so each keeps its scroll position when you come back.
 * Opens on Discover, or on Watch Next when that is set as home; Back from another tab
 * returns to the home tab first.
 */
public class N4MainActivity extends N4BaseActivity implements N4NavHost {

    private static final String N4_STATE_TAB = "n4_selected_tab";
    private static final String N4_EXTRA_TAB = "n4_tab";

    private N4BottomNavController n4BottomNav;
    private N4MainTab n4HomeTab = N4MainTab.DISCOVER;
    @Nullable
    private N4MainTab n4CurrentTab;

    private final OnBackPressedCallback n4BackToHome = new OnBackPressedCallback(false) {
        @Override
        public void handleOnBackPressed() {
            showTab(n4HomeTab);
        }
    };

    /** Brings the home screen to the front on {@code tab}, closing screens above it. */
    @NonNull
    public static Intent intent(@NonNull Context context, @NonNull N4MainTab tab) {
        return new Intent(context, N4MainActivity.class)
                .putExtra(N4_EXTRA_TAB, tab.name())
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.n4_activity_main);
        applySystemBarPadding(findViewById(R.id.n4_main_root));

        n4HomeTab = N4UserPreferences.getInstance().isWatchNextHome()
                ? N4MainTab.WATCH_NEXT : N4MainTab.DISCOVER;
        n4BottomNav = new N4BottomNavController(findViewById(R.id.n4_main_bottom_nav), this::showTab);
        getOnBackPressedDispatcher().addCallback(this, n4BackToHome);

        N4MainTab start = parseTab(savedInstanceState != null
                ? savedInstanceState.getString(N4_STATE_TAB) : null);
        if (start == null) {
            start = parseTab(getIntent().getStringExtra(N4_EXTRA_TAB));
        }
        showTab(start != null ? start : n4HomeTab);
    }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        N4MainTab tab = parseTab(intent.getStringExtra(N4_EXTRA_TAB));
        if (tab != null) {
            showTab(tab);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (n4CurrentTab != null) {
            outState.putString(N4_STATE_TAB, n4CurrentTab.name());
        }
    }

    @NonNull
    @Override
    public N4MainTab getNavTab() {
        return n4CurrentTab != null ? n4CurrentTab : n4HomeTab;
    }

    private void showTab(@NonNull N4MainTab tab) {
        FragmentManager fragments = getSupportFragmentManager();
        if (tab == n4CurrentTab && fragments.findFragmentByTag(tab.name()) != null) {
            return;
        }
        n4CurrentTab = tab;
        n4BottomNav.select(tab);
        n4BackToHome.setEnabled(tab != n4HomeTab);

        FragmentTransaction transaction = fragments.beginTransaction().setReorderingAllowed(true);
        for (N4MainTab each : N4MainTab.values()) {
            Fragment fragment = fragments.findFragmentByTag(each.name());
            if (each == tab) {
                if (fragment == null) {
                    transaction.add(R.id.n4_main_container, createFragment(each), each.name());
                } else {
                    transaction.show(fragment);
                }
            } else if (fragment != null) {
                transaction.hide(fragment);
            }
        }
        transaction.commit();
    }

    @NonNull
    private static Fragment createFragment(@NonNull N4MainTab tab) {
        switch (tab) {
            case WATCH_NEXT:
                return new N4WatchNextFragment();
            case SETTINGS:
                return new N4SettingsFragment();
            case DISCOVER:
            default:
                return new N4DiscoverFragment();
        }
    }

    @Nullable
    private static N4MainTab parseTab(@Nullable String name) {
        if (name == null) {
            return null;
        }
        try {
            return N4MainTab.valueOf(name);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
