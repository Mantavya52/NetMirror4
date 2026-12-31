package com.example.netmirror4.ui.services;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.netmirror4.data.model.N4StreamingService;

import java.util.Collections;
import java.util.List;

/**
 * One row of the flattened services list: the intro block, a section header or a service card.
 */
public final class N4ServiceListItem {

    public static final int N4_TYPE_INTRO = 0;
    public static final int N4_TYPE_HEADER = 1;
    public static final int N4_TYPE_SERVICE = 2;

    private final int n4Type;
    @StringRes
    private final int n4HeaderTitleRes;
    @Nullable
    private final N4StreamingService n4Service;
    /** The services listed under a header (for its "Add All"); empty for other rows. */
    private final List<N4StreamingService> n4SectionServices;

    private N4ServiceListItem(int type, @StringRes int headerTitleRes,
                            @Nullable N4StreamingService service,
                            @NonNull List<N4StreamingService> sectionServices) {
        this.n4Type = type;
        this.n4HeaderTitleRes = headerTitleRes;
        this.n4Service = service;
        this.n4SectionServices = sectionServices;
    }

    @NonNull
    public static N4ServiceListItem intro() {
        return new N4ServiceListItem(N4_TYPE_INTRO, 0, null, Collections.emptyList());
    }

    @NonNull
    public static N4ServiceListItem header(@StringRes int titleRes,
                                         @NonNull List<N4StreamingService> services) {
        return new N4ServiceListItem(N4_TYPE_HEADER, titleRes, null, services);
    }

    @NonNull
    public static N4ServiceListItem service(@NonNull N4StreamingService service) {
        return new N4ServiceListItem(N4_TYPE_SERVICE, 0, service, Collections.emptyList());
    }

    public int getType() {
        return n4Type;
    }

    @StringRes
    public int getHeaderTitleRes() {
        return n4HeaderTitleRes;
    }

    @Nullable
    public N4StreamingService getService() {
        return n4Service;
    }

    @NonNull
    public List<N4StreamingService> getSectionServices() {
        return n4SectionServices;
    }
}
