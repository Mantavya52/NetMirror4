package com.example.netmirror4.ui.common;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.browser.customtabs.CustomTabColorSchemeParams;
import androidx.browser.customtabs.CustomTabsClient;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.core.content.ContextCompat;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4BrowseQuery;
import com.example.netmirror4.data.model.N4MediaCollection;
import com.example.netmirror4.data.model.N4MediaItem;
import com.example.netmirror4.data.repository.N4SelectionRepository;
import com.example.netmirror4.data.repository.N4TmdbQueries;
import com.example.netmirror4.ui.base.N4NavActivity;
import com.example.netmirror4.ui.browse.N4BrowseActivity;
import com.example.netmirror4.ui.country.N4SelectCountryActivity;
import com.example.netmirror4.ui.details.N4DetailsActivity;
import com.example.netmirror4.ui.feedback.N4FeedbackActivity;
import com.example.netmirror4.ui.language.N4SelectLanguageActivity;
import com.example.netmirror4.ui.main.N4MainActivity;
import com.example.netmirror4.ui.main.N4MainTab;
import com.example.netmirror4.ui.party.N4SearchPartyActivity;
import com.example.netmirror4.ui.person.N4PersonActivity;
import com.example.netmirror4.ui.roulette.N4RouletteActivity;
import com.example.netmirror4.ui.search.N4SearchActivity;
import com.example.netmirror4.ui.services.N4SelectServicesActivity;
import com.example.netmirror4.ui.trailer.N4TrailerActivity;

import java.util.Objects;

/** One place that opens every screen, so taps behave the same wherever they happen. */
public final class N4Navigator {

    private N4Navigator() {
    }

    public static void details(@NonNull Context context, @NonNull N4MediaItem item) {
        context.startActivity(N4DetailsActivity.intent(context, item));
    }

    public static void person(@NonNull Context context, int personId, @NonNull String name) {
        context.startActivity(N4PersonActivity.intent(context, personId, name));
    }

    public static void browse(@NonNull Context context, @NonNull N4BrowseQuery query,
                              @NonNull String title) {
        context.startActivity(withTab(context,
                N4BrowseActivity.intent(context, query, title)));
    }

    /** A genre card or a Featured Collection. */
    public static void collection(@NonNull Context context, @NonNull N4MediaCollection collection) {
        String region = N4SelectionRepository.getInstance().getRegion();
        browse(context, N4TmdbQueries.forCollection(collection, region),
                N4Labels.of(context, collection.getName()));
    }

    public static void trackedTv(@NonNull Context context) {
        context.startActivity(withTab(context, N4BrowseActivity.trackedIntent(context)));
    }

    public static void search(@NonNull Context context) {
        context.startActivity(new Intent(context, N4SearchActivity.class));
    }

    public static void roulette(@NonNull Context context) {
        context.startActivity(withTab(context, new Intent(context, N4RouletteActivity.class)));
    }

    public static void searchParty(@NonNull Context context) {
        context.startActivity(withTab(context, new Intent(context, N4SearchPartyActivity.class)));
    }

    public static void feedback(@NonNull Context context) {
        context.startActivity(new Intent(context, N4FeedbackActivity.class));
    }

    public static void editServices(@NonNull Context context) {
        context.startActivity(N4SelectServicesActivity.editIntent(context));
    }

    public static void editCountry(@NonNull Context context) {
        context.startActivity(N4SelectCountryActivity.editIntent(context));
    }

    public static void language(@NonNull Context context) {
        context.startActivity(new Intent(context, N4SelectLanguageActivity.class));
    }

    /** Back to the home screen on {@code tab}, closing the screens opened on top of it. */
    public static void tab(@NonNull Context context, @NonNull N4MainTab tab) {
        context.startActivity(N4MainActivity.intent(context, tab));
    }

    /** Plays a YouTube trailer full screen inside the app. */
    public static void trailer(@NonNull Context context, @NonNull String youtubeKey) {
        context.startActivity(N4TrailerActivity.intent(context, youtubeKey));
    }

    /** Shows a web page on top of the app, in its colours; Back returns to the same screen. */
    public static void webPage(@NonNull Context context, @NonNull String url,
                               @NonNull String what) {
        String browser = CustomTabsClient.getPackageName(context, null);
        if (browser == null) {
            openUrl(context, url, what);
            return;
        }
        int background = ContextCompat.getColor(context, R.color.n4_background);
        CustomTabsIntent page = new CustomTabsIntent.Builder()
                .setColorScheme(CustomTabsIntent.COLOR_SCHEME_DARK)
                .setDefaultColorSchemeParams(new CustomTabColorSchemeParams.Builder()
                        .setToolbarColor(background)
                        .setNavigationBarColor(background)
                        .build())
                .setShowTitle(true)
                .setCloseButtonIcon(backIcon(context))
                .build();
        page.intent.setPackage(browser);
        try {
            page.launchUrl(context, Uri.parse(url));
        } catch (ActivityNotFoundException e) {
            openUrl(context, url, what);
        }
    }

    /** The back arrow as a bitmap, the only form the browser accepts for its close button. */
    @NonNull
    private static Bitmap backIcon(@NonNull Context context) {
        Drawable icon = Objects.requireNonNull(
                AppCompatResources.getDrawable(context, R.drawable.n4_ic_back));
        Bitmap bitmap = Bitmap.createBitmap(icon.getIntrinsicWidth(), icon.getIntrinsicHeight(),
                Bitmap.Config.ARGB_8888);
        icon.setBounds(0, 0, bitmap.getWidth(), bitmap.getHeight());
        icon.draw(new Canvas(bitmap));
        return bitmap;
    }

    /** Opens a web page or app link; shows a short message when nothing can open it. */
    public static void openUrl(@NonNull Context context, @NonNull String url,
                               @NonNull String what) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, context.getString(R.string.n4_details_cant_open, what),
                    Toast.LENGTH_SHORT).show();
        }
    }

    /** Screens opened from a tab keep that tab selected in their bottom bar. */
    private static Intent withTab(@NonNull Context context, @NonNull Intent intent) {
        N4NavHost host = findHost(context);
        intent.putExtra(N4NavActivity.N4_EXTRA_NAV_TAB,
                (host != null ? host.getNavTab() : N4MainTab.DISCOVER).name());
        return intent;
    }

    @Nullable
    private static N4NavHost findHost(@NonNull Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof N4NavHost) {
                return (N4NavHost) current;
            }
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }
}
