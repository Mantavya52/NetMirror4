package com.example.netmirror4.data.repository;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.example.netmirror4.data.local.N4UserPreferences;
import com.example.netmirror4.data.model.N4Country;
import com.example.netmirror4.data.model.N4ServiceSection;
import com.example.netmirror4.data.model.N4StreamingService;
import com.example.netmirror4.data.remote.N4TmdbProviders;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The user's country and picked services, as saved during onboarding or in Settings.
 * Turns the stored ids into Country / N4StreamingService objects for the screens.
 */
public final class N4SelectionRepository {

    private static N4SelectionRepository n4Instance;

    private final N4UserPreferences n4Prefs;
    private final N4ServiceRepository n4Services;
    private final N4CountryRepository n4Countries;

    private N4SelectionRepository() {
        n4Prefs = N4UserPreferences.getInstance();
        n4Services = N4ServiceRepository.getInstance();
        n4Countries = N4CountryRepository.getInstance();
    }

    @NonNull
    public static synchronized N4SelectionRepository getInstance() {
        if (n4Instance == null) {
            n4Instance = new N4SelectionRepository();
        }
        return n4Instance;
    }

    @NonNull
    public N4Country getCountry() {
        N4Country country = n4Countries.findByCode(n4Prefs.getCountryCode());
        if (country == null) {
            country = n4Countries.findByCode(N4UserPreferences.N4_DEFAULT_COUNTRY);
        }
        return country != null ? country : n4Countries.getCountries().get(0);
    }

    @NonNull
    public String getRegion() {
        return getCountry().getCode();
    }

    /** Picked services in the order of the services screen, each once. */
    @NonNull
    public List<N4StreamingService> getServices() {
        Set<String> ids = n4Prefs.getServiceIds();
        Set<String> added = new HashSet<>();
        List<N4StreamingService> list = new ArrayList<>();
        for (N4ServiceSection section : n4Services.getSections()) {
            for (N4StreamingService service : section.getServices()) {
                if (ids.contains(service.getId()) && added.add(service.getId())) {
                    list.add(service);
                }
            }
        }
        return Collections.unmodifiableList(list);
    }

    @NonNull
    public Set<String> getServiceIds() {
        return n4Prefs.getServiceIds();
    }

    public void setCountry(@NonNull String code) {
        n4Prefs.setCountryCode(code);
    }

    public void setServiceIds(@NonNull Set<String> ids) {
        n4Prefs.setServiceIds(ids);
    }

    /** Changes whenever the country or services change. */
    @NonNull
    public LiveData<Integer> getVersion() {
        return n4Prefs.getSelectionVersion();
    }

    /**
     * TMDB provider ids covering the picked services, for "on my services" lists.
     * The free bundle stands for every free service. Empty when nothing maps.
     */
    @NonNull
    public Set<Integer> getProviderIds() {
        Set<Integer> ids = new LinkedHashSet<>();
        for (N4StreamingService service : getServices()) {
            if (service.isFreeBundle()) {
                ids.addAll(N4TmdbProviders.freeProviderIds());
            } else {
                ids.addAll(N4TmdbProviders.providerIds(service.getName()));
            }
        }
        return ids;
    }
}
