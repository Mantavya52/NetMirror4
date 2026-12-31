package com.example.netmirror4.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4Country;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Source of supported countries. Data is local for now; screens only talk to this
 * class, so it can later be backed by an API without touching the UI.
 */
public final class N4CountryRepository {

    private static N4CountryRepository n4Instance;

    private final List<N4Country> n4Countries = Collections.unmodifiableList(Arrays.asList(
            new N4Country("US", "United States of America", R.drawable.n4_flag_us),
            new N4Country("AU", "Australia", R.drawable.n4_flag_au),
            new N4Country("CA", "Canada", R.drawable.n4_flag_ca),
            new N4Country("NZ", "New Zealand", R.drawable.n4_flag_nz),
            new N4Country("GB", "United Kingdom", R.drawable.n4_flag_gb)
    ));

    private N4CountryRepository() {
    }

    @NonNull
    public static synchronized N4CountryRepository getInstance() {
        if (n4Instance == null) {
            n4Instance = new N4CountryRepository();
        }
        return n4Instance;
    }

    @NonNull
    public List<N4Country> getCountries() {
        return n4Countries;
    }

    /** Country with this ISO code (e.g. "US"), or null. */
    @Nullable
    public N4Country findByCode(@NonNull String code) {
        for (N4Country country : n4Countries) {
            if (country.getCode().equals(code)) {
                return country;
            }
        }
        return null;
    }
}
