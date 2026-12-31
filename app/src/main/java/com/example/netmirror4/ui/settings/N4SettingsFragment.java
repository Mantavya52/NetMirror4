package com.example.netmirror4.ui.settings;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.FileProvider;
import androidx.core.util.Consumer;
import androidx.fragment.app.Fragment;

import com.example.netmirror4.R;
import com.example.netmirror4.data.local.N4UserPreferences;
import com.example.netmirror4.data.model.N4Country;
import com.example.netmirror4.data.model.N4StreamingService;
import com.example.netmirror4.data.repository.N4SelectionRepository;
import com.example.netmirror4.notifications.N4Notifications;
import com.example.netmirror4.ui.base.N4BaseActivity;
import com.example.netmirror4.ui.common.N4Labels;
import com.example.netmirror4.ui.common.N4Navigator;
import com.example.netmirror4.ui.common.N4ServiceBadges;
import com.example.netmirror4.ui.common.N4ToolbarController;
import com.example.netmirror4.ui.language.N4AppLanguage;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * Settings tab. Everything is stored on this phone: services and country, push choices,
 * browse switches, and the name and email used to pre-fill Send Feedback.
 */
public class N4SettingsFragment extends Fragment {

    private static final String N4_PLAY_STORE_APP = "market://details?id=";
    private static final String N4_PLAY_STORE_WEB = "https://play.google.com/store/apps/details?id=";

    private final N4UserPreferences n4Prefs = N4UserPreferences.getInstance();

    public N4SettingsFragment() {
        super(R.layout.n4_fragment_settings);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        new N4ToolbarController(view.findViewById(R.id.n4_settings_toolbar))
                .setTitle(R.string.n4_nav_settings);

        view.findViewById(R.id.n4_settings_edit_services)
                .setOnClickListener(v -> N4Navigator.editServices(requireContext()));
        view.findViewById(R.id.n4_settings_chips)
                .setOnClickListener(v -> N4Navigator.editServices(requireContext()));

        setUpNotification(view.findViewById(R.id.n4_settings_notify_to_see),
                R.string.n4_settings_notify_to_see, R.string.n4_settings_notify_to_see_body,
                R.string.n4_notify_dialog_to_see, n4Prefs.isPushToSee(), n4Prefs::setPushToSee);
        setUpNotification(view.findViewById(R.id.n4_settings_notify_episode),
                R.string.n4_settings_notify_episode, R.string.n4_settings_notify_episode_body,
                R.string.n4_notify_dialog_episode, n4Prefs.isPushNewEpisode(),
                n4Prefs::setPushNewEpisode);
        view.findViewById(R.id.n4_settings_notifications_blocked)
                .setOnClickListener(v -> openNotificationSettings());

        setUpSwitch(view.findViewById(R.id.n4_settings_watch_next_home),
                R.string.n4_settings_watch_next_home, R.string.n4_settings_watch_next_home_body,
                n4Prefs.isWatchNextHome(), n4Prefs::setWatchNextHome);
        setUpSwitch(view.findViewById(R.id.n4_settings_show_library),
                R.string.n4_settings_show_library, R.string.n4_settings_show_library_body,
                n4Prefs.isShowLibraryInBrowse(), n4Prefs::setShowLibraryInBrowse);
        setUpSwitch(view.findViewById(R.id.n4_settings_only_services),
                R.string.n4_settings_only_services, R.string.n4_settings_only_services_body,
                n4Prefs.isOnlyEpisodesOnServices(), n4Prefs::setOnlyEpisodesOnServices);

        View name = view.findViewById(R.id.n4_settings_name);
        View email = view.findViewById(R.id.n4_settings_email);
        View country = view.findViewById(R.id.n4_settings_country);
        ((TextView) name.findViewById(R.id.n4_account_label)).setText(R.string.n4_settings_full_name);
        ((TextView) email.findViewById(R.id.n4_account_label)).setText(R.string.n4_settings_email);
        ((TextView) country.findViewById(R.id.n4_account_label)).setText(R.string.n4_settings_country);
        name.setOnClickListener(v -> editAccount(R.string.n4_settings_full_name, n4Prefs.getFullName(),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PERSON_NAME
                        | InputType.TYPE_TEXT_FLAG_CAP_WORDS, false, value -> {
                    n4Prefs.setFullName(value);
                    bindAccount();
                }));
        email.setOnClickListener(v -> editAccount(R.string.n4_settings_email, n4Prefs.getEmail(),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, true,
                value -> {
                    n4Prefs.setEmail(value);
                    bindAccount();
                }));
        country.setOnClickListener(v -> N4Navigator.editCountry(requireContext()));
        View language = view.findViewById(R.id.n4_settings_language);
        ((TextView) language.findViewById(R.id.n4_account_label)).setText(R.string.n4_settings_language);
        ((TextView) language.findViewById(R.id.n4_account_value)).setText(getResources()
                .getStringArray(R.array.n4_language_natives)[N4AppLanguage.currentIndex(requireContext())]);
        language.setOnClickListener(v -> N4Navigator.language(requireContext()));

        view.findViewById(R.id.n4_settings_share).setOnClickListener(v -> shareApp());
        view.findViewById(R.id.n4_settings_rate).setOnClickListener(v -> rateApp());
        view.findViewById(R.id.n4_settings_privacy).setOnClickListener(v ->
                Toast.makeText(requireContext(), R.string.n4_settings_privacy_soon,
                        Toast.LENGTH_SHORT).show());

        N4SelectionRepository.getInstance().getVersion().observe(getViewLifecycleOwner(),
                version -> {
                    bindServices();
                    bindAccount();
                });
    }

    @Override
    public void onResume() {
        super.onResume();
        updateBlockedNotice();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden && getView() != null) {
            updateBlockedNotice();
        }
    }

    // ---- Your Services ----

    private void bindServices() {
        View view = requireView();
        LinearLayout chips = view.findViewById(R.id.n4_settings_chips);
        chips.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        List<N4StreamingService> services = N4SelectionRepository.getInstance().getServices();
        for (N4StreamingService service : services) {
            TextView chip = (TextView) inflater.inflate(R.layout.n4_item_service_chip, chips, false);
            N4ServiceBadges.apply(chip, service, R.drawable.n4_bg_logo_badge);
            chip.setContentDescription(service.getName());
            chips.addView(chip);
        }
        view.findViewById(R.id.n4_settings_chips_scroll)
                .setVisibility(services.isEmpty() ? View.GONE : View.VISIBLE);
    }

    // ---- Notifications ----

    private void setUpNotification(@NonNull View row, @StringRes int title, @StringRes int body,
                                   @StringRes int dialogTitle, boolean push,
                                   @NonNull Consumer<Boolean> save) {
        ((TextView) row.findViewById(R.id.n4_setting_title)).setText(title);
        ((TextView) row.findViewById(R.id.n4_setting_body)).setText(body);
        TextView dropdown = row.findViewById(R.id.n4_setting_dropdown);
        dropdown.setText(push ? R.string.n4_notify_push : R.string.n4_notify_none);
        dropdown.setContentDescription(getString(title) + ", "
                + getString(push ? R.string.n4_notify_option_push : R.string.n4_notify_option_none));
        dropdown.setOnClickListener(v -> showChoice(dialogTitle, chosePush -> {
            save.accept(chosePush);
            dropdown.setText(chosePush ? R.string.n4_notify_push : R.string.n4_notify_none);
            dropdown.setContentDescription(getString(title) + ", " + getString(chosePush
                    ? R.string.n4_notify_option_push : R.string.n4_notify_option_none));
            if (chosePush && requireActivity() instanceof N4BaseActivity) {
                ((N4BaseActivity) requireActivity()).askNotificationsNow();
            }
            updateBlockedNotice();
        }));
    }

    /** The dark panel dialog with stacked choices, as in the reference design. */
    @SuppressLint("InflateParams") // A dialog view has no parent yet.
    private void showChoice(@StringRes int title, @NonNull Consumer<Boolean> onPush) {
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        View content = inflater.inflate(R.layout.n4_dialog_choice, null);
        ((TextView) content.findViewById(R.id.n4_choice_title)).setText(title);
        LinearLayout options = content.findViewById(R.id.n4_choice_options);
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setView(content)
                .create();
        // The panel draws its own rounded background.
        Window window = dialog.getWindow();
        if (window != null) {
            int inset = getResources().getDimensionPixelSize(R.dimen.n4_choice_dialog_inset);
            window.setBackgroundDrawable(new InsetDrawable(
                    new ColorDrawable(Color.TRANSPARENT), inset, 0, inset, 0));
        }
        int[] labels = {R.string.n4_notify_option_push, R.string.n4_notify_option_none};
        for (int i = 0; i < labels.length; i++) {
            TextView option = (TextView) inflater.inflate(R.layout.n4_item_choice_option, options,
                    false);
            option.setText(labels[i]);
            boolean push = i == 0;
            option.setOnClickListener(v -> {
                dialog.dismiss();
                onPush.accept(push);
            });
            options.addView(option);
        }
        dialog.show();
    }

    /** A hint (tap to fix) when push is chosen but the phone blocks this app's notifications. */
    private void updateBlockedNotice() {
        View notice = requireView().findViewById(R.id.n4_settings_notifications_blocked);
        boolean wantsPush = n4Prefs.isPushToSee() || n4Prefs.isPushNewEpisode();
        boolean blocked = wantsPush && !N4Notifications.canNotify(requireContext());
        notice.setVisibility(blocked ? View.VISIBLE : View.GONE);
    }

    private void openNotificationSettings() {
        Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, requireContext().getPackageName());
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", requireContext().getPackageName(), null)));
        }
    }

    // ---- Browse Settings ----

    private void setUpSwitch(@NonNull View row, @StringRes int title, @StringRes int body,
                             boolean on, @NonNull Consumer<Boolean> save) {
        ((TextView) row.findViewById(R.id.n4_setting_title)).setText(title);
        ((TextView) row.findViewById(R.id.n4_setting_body)).setText(body);
        SwitchCompat toggle = row.findViewById(R.id.n4_setting_switch);
        toggle.setChecked(on);
        toggle.setContentDescription(getString(title));
        toggle.setOnCheckedChangeListener((button, checked) -> save.accept(checked));
        // Tapping anywhere on the row flips the switch.
        row.setOnClickListener(v -> toggle.toggle());
    }

    // ---- Account ----

    private void bindAccount() {
        View view = requireView();
        bindValue(view.findViewById(R.id.n4_settings_name), n4Prefs.getFullName());
        bindValue(view.findViewById(R.id.n4_settings_email), n4Prefs.getEmail());
        N4Country country = N4SelectionRepository.getInstance().getCountry();
        TextView countryValue = view.findViewById(R.id.n4_settings_country)
                .findViewById(R.id.n4_account_value);
        countryValue.setText(N4Labels.of(requireContext(), country.getName()));
        // The flag sits just before the country name, at the flag's own proportions.
        Drawable flag = AppCompatResources.getDrawable(requireContext(), country.getFlagRes());
        if (flag != null) {
            int width = getResources().getDimensionPixelSize(R.dimen.n4_account_flag_width);
            int height = flag.getIntrinsicWidth() > 0
                    ? width * flag.getIntrinsicHeight() / flag.getIntrinsicWidth() : width;
            flag.setBounds(0, 0, width, height);
        }
        countryValue.setCompoundDrawablesRelative(flag, null, null, null);
    }

    private void bindValue(@NonNull View row, @Nullable String value) {
        TextView text = row.findViewById(R.id.n4_account_value);
        boolean empty = TextUtils.isEmpty(value);
        text.setText(empty ? getString(R.string.n4_settings_not_set) : value);
        text.setTextColor(requireContext().getColor(empty ? R.color.n4_accent
                : R.color.n4_text_primary));
    }

    @SuppressLint("InflateParams") // A dialog view has no parent yet.
    private void editAccount(@StringRes int title, @Nullable String current, int inputType,
                             boolean email, @NonNull Consumer<String> save) {
        View content = LayoutInflater.from(requireContext())
                .inflate(R.layout.n4_dialog_edit_text, null);
        EditText field = content.findViewById(R.id.n4_edit_field);
        TextView error = content.findViewById(R.id.n4_edit_error);
        field.setInputType(inputType);
        field.setHint(title);
        field.setText(current);
        field.setSelection(field.getText().length());
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(title)
                .setView(content)
                .setNegativeButton(R.string.n4_action_cancel, null)
                .setPositiveButton(R.string.n4_action_save, null)
                .create();
        Runnable submit = () -> {
            String value = field.getText().toString().trim();
            if (email && !value.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(value).matches()) {
                error.setText(R.string.n4_settings_invalid_email);
                error.setVisibility(View.VISIBLE);
                return;
            }
            save.accept(value);
            dialog.dismiss();
        };
        field.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit.run();
                return true;
            }
            return false;
        });
        // Keep the dialog open while the email is invalid.
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> submit.run()));
        dialog.show();
        field.requestFocus();
    }

    // ---- More ----

    /** Shares the app banner with the Play Store link. */
    private void shareApp() {
        Context context = requireContext();
        File folder = new File(context.getCacheDir(), "shared");
        File image = new File(folder, "banner.png");
        folder.mkdirs();
        Bitmap banner = BitmapFactory.decodeResource(getResources(), R.mipmap.n4_banner);
        try (FileOutputStream out = new FileOutputStream(image)) {
            banner.compress(Bitmap.CompressFormat.PNG, 100, out);
        } catch (IOException e) {
            Toast.makeText(context, R.string.n4_settings_share_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider",
                image);
        Intent share = new Intent(Intent.ACTION_SEND)
                .setType("image/*")
                .putExtra(Intent.EXTRA_TEXT, N4_PLAY_STORE_WEB + context.getPackageName())
                .putExtra(Intent.EXTRA_STREAM, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(share, getString(R.string.n4_settings_share_app)));
    }

    /** Opens the app's Play Store page. */
    private void rateApp() {
        Context context = requireContext();
        try {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse(N4_PLAY_STORE_APP + context.getPackageName()))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, R.string.n4_settings_rate_failed, Toast.LENGTH_LONG).show();
        }
    }
}
