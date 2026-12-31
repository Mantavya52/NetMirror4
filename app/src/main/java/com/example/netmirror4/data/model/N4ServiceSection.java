package com.example.netmirror4.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import java.util.Collections;
import java.util.List;

/** A titled group of services ("Popular", "Free", ...) on the Selected Services screen. */
public final class N4ServiceSection {

    @StringRes
    private final int n4TitleRes;
    private final List<N4StreamingService> n4Services;

    public N4ServiceSection(@StringRes int titleRes, @NonNull List<N4StreamingService> services) {
        this.n4TitleRes = titleRes;
        this.n4Services = Collections.unmodifiableList(services);
    }

    @StringRes
    public int getTitleRes() {
        return n4TitleRes;
    }

    @NonNull
    public List<N4StreamingService> getServices() {
        return n4Services;
    }
}
