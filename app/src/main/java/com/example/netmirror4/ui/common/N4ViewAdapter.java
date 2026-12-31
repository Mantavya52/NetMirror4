package com.example.netmirror4.ui.common;

import android.annotation.SuppressLint;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

/**
 * Shows one ready-made view as a list item (a screen's header or empty state inside a
 * ConcatAdapter). The view keeps its own state, so it is never recycled into another item.
 */
public final class N4ViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final View n4View;
    private boolean n4Visible = true;

    /** @param view inflated with the RecyclerView as parent (not attached) */
    public N4ViewAdapter(@NonNull View view) {
        this.n4View = view;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setVisible(boolean show) {
        if (show == n4Visible) {
            return;
        }
        n4Visible = show;
        if (show) {
            notifyItemInserted(0);
        } else {
            notifyItemRemoved(0);
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (n4View.getParent() instanceof ViewGroup) {
            ((ViewGroup) n4View.getParent()).removeView(n4View);
        }
        RecyclerView.ViewHolder holder = new RecyclerView.ViewHolder(n4View) {
        };
        holder.setIsRecyclable(false);
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        // The view is configured directly by its screen.
    }

    @Override
    public int getItemCount() {
        return n4Visible ? 1 : 0;
    }
}
