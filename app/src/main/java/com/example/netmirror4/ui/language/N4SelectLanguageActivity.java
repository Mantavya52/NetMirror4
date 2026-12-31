package com.example.netmirror4.ui.language;

import android.os.Bundle;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.netmirror4.R;
import com.example.netmirror4.ui.base.N4BaseActivity;
import com.example.netmirror4.ui.common.N4ToolbarController;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

/** Opened from Settings: the language of the app, with a back button and "Done". */
public class N4SelectLanguageActivity extends N4BaseActivity {

    private static final String N4_STATE_PICKED = "picked";

    private final List<View> n4Options = new ArrayList<>();
    private int n4Picked;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.n4_activity_select_language);
        applySystemBarPadding(findViewById(R.id.n4_language_root));

        new N4ToolbarController(findViewById(R.id.n4_toolbar))
                .setTitle(R.string.n4_settings_language)
                .setNavigation(R.drawable.n4_ic_back, R.string.n4_action_back, v -> finish());
        findViewById(R.id.n4_language_done).setOnClickListener(v -> {
            N4AppLanguage.apply(this, n4Picked);
            finish();
        });
        n4Picked = savedInstanceState == null ? N4AppLanguage.currentIndex(this)
                : savedInstanceState.getInt(N4_STATE_PICKED);
        showLanguages();
        showPicked();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(N4_STATE_PICKED, n4Picked);
    }

    private void showLanguages() {
        String[] names = getResources().getStringArray(R.array.n4_language_names);
        String[] natives = getResources().getStringArray(R.array.n4_language_natives);
        ChipGroup group = findViewById(R.id.n4_welcome_options);
        for (int i = 0; i < names.length; i++) {
            View chip = getLayoutInflater().inflate(R.layout.n4_item_onboarding_chip, group, false);
            ((TextView) chip.findViewById(R.id.n4_welcome_option_title)).setText(names[i]);
            TextView second = chip.findViewById(R.id.n4_welcome_option_subtitle);
            second.setText(natives[i]);
            // "English / English" would only repeat itself.
            second.setVisibility(natives[i].equals(names[i]) ? View.GONE : View.VISIBLE);
            int index = i;
            chip.setOnClickListener(v -> {
                n4Picked = index;
                showPicked();
                bounce(v);
            });
            group.addView(chip);
            n4Options.add(chip);
        }
    }

    private void showPicked() {
        for (int i = 0; i < n4Options.size(); i++) {
            n4Options.get(i).setSelected(i == n4Picked);
        }
    }

    private static void bounce(@NonNull View view) {
        view.animate().cancel();
        view.setScaleX(0.94f);
        view.setScaleY(0.94f);
        view.animate().scaleX(1f).scaleY(1f).setDuration(260L)
                .setInterpolator(new OvershootInterpolator(3f)).start();
    }
}
