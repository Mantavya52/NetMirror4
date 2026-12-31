package com.example.netmirror4.ui.roulette;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.netmirror4.data.model.N4BrowseQuery;
import com.example.netmirror4.data.model.N4FilterState;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.repository.N4LoadCallback;
import com.example.netmirror4.data.repository.N4PicksRepository;
import com.example.netmirror4.data.repository.N4SelectionRepository;

import java.util.HashSet;
import java.util.Set;

/** Roulette: one random title on the user's services that matches the filters. */
public class N4RouletteViewModel extends ViewModel {

    private static final String N4_TAG = "N4RouletteViewModel";

    public enum N4Phase { IDLE, SPINNING, RESULT, NONE, FAILED }

    /** Phase plus the picked title (RESULT only). */
    public static final class N4State {
        public final N4Phase n4Phase;
        @Nullable
        public final N4MediaItem n4Pick;

        N4State(@NonNull N4Phase phase, @Nullable N4MediaItem pick) {
            this.n4Phase = phase;
            this.n4Pick = pick;
        }
    }

    private final MutableLiveData<N4State> n4State = new MutableLiveData<>(new N4State(N4Phase.IDLE, null));
    /** Titles already picked this visit, skipped when possible. */
    private final Set<String> n4Picked = new HashSet<>();
    private N4BrowseQuery.N4Scope n4Scope = N4BrowseQuery.N4Scope.BOTH;
    private N4FilterState n4Filters = N4FilterState.any();
    private int n4Generation;
    private boolean n4Cleared;

    @NonNull
    public LiveData<N4State> getState() {
        return n4State;
    }

    @NonNull
    public N4BrowseQuery.N4Scope getScope() {
        return n4Scope;
    }

    @NonNull
    public N4FilterState getFilters() {
        return n4Filters;
    }

    public void setFilters(@NonNull N4FilterState newFilters, @NonNull N4BrowseQuery.N4Scope newScope) {
        n4Filters = newFilters;
        n4Scope = newScope;
    }

    public void spin() {
        N4State current = n4State.getValue();
        if (current != null && current.n4Phase == N4Phase.SPINNING) {
            return;
        }
        int spinGeneration = ++n4Generation;
        n4State.setValue(new N4State(N4Phase.SPINNING, null));
        N4SelectionRepository selection = N4SelectionRepository.getInstance();
        N4PicksRepository.getInstance().spin(n4Scope, n4Filters, selection.getProviderIds(),
                selection.getRegion(), new HashSet<>(n4Picked), new N4LoadCallback<N4MediaItem>() {
                    @Override
                    public void onLoaded(@NonNull N4MediaItem result) {
                        if (n4Cleared || spinGeneration != n4Generation) {
                            return;
                        }
                        n4Picked.add(result.getKey());
                        n4State.setValue(new N4State(N4Phase.RESULT, result));
                    }

                    @Override
                    public void onFailed(@NonNull Exception error) {
                        if (n4Cleared || spinGeneration != n4Generation) {
                            return;
                        }
                        Log.w(N4_TAG, "Spin failed", error);
                        boolean none = error instanceof N4PicksRepository.N4NoMatchException;
                        n4State.setValue(new N4State(none ? N4Phase.NONE : N4Phase.FAILED, null));
                    }
                });
    }

    @Override
    protected void onCleared() {
        n4Cleared = true;
    }
}
