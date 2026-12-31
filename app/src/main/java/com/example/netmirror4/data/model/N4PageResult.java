package com.example.netmirror4.data.model;

import androidx.annotation.NonNull;

import java.util.List;

/** One page of a long list (browse, search). */
public final class N4PageResult<T> {

    public final List<T> n4Items;
    public final int n4Page;
    public final int n4TotalPages;

    public N4PageResult(@NonNull List<T> items, int page, int totalPages) {
        this.n4Items = items;
        this.n4Page = page;
        this.n4TotalPages = totalPages;
    }

    public boolean hasMore() {
        return n4Page < n4TotalPages;
    }
}
