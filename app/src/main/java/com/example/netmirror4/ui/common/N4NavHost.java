package com.example.netmirror4.ui.common;

import androidx.annotation.NonNull;

import com.example.netmirror4.ui.main.N4MainTab;

/** A screen with the bottom navigation bar: tells which tab it belongs to. */
public interface N4NavHost {

    @NonNull
    N4MainTab getNavTab();
}
