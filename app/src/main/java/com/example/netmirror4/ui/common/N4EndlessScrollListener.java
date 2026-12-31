package com.example.netmirror4.ui.common;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

/** Asks for the next page when the list is scrolled near its end. */
public final class N4EndlessScrollListener extends RecyclerView.OnScrollListener {

    /** Load more when this many items or fewer are left below the screen. */
    private static final int N4_THRESHOLD = 8;

    private final Runnable n4LoadMore;

    public N4EndlessScrollListener(@NonNull Runnable loadMore) {
        this.n4LoadMore = loadMore;
    }

    @Override
    public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
        if (dy <= 0 || !(recyclerView.getLayoutManager() instanceof LinearLayoutManager)) {
            return;
        }
        LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
        int last = layoutManager.findLastVisibleItemPosition();
        if (last >= layoutManager.getItemCount() - N4_THRESHOLD) {
            n4LoadMore.run();
        }
    }
}
