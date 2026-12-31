package com.example.netmirror4.data.model;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;

/** A country the user can pick; decides which services and titles are shown. */
public final class N4Country {

    private final String n4Code;
    private final String n4Name;
    @DrawableRes
    private final int n4FlagRes;

    public N4Country(@NonNull String code, @NonNull String name, @DrawableRes int flagRes) {
        this.n4Code = code;
        this.n4Name = name;
        this.n4FlagRes = flagRes;
    }

    @NonNull
    public String getCode() {
        return n4Code;
    }

    @NonNull
    public String getName() {
        return n4Name;
    }

    @DrawableRes
    public int getFlagRes() {
        return n4FlagRes;
    }
}
