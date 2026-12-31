package com.example.netmirror4.ui.services;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.netmirror4.data.model.N4ServiceSection;
import com.example.netmirror4.data.model.N4StreamingService;
import com.example.netmirror4.data.repository.N4ServiceRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Builds the flat list shown on the services screen and keeps track of picked service ids.
 * A service listed in several sections (e.g. Netflix) shares one id, so it toggles everywhere.
 */
public class N4SelectServicesViewModel extends ViewModel {

    private final List<N4ServiceListItem> n4Items;
    private final MutableLiveData<Set<String>> n4SelectedIds =
            new MutableLiveData<>(Collections.emptySet());
    private boolean n4Preselected;

    public N4SelectServicesViewModel() {
        n4Items = buildItems(N4ServiceRepository.getInstance().getSections());
    }

    @NonNull
    public List<N4ServiceListItem> getItems() {
        return n4Items;
    }

    /** Every listed service in list order; one in several sections appears several times. */
    @NonNull
    public List<N4StreamingService> getServices() {
        List<N4StreamingService> services = new ArrayList<>();
        for (N4ServiceListItem item : n4Items) {
            if (item.getService() != null) {
                services.add(item.getService());
            }
        }
        return services;
    }

    @NonNull
    public LiveData<Set<String>> getSelectedIds() {
        return n4SelectedIds;
    }

    /** Starts with the saved services (edit mode); only the first call counts. */
    public void preselect(@NonNull Set<String> ids) {
        if (!n4Preselected) {
            n4Preselected = true;
            n4SelectedIds.setValue(Collections.unmodifiableSet(new HashSet<>(ids)));
        }
    }

    public void toggle(@NonNull N4StreamingService service) {
        Set<String> current = n4SelectedIds.getValue();
        Set<String> updated = current == null ? new HashSet<>() : new HashSet<>(current);
        if (!updated.remove(service.getId())) {
            updated.add(service.getId());
        }
        n4SelectedIds.setValue(Collections.unmodifiableSet(updated));
    }

    /** Picks all of {@code services}, keeping what is already picked. */
    public void addAll(@NonNull List<N4StreamingService> services) {
        Set<String> current = n4SelectedIds.getValue();
        Set<String> updated = current == null ? new HashSet<>() : new HashSet<>(current);
        for (N4StreamingService service : services) {
            updated.add(service.getId());
        }
        if (!updated.equals(current)) {
            n4SelectedIds.setValue(Collections.unmodifiableSet(updated));
        }
    }

    private static List<N4ServiceListItem> buildItems(List<N4ServiceSection> sections) {
        List<N4ServiceListItem> list = new ArrayList<>();
        list.add(N4ServiceListItem.intro());
        for (N4ServiceSection section : sections) {
            list.add(N4ServiceListItem.header(section.getTitleRes(), section.getServices()));
            for (N4StreamingService service : section.getServices()) {
                list.add(N4ServiceListItem.service(service));
            }
        }
        return Collections.unmodifiableList(list);
    }
}
