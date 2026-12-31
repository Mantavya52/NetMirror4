package com.example.netmirror4.ui.person;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.netmirror4.data.model.N4PersonDetails;
import com.example.netmirror4.data.repository.N4LoadCallback;
import com.example.netmirror4.data.repository.N4PersonRepository;

/** Loads one person's page from TMDB. */
public class N4PersonViewModel extends ViewModel {

    private static final String N4_TAG = "N4PersonViewModel";

    private final MutableLiveData<N4PersonDetails> n4Person = new MutableLiveData<>();
    private final MutableLiveData<Boolean> n4Failed = new MutableLiveData<>(false);
    private int n4PersonId = -1;
    private boolean n4Cleared;

    public void init(int id) {
        if (n4PersonId == id) {
            return;
        }
        n4PersonId = id;
        load();
    }

    public void load() {
        n4Failed.setValue(false);
        N4PersonRepository.getInstance().loadPerson(n4PersonId, new N4LoadCallback<N4PersonDetails>() {
            @Override
            public void onLoaded(@NonNull N4PersonDetails result) {
                if (!n4Cleared) {
                    n4Person.setValue(result);
                }
            }

            @Override
            public void onFailed(@NonNull Exception error) {
                Log.w(N4_TAG, "Person failed to load", error);
                if (!n4Cleared) {
                    n4Failed.setValue(true);
                }
            }
        });
    }

    @NonNull
    public LiveData<N4PersonDetails> getPerson() {
        return n4Person;
    }

    @NonNull
    public LiveData<Boolean> getFailed() {
        return n4Failed;
    }

    @Override
    protected void onCleared() {
        n4Cleared = true;
    }
}
