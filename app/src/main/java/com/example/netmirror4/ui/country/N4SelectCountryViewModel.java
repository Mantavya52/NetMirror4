package com.example.netmirror4.ui.country;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.netmirror4.data.model.N4Country;
import com.example.netmirror4.data.repository.N4CountryRepository;

import java.util.List;

/** Holds the country list and the user's current pick (survives rotation). */
public class N4SelectCountryViewModel extends ViewModel {

    private final N4CountryRepository n4Repository = N4CountryRepository.getInstance();
    private final MutableLiveData<String> n4SelectedCode = new MutableLiveData<>(null);

    @NonNull
    public List<N4Country> getCountries() {
        return n4Repository.getCountries();
    }

    /** Code of the selected country, or null when nothing is picked yet. */
    @NonNull
    public LiveData<String> getSelectedCode() {
        return n4SelectedCode;
    }

    /** Starts on the saved country; ignored once something is picked. */
    public void preselect(@NonNull String code) {
        if (n4SelectedCode.getValue() == null) {
            n4SelectedCode.setValue(code);
        }
    }

    public void select(@NonNull N4Country country) {
        n4SelectedCode.setValue(country.getCode());
    }
}
