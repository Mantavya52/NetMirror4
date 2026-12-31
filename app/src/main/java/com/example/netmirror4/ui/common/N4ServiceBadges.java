package com.example.netmirror4.ui.common;

import android.content.res.ColorStateList;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.core.view.ViewCompat;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4StreamingService;

/**
 * Draws a service's placeholder logo on a TextView: its label on a box tinted with the
 * brand colour, or the magenta gradient box for the "FREE" bundle.
 */
public final class N4ServiceBadges {

    private N4ServiceBadges() {
    }

    /**
     * @param shapeRes white rounded shape used for regular services (tinted in code)
     */
    public static void apply(@NonNull TextView badge, @NonNull N4StreamingService service,
                             @DrawableRes int shapeRes) {
        apply(badge, service.getBadgeLabel(), service.getBadgeColor(),
                service.getBadgeTextColor(), service.isFreeBundle(), shapeRes);
    }

    public static void apply(@NonNull TextView badge, @NonNull String label,
                             @ColorInt int background, @ColorInt int textColor,
                             boolean freeGradient, @DrawableRes int shapeRes) {
        badge.setText(label);
        badge.setTextColor(textColor);
        if (freeGradient) {
            badge.setBackgroundResource(R.drawable.n4_bg_free_badge);
            ViewCompat.setBackgroundTintList(badge, null);
        } else {
            badge.setBackgroundResource(shapeRes);
            ViewCompat.setBackgroundTintList(badge, ColorStateList.valueOf(background));
        }
    }
}
