package com.example.netmirror4.data.repository;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.AnyThread;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.util.Consumer;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.netmirror4.data.model.N4LibraryEntry;
import com.example.netmirror4.data.model.N4MediaItem;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The user's library, kept on the phone: To See movies, tracked shows, seen titles, star
 * ratings and watched episodes. Stored as a small JSON file and written in the background
 * after every change. Safe to call from any thread.
 */
public final class N4LibraryRepository {

    private static final String N4_TAG = "N4LibraryRepository";
    private static final String N4_FILE_NAME = "n4_library.json";
    private static final Type N4_LIST_TYPE = new TypeToken<List<N4LibraryEntry>>() { }.getType();

    @Nullable
    private static N4LibraryRepository n4Instance;

    private final File n4File;
    private final Gson n4Gson = new Gson();
    private final ExecutorService n4Writer = Executors.newSingleThreadExecutor();
    /** Entries are never changed once stored: every update stores a changed copy. */
    private final Map<String, N4LibraryEntry> n4Entries = new HashMap<>();
    private final MutableLiveData<Map<String, N4LibraryEntry>> n4Live = new MutableLiveData<>();

    private N4LibraryRepository(Context context) {
        n4File = new File(context.getApplicationContext().getFilesDir(), N4_FILE_NAME);
        load();
        n4Live.setValue(snapshot());
    }

    /** Call once from Application.onCreate (reads the small library file). */
    public static synchronized void init(@NonNull Context context) {
        if (n4Instance == null) {
            n4Instance = new N4LibraryRepository(context);
        }
    }

    @NonNull
    public static N4LibraryRepository getInstance() {
        if (n4Instance == null) {
            throw new IllegalStateException("N4LibraryRepository.init() was not called");
        }
        return n4Instance;
    }

    /** Every saved title by key ("movie:603"). Emits a new map after each change. */
    @NonNull
    public LiveData<Map<String, N4LibraryEntry>> getEntries() {
        return n4Live;
    }

    @Nullable
    public synchronized N4LibraryEntry get(@NonNull String key) {
        return n4Entries.get(key);
    }

    @NonNull
    public synchronized List<N4LibraryEntry> getAll() {
        return new ArrayList<>(n4Entries.values());
    }

    /** Seen, To See or tracked: such titles are hidden from browse lists unless the user opts in. */
    public synchronized boolean isInLibrary(@NonNull String key) {
        N4LibraryEntry entry = n4Entries.get(key);
        return entry != null && (entry.isSeen() || entry.isToSee() || entry.isTracked());
    }

    public void setToSee(@NonNull N4MediaItem item, boolean toSee) {
        update(item, entry -> entry.setToSee(toSee));
    }

    public void setTracked(@NonNull N4MediaItem item, boolean tracked) {
        update(item, entry -> entry.setTracked(tracked));
    }

    public void setSeen(@NonNull N4MediaItem item, boolean seen) {
        update(item, entry -> entry.setSeen(seen));
    }

    /** 1-5 stars, or 0 to clear. */
    public void setRating(@NonNull N4MediaItem item, int stars) {
        update(item, entry -> entry.setRating(Math.max(0, Math.min(5, stars))));
    }

    public void setEpisodeWatched(@NonNull N4MediaItem show, int season, int episode,
                                  boolean watched) {
        update(show, entry -> entry.setEpisodeWatched(season, episode, watched));
    }

    /** Marks several episodes of one season at once (e.g. "mark season seen"). */
    public void setEpisodesWatched(@NonNull N4MediaItem show, int season,
                                   @NonNull List<Integer> episodes, boolean watched) {
        update(show, entry -> {
            for (int episode : episodes) {
                entry.setEpisodeWatched(season, episode, watched);
            }
        });
    }

    /** For the background check: changes bookkeeping fields of an entry that exists. */
    @AnyThread
    public synchronized void updateExisting(@NonNull String key,
                                            @NonNull Consumer<N4LibraryEntry> change) {
        N4LibraryEntry current = n4Entries.get(key);
        if (current == null) {
            return;
        }
        N4LibraryEntry next = current.copy();
        change.accept(next);
        n4Entries.put(key, next);
        publishAndSave();
    }

    private synchronized void update(@NonNull N4MediaItem item,
                                     @NonNull Consumer<N4LibraryEntry> change) {
        String key = item.getKey();
        N4LibraryEntry current = n4Entries.get(key);
        N4LibraryEntry next;
        if (current != null) {
            next = current.copy();
            next.updateFrom(item);
        } else {
            next = new N4LibraryEntry(item, System.currentTimeMillis());
        }
        boolean wasActive = current != null && (current.isToSee() || current.isTracked());
        change.accept(next);
        if (!wasActive && (next.isToSee() || next.isTracked())) {
            // "Recently added" order in Watch Next follows the latest To See / Track tap.
            next.setAddedAt(System.currentTimeMillis());
        }
        if (next.isEmpty()) {
            n4Entries.remove(key);
        } else {
            n4Entries.put(key, next);
        }
        publishAndSave();
    }

    private Map<String, N4LibraryEntry> snapshot() {
        return Collections.unmodifiableMap(new HashMap<>(n4Entries));
    }

    /** Safe from any thread: the background worker updates entries too. */
    @AnyThread
    @SuppressLint("WrongThread") // setValue only runs on the main looper (checked below).
    private void publishAndSave() {
        Map<String, N4LibraryEntry> snapshot = snapshot();
        if (Looper.myLooper() == Looper.getMainLooper()) {
            n4Live.setValue(snapshot);
        } else {
            n4Live.postValue(snapshot);
        }
        List<N4LibraryEntry> toWrite = new ArrayList<>(snapshot.values());
        n4Writer.execute(() -> write(toWrite));
    }

    private void load() {
        if (!n4File.exists()) {
            return;
        }
        try (Reader reader = new InputStreamReader(new FileInputStream(n4File),
                StandardCharsets.UTF_8)) {
            List<N4LibraryEntry> list = n4Gson.fromJson(reader, N4_LIST_TYPE);
            if (list != null) {
                for (N4LibraryEntry entry : list) {
                    if (entry != null && entry.getKey() != null) {
                        n4Entries.put(entry.getKey(), entry);
                    }
                }
            }
        } catch (IOException | JsonParseException e) {
            Log.w(N4_TAG, "Could not read the library; starting empty", e);
        }
    }

    /** Writes to a temporary file first, so a crash mid-write never loses the library. */
    private void write(List<N4LibraryEntry> list) {
        File temp = new File(n4File.getParentFile(), N4_FILE_NAME + ".tmp");
        try (Writer out = new OutputStreamWriter(new FileOutputStream(temp),
                StandardCharsets.UTF_8)) {
            n4Gson.toJson(list, N4_LIST_TYPE, out);
        } catch (IOException e) {
            Log.w(N4_TAG, "Could not save the library", e);
            return;
        }
        if (!temp.renameTo(n4File)) {
            Log.w(N4_TAG, "Could not replace the library file");
        }
    }
}
