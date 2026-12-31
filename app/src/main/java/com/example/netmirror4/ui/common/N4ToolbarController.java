package com.example.netmirror4.ui.common;

import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.example.netmirror4.R;

/** Small wrapper around the included {@code layout_toolbar} so screens configure it in one line. */
public final class N4ToolbarController {

    private final TextView n4Title;
    private final ImageButton n4NavButton;
    private final ImageButton n4Action;

    public N4ToolbarController(@NonNull View toolbar) {
        n4Title = toolbar.findViewById(R.id.n4_toolbar_title);
        n4NavButton = toolbar.findViewById(R.id.n4_toolbar_nav);
        n4Action = toolbar.findViewById(R.id.n4_toolbar_action);
    }

    public N4ToolbarController setTitle(@StringRes int titleRes) {
        n4Title.setText(titleRes);
        return this;
    }

    /** Shows the icon button on the right (e.g. Search Party). */
    public N4ToolbarController setAction(@DrawableRes int iconRes, @StringRes int contentDescriptionRes,
                                       @NonNull View.OnClickListener onClick) {
        n4Action.setImageResource(iconRes);
        n4Action.setContentDescription(n4Action.getContext().getString(contentDescriptionRes));
        n4Action.setOnClickListener(onClick);
        n4Action.setVisibility(View.VISIBLE);
        return this;
    }

    public N4ToolbarController setTitle(@NonNull CharSequence text) {
        n4Title.setText(text);
        return this;
    }

    /** Shows the round button on the left (normally back). */
    public N4ToolbarController setNavigation(@DrawableRes int iconRes,
                                           @StringRes int contentDescriptionRes,
                                           @NonNull View.OnClickListener onClick) {
        n4NavButton.setImageResource(iconRes);
        n4NavButton.setContentDescription(n4NavButton.getContext().getString(contentDescriptionRes));
        n4NavButton.setOnClickListener(onClick);
        n4NavButton.setVisibility(View.VISIBLE);
        return this;
    }
}
