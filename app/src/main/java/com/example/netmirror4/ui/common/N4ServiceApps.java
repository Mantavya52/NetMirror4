package com.example.netmirror4.ui.common;

import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.netmirror4.data.model.N4StreamingService;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * "Play On ...": opens the service's app when it's installed (packages are listed under
 * {@code <queries>} in the manifest). TMDB has no deep links to titles, so otherwise the
 * title's TMDB watch page opens inside the app, which links out to every service.
 * Also finds which services' apps are installed ("Add All Your Installed Services").
 */
public final class N4ServiceApps {

    /** Lower-case name fragment -> app package. Checked in order. */
    private static final Map<String, String> N4_PACKAGES = new LinkedHashMap<>();
    /** More apps, used only to find installed services; "Play On" doesn't open these. */
    private static final Map<String, String> N4_MORE_PACKAGES = new LinkedHashMap<>();

    static {
        N4_PACKAGES.put("netflix", "com.netflix.mediaclient");
        N4_PACKAGES.put("prime video", "com.amazon.avod.thirdpartyclient");
        N4_PACKAGES.put("hulu", "com.hulu.plus");
        N4_PACKAGES.put("disney", "com.disney.disneyplus");
        N4_PACKAGES.put("hbo", "com.wbd.stream");
        N4_PACKAGES.put("peacock", "com.peacocktv.peacockandroid");
        N4_PACKAGES.put("paramount", "com.cbs.app");
        N4_PACKAGES.put("tubi", "com.tubitv");
        N4_PACKAGES.put("pluto", "tv.pluto.android");
        N4_PACKAGES.put("plex", "com.plexapp.android");
        N4_PACKAGES.put("youtube", "com.google.android.youtube");
        N4_PACKAGES.put("crunchyroll", "com.crunchyroll.crunchyroid");
        N4_PACKAGES.put("philo", "com.philo.philo.google");
        N4_PACKAGES.put("sling", "com.sling");
        N4_PACKAGES.put("kanopy", "com.kanopy");
        N4_PACKAGES.put("roku", "com.roku.trc");

        N4_MORE_PACKAGES.put("apple tv", "com.apple.atve.androidtv.appletv");
        N4_MORE_PACKAGES.put("discovery+", "com.discovery.discoveryplus.mobile");
        N4_MORE_PACKAGES.put("amc+", "com.amcplus.amcfullepisodes");
        N4_MORE_PACKAGES.put("starz", "com.bydeluxe.d3.android.program.starz");
        N4_MORE_PACKAGES.put("fubo", "tv.fubo.mobile");
        N4_MORE_PACKAGES.put("fox one", "com.fox.foxone");
        N4_MORE_PACKAGES.put("acorntv", "com.acorn.tv");
        N4_MORE_PACKAGES.put("britbox", "com.britbox.us");
        N4_MORE_PACKAGES.put("criterion", "com.criterionchannel");
        N4_MORE_PACKAGES.put("mgm+", "com.epix.epix.now");
        N4_MORE_PACKAGES.put("hoopla", "com.hoopladigital.android");
        N4_MORE_PACKAGES.put("mubi", "com.mubi");
        N4_MORE_PACKAGES.put("shudder", "com.dramafever.shudder");
        N4_MORE_PACKAGES.put("fandango", "air.com.vudu.air.DownloaderTablet");
        N4_MORE_PACKAGES.put("roku", "com.roku.web.trc");
        N4_MORE_PACKAGES.put("pbs", "com.pbs.video");
        N4_MORE_PACKAGES.put("the cw", "com.cw.fullepisodes.android");
    }

    private N4ServiceApps() {
    }

    public static void play(@NonNull Context context, @NonNull N4StreamingService service,
                            @Nullable String watchLink) {
        String packageName = packageFor(N4_PACKAGES, service.getName());
        if (packageName != null) {
            Intent launch = context.getPackageManager().getLaunchIntentForPackage(packageName);
            if (launch != null) {
                context.startActivity(launch);
                return;
            }
        }
        if (watchLink != null) {
            N4Navigator.webPage(context, watchLink, service.getName());
        }
    }

    /**
     * The services whose app is on this phone. Several services can share one app (Netflix and
     * "Netflix with Ads"); only the first one listed is returned, since the plan is unknown.
     */
    @NonNull
    public static List<N4StreamingService> installed(@NonNull Context context,
                                                   @NonNull List<N4StreamingService> services) {
        List<N4StreamingService> found = new ArrayList<>();
        Set<String> usedPackages = new HashSet<>();
        for (N4StreamingService service : services) {
            String name = service.getName();
            if (isNewlyFound(context, packageFor(N4_PACKAGES, name), usedPackages)
                    || isNewlyFound(context, packageFor(N4_MORE_PACKAGES, name), usedPackages)) {
                found.add(service);
            }
        }
        return found;
    }

    private static boolean isNewlyFound(Context context, @Nullable String packageName,
                                        Set<String> usedPackages) {
        return packageName != null
                && context.getPackageManager().getLaunchIntentForPackage(packageName) != null
                && usedPackages.add(packageName);
    }

    @Nullable
    private static String packageFor(Map<String, String> packages, @NonNull String serviceName) {
        String name = serviceName.toLowerCase(Locale.US);
        if (name.equals("max") && packages == N4_PACKAGES) {
            return "com.wbd.stream";
        }
        for (Map.Entry<String, String> entry : packages.entrySet()) {
            if (name.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }
}
