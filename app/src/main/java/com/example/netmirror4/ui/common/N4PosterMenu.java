package com.example.netmirror4.ui.common;

import android.view.Menu;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4LibraryEntry;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.repository.N4LibraryRepository;
import com.example.netmirror4.ui.base.N4BaseActivity;

/** The "more" menu on a poster card: To See / Track, and Seen It. */
public final class N4PosterMenu {

    private static final int N4_ACTION_LIST = 1;
    private static final int N4_ACTION_SEEN = 2;

    private N4PosterMenu() {
    }

    public static void show(@NonNull View anchor, @NonNull N4MediaItem item) {
        N4LibraryRepository library = N4LibraryRepository.getInstance();
        N4LibraryEntry entry = library.get(item.getKey());
        boolean tv = item.isTvShow();
        boolean listed = entry != null && (tv ? entry.isTracked() : entry.isToSee());
        boolean seen = entry != null && entry.isSeen();

        PopupMenu popup = new PopupMenu(anchor.getContext(), anchor);
        Menu menu = popup.getMenu();
        menu.add(Menu.NONE, N4_ACTION_LIST, 0, tv
                ? (listed ? R.string.n4_menu_untrack : R.string.n4_menu_track)
                : (listed ? R.string.n4_menu_remove_to_see : R.string.n4_menu_add_to_see));
        menu.add(Menu.NONE, N4_ACTION_SEEN, 1, seen ? R.string.n4_menu_mark_unseen : R.string.n4_menu_mark_seen);
        popup.setOnMenuItemClickListener(menuItem -> {
            if (menuItem.getItemId() == N4_ACTION_LIST) {
                if (tv) {
                    library.setTracked(item, !listed);
                } else {
                    library.setToSee(item, !listed);
                }
                if (!listed) {
                    N4BaseActivity.askNotificationsFrom(anchor.getContext());
                }
            } else {
                library.setSeen(item, !seen);
            }
            return true;
        });
        popup.show();
    }
}
