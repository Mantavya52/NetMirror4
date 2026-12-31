package com.example.netmirror4.ui.common;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netmirror4.R;

/** List footer ({@code item_status}): a spinner, a message, or an error with Retry. */
public final class N4StatusAdapter extends RecyclerView.Adapter<N4StatusAdapter.N4StatusViewHolder> {

    public enum N4State { HIDDEN, LOADING, MESSAGE, ERROR }

    @Nullable
    private final Runnable n4OnRetry;
    private N4State n4State = N4State.HIDDEN;
    @Nullable
    private CharSequence n4Message;

    public N4StatusAdapter(@Nullable Runnable onRetry) {
        this.n4OnRetry = onRetry;
    }

    public void show(@NonNull N4State newState, @Nullable CharSequence newMessage) {
        boolean wasShown = n4State != N4State.HIDDEN;
        boolean shown = newState != N4State.HIDDEN;
        boolean same = newState == n4State && android.text.TextUtils.equals(newMessage, n4Message);
        n4State = newState;
        n4Message = newMessage;
        if (wasShown && !shown) {
            notifyItemRemoved(0);
        } else if (!wasShown && shown) {
            notifyItemInserted(0);
        } else if (shown && !same) {
            notifyItemChanged(0);
        }
    }

    public boolean isShown() {
        return n4State != N4State.HIDDEN;
    }

    @NonNull
    @Override
    public N4StatusViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.n4_item_status, parent, false);
        return new N4StatusViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull N4StatusViewHolder holder, int position) {
        holder.n4Progress.setVisibility(n4State == N4State.LOADING ? View.VISIBLE : View.GONE);
        holder.n4Message.setVisibility(n4Message != null && n4State != N4State.LOADING
                ? View.VISIBLE : View.GONE);
        holder.n4Message.setText(n4Message);
        holder.n4Retry.setVisibility(n4State == N4State.ERROR && n4OnRetry != null
                ? View.VISIBLE : View.GONE);
        holder.n4Retry.setOnClickListener(v -> {
            if (n4OnRetry != null) {
                n4OnRetry.run();
            }
        });
    }

    @Override
    public int getItemCount() {
        return n4State == N4State.HIDDEN ? 0 : 1;
    }

    static final class N4StatusViewHolder extends RecyclerView.ViewHolder {
        final View n4Progress;
        final TextView n4Message;
        final View n4Retry;

        N4StatusViewHolder(@NonNull View itemView) {
            super(itemView);
            n4Progress = itemView.findViewById(R.id.n4_status_progress);
            n4Message = itemView.findViewById(R.id.n4_status_message);
            n4Retry = itemView.findViewById(R.id.n4_status_retry);
        }
    }
}
