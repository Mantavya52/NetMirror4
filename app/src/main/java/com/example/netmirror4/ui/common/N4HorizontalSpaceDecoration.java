package com.example.netmirror4.ui.common;

import android.graphics.Rect;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

/** Adds a fixed gap between the items of a horizontal list (not before the first one). */
public class N4HorizontalSpaceDecoration extends RecyclerView.ItemDecoration {

    private final int n4SpacePx;

    public N4HorizontalSpaceDecoration(int spacePx) {
        this.n4SpacePx = spacePx;
    }

    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view,
                               @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        if (parent.getChildAdapterPosition(view) <= 0) {
            return;
        }
        if (parent.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) {
            outRect.right = n4SpacePx;
        } else {
            outRect.left = n4SpacePx;
        }
    }
}
