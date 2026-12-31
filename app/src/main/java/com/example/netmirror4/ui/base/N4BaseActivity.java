package com.example.netmirror4.ui.base;

import android.Manifest;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.netmirror4.data.local.N4UserPreferences;
import com.example.netmirror4.notifications.N4Notifications;

/**
 * Common parent for every screen.
 * Turns on edge-to-edge drawing and offers {@link #applySystemBarPadding(View)} so content
 * never hides behind the status bar or the gesture/navigation bar. Also asks for the
 * notification permission (Android 13+) the first time the user starts following a title.
 */
public abstract class N4BaseActivity extends AppCompatActivity {

    private final ActivityResultLauncher<String> n4NotificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                    granted -> {
                        // Nothing to do: alerts are sent only when allowed.
                    });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
    }

    /**
     * Opens this screen again for {@code intent}. Activities are singleTask, so opening another
     * title, person or list reuses the open screen, which would keep showing the old content.
     * Call from {@link #onNewIntent(Intent)}.
     */
    protected void reopen(@NonNull Intent intent) {
        finish();
        startActivity(new Intent(intent).setFlags(0));
    }

    /**
     * Pads {@code root} by the system bar sizes, on top of the padding already set in XML.
     */
    protected void applySystemBarPadding(@NonNull View root) {
        final int startLeft = root.getPaddingLeft();
        final int startTop = root.getPaddingTop();
        final int startRight = root.getPaddingRight();
        final int startBottom = root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            view.setPadding(startLeft + bars.left, startTop + bars.top,
                    startRight + bars.right, startBottom + bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    /** Asks for the notification permission once (Android 13+), if not granted yet. */
    public void askNotificationsOnce() {
        N4UserPreferences prefs = N4UserPreferences.getInstance();
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || N4Notifications.canNotify(this) || prefs.wasNotificationPermissionAsked()) {
            return;
        }
        prefs.setNotificationPermissionAsked();
        n4NotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
    }

    /** Asks for the notification permission right now (Android 13+), e.g. from Settings. */
    public void askNotificationsNow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !N4Notifications.canNotify(this)) {
            N4UserPreferences.getInstance().setNotificationPermissionAsked();
            n4NotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    /** {@link #askNotificationsOnce()} for the screen that {@code context} belongs to. */
    public static void askNotificationsFrom(@NonNull Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof N4BaseActivity) {
                ((N4BaseActivity) current).askNotificationsOnce();
                return;
            }
            current = ((ContextWrapper) current).getBaseContext();
        }
    }
}
