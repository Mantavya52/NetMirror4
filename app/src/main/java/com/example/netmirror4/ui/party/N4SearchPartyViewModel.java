package com.example.netmirror4.ui.party;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.netmirror4.data.model.N4BrowseQuery;
import com.example.netmirror4.data.model.N4FilterState;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.model.N4SortOption;
import com.example.netmirror4.data.repository.N4LoadCallback;
import com.example.netmirror4.data.repository.N4PicksRepository;
import com.example.netmirror4.data.repository.N4SelectionRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Search Party on one phone: each player in turn swipes the same deck; a title every
 * player liked is a match. Changing players or settings starts a new round.
 */
public class N4SearchPartyViewModel extends ViewModel {

    private static final String N4_TAG = "N4SearchPartyViewModel";
    /** Cards per round: enough to find a match, short enough for everyone to finish. */
    static final int N4_DECK_SIZE = 20;

    public enum N4Phase { INTRO, LOADING, EMPTY, FAILED, SWIPING, PASS, DONE }

    /** Everything the Swipe tab shows. */
    public static final class N4Round {
        public final N4Phase n4Phase;
        public final int n4Player;
        public final int n4Card;
        public final int n4DeckSize;
        @Nullable
        public final N4MediaItem n4Current;

        N4Round(@NonNull N4Phase phase, int player, int card, int deckSize,
              @Nullable N4MediaItem current) {
            this.n4Phase = phase;
            this.n4Player = player;
            this.n4Card = card;
            this.n4DeckSize = deckSize;
            this.n4Current = current;
        }
    }

    private final MutableLiveData<N4Round> n4Round = new MutableLiveData<>();
    private final MutableLiveData<List<N4MediaItem>> n4Matches =
            new MutableLiveData<>(Collections.emptyList());
    private final MutableLiveData<List<String>> n4Players = new MutableLiveData<>();
    /** A title that just became a match; cleared once shown. */
    private final MutableLiveData<N4MediaItem> n4NewMatch = new MutableLiveData<>();

    private final List<N4MediaItem> n4Deck = new ArrayList<>();
    /** Liked titles per player, by item key. */
    private final List<Set<String>> n4Likes = new ArrayList<>();
    private N4BrowseQuery.N4Scope n4Scope = N4BrowseQuery.N4Scope.BOTH;
    private N4SortOption n4Sort = N4SortOption.DEFAULT;
    private N4FilterState n4Filters = N4FilterState.any();
    private N4Phase n4Phase = N4Phase.INTRO;
    private int n4Player;
    private int n4Card;
    private int n4Generation;
    private boolean n4Cleared;

    /** Sets the first player's name ("You") once. */
    public void init(@NonNull String you) {
        if (n4Players.getValue() == null) {
            List<String> list = new ArrayList<>();
            list.add(you);
            n4Players.setValue(Collections.unmodifiableList(list));
            publish();
        }
    }

    @NonNull
    public LiveData<N4Round> getRound() {
        return n4Round;
    }

    @NonNull
    public LiveData<List<N4MediaItem>> getMatches() {
        return n4Matches;
    }

    @NonNull
    public LiveData<List<String>> getPlayers() {
        return n4Players;
    }

    @NonNull
    public LiveData<N4MediaItem> getNewMatch() {
        return n4NewMatch;
    }

    public void matchShown() {
        n4NewMatch.setValue(null);
    }

    @NonNull
    public N4BrowseQuery.N4Scope getScope() {
        return n4Scope;
    }

    @NonNull
    public N4SortOption getSort() {
        return n4Sort;
    }

    @NonNull
    public N4FilterState getFilters() {
        return n4Filters;
    }

    public void setPlayers(@NonNull List<String> names) {
        List<String> current = n4Players.getValue();
        if (current != null && current.equals(names)) {
            return;
        }
        n4Players.setValue(Collections.unmodifiableList(new ArrayList<>(names)));
        resetRound();
    }

    public void setSort(@NonNull N4SortOption option) {
        if (n4Sort != option) {
            n4Sort = option;
            resetRound();
        }
    }

    public void setFilters(@NonNull N4FilterState newFilters, @NonNull N4BrowseQuery.N4Scope newScope) {
        n4Filters = newFilters;
        n4Scope = newScope;
        resetRound();
    }

    /** Back to the intro card: a new deck loads when swiping starts. */
    public void resetRound() {
        n4Generation++;
        n4Deck.clear();
        n4Likes.clear();
        n4Player = 0;
        n4Card = 0;
        n4Phase = N4Phase.INTRO;
        n4Matches.setValue(Collections.emptyList());
        publish();
    }

    /** "Start Swiping" on the intro or pass-the-phone card. */
    public void start() {
        if (n4Phase == N4Phase.PASS) {
            n4Phase = N4Phase.SWIPING;
            publish();
        } else if (n4Deck.isEmpty()) {
            loadDeck();
        } else {
            n4Phase = N4Phase.SWIPING;
            publish();
        }
    }

    private void loadDeck() {
        int loadGeneration = ++n4Generation;
        n4Phase = N4Phase.LOADING;
        publish();
        N4SelectionRepository selection = N4SelectionRepository.getInstance();
        N4PicksRepository.getInstance().loadDeck(n4Scope, n4Sort, n4Filters, selection.getProviderIds(),
                selection.getRegion(), new N4LoadCallback<List<N4MediaItem>>() {
                    @Override
                    public void onLoaded(@NonNull List<N4MediaItem> result) {
                        if (n4Cleared || loadGeneration != n4Generation) {
                            return;
                        }
                        n4Deck.clear();
                        n4Deck.addAll(result.subList(0, Math.min(N4_DECK_SIZE, result.size())));
                        n4Likes.clear();
                        List<String> names = n4Players.getValue();
                        int count = names != null ? names.size() : 1;
                        for (int i = 0; i < count; i++) {
                            n4Likes.add(new HashSet<>());
                        }
                        n4Player = 0;
                        n4Card = 0;
                        n4Phase = n4Deck.isEmpty() ? N4Phase.EMPTY : N4Phase.SWIPING;
                        publish();
                    }

                    @Override
                    public void onFailed(@NonNull Exception error) {
                        if (n4Cleared || loadGeneration != n4Generation) {
                            return;
                        }
                        Log.w(N4_TAG, "Search Party deck failed to load", error);
                        n4Phase = N4Phase.FAILED;
                        publish();
                    }
                });
    }

    /** The current player's vote on the current card. */
    public void vote(boolean like) {
        if (n4Phase != N4Phase.SWIPING || n4Card >= n4Deck.size()) {
            return;
        }
        N4MediaItem item = n4Deck.get(n4Card);
        if (like) {
            n4Likes.get(n4Player).add(item.getKey());
            if (n4Player == n4Likes.size() - 1 && n4Likes.size() > 1 && likedByAll(item)) {
                n4NewMatch.setValue(item);
            }
        }
        n4Card++;
        if (n4Card >= n4Deck.size()) {
            if (n4Player + 1 < n4Likes.size()) {
                n4Player++;
                n4Card = 0;
                n4Phase = N4Phase.PASS;
            } else {
                n4Phase = N4Phase.DONE;
            }
        }
        updateMatches();
        publish();
    }

    private boolean likedByAll(N4MediaItem item) {
        for (Set<String> playerLikes : n4Likes) {
            if (!playerLikes.contains(item.getKey())) {
                return false;
            }
        }
        return true;
    }

    /** Matches count once the last player has voted on a card. */
    private void updateMatches() {
        if (n4Likes.isEmpty()) {
            return;
        }
        boolean lastPlayer = n4Player == n4Likes.size() - 1 || n4Phase == N4Phase.DONE;
        int voted = n4Phase == N4Phase.DONE ? n4Deck.size() : (lastPlayer ? n4Card : 0);
        List<N4MediaItem> list = new ArrayList<>();
        for (int i = 0; i < voted; i++) {
            if (likedByAll(n4Deck.get(i))) {
                list.add(n4Deck.get(i));
            }
        }
        n4Matches.setValue(Collections.unmodifiableList(list));
    }

    public boolean isRoundDone() {
        return n4Phase == N4Phase.DONE;
    }

    private void publish() {
        N4MediaItem current = n4Phase == N4Phase.SWIPING && n4Card < n4Deck.size() ? n4Deck.get(n4Card) : null;
        n4Round.setValue(new N4Round(n4Phase, n4Player, n4Card, n4Deck.size(), current));
    }

    @Override
    protected void onCleared() {
        n4Cleared = true;
    }
}
