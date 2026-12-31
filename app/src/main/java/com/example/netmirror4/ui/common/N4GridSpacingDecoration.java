package com.example.netmirror4.ui.common;

import android.graphics.Rect;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

/**
 * Even gaps for poster grids: {@code edge} at the screen sides, {@code gap} between columns
 * and rows, every column the same width. Full-width items (headers, footers) get no offsets.
 */
public final class N4GridSpacingDecoration extends RecyclerView.ItemDecoration {

    private final int n4Edge;
    private final int n4Gap;

    public N4GridSpacingDecoration(int edge, int gap) {
        this.n4Edge = edge;
        this.n4Gap = gap;
    }

    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view,
                               @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        if (!(view.getLayoutParams() instanceof GridLayoutManager.LayoutParams)
                || !(parent.getLayoutManager() instanceof GridLayoutManager)) {
            return;
        }
        GridLayoutManager.LayoutParams params =
                (GridLayoutManager.LayoutParams) view.getLayoutParams();
        int spans = ((GridLayoutManager) parent.getLayoutManager()).getSpanCount();
        if (params.getSpanSize() >= spans) {
            return;
        }
        int column = params.getSpanIndex();
        // Each cell gives up the same total width; the outer cells keep "edge" at the sides.
        float perCell = (2f * n4Edge + (spans - 1) * n4Gap) / spans;
        int start = Math.round(n4Edge + column * (n4Gap - perCell));
        int end = Math.round(perCell) - start;
        boolean rtl = parent.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        outRect.left = rtl ? end : start;
        outRect.right = rtl ? start : end;
        outRect.bottom = n4Gap;
    }
}
