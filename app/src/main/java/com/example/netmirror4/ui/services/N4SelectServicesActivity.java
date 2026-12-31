package com.example.netmirror4.ui.services;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4StreamingService;
import com.example.netmirror4.data.repository.N4SelectionRepository;
import com.example.netmirror4.ui.base.N4BaseActivity;
import com.example.netmirror4.ui.common.N4ServiceApps;
import com.example.netmirror4.ui.common.N4ToolbarController;
import com.example.netmirror4.ui.onboarding.N4Onboarding13Activity;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Onboarding, after the country: choose the services you have. The button works once at least one is picked;
 * it saves the picks, and opens the intro pages. The back button returns to the
 * country screen. Opened from Settings or Discover (edit mode) it starts with the saved picks,
 * and "Done" saves and goes back.
 */
public class N4SelectServicesActivity extends N4BaseActivity implements N4ServicesAdapter.N4Listener {

    private static final String N4_EXTRA_EDIT = "n4_edit";

    private N4SelectServicesViewModel n4ViewModel;
    private N4ServicesAdapter n4Adapter;
    private TextView n4DoneButton;
    private boolean n4Edit;

    /** Services picker opened from Settings / Discover to change the saved picks. */
    @NonNull
    public static Intent editIntent(@NonNull Context context) {
        return new Intent(context, N4SelectServicesActivity.class).putExtra(N4_EXTRA_EDIT, true);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.n4_activity_select_services);
        applySystemBarPadding(findViewById(R.id.n4_services_root));
        n4Edit = getIntent().getBooleanExtra(N4_EXTRA_EDIT, false);

        new N4ToolbarController(findViewById(R.id.n4_toolbar))
                .setTitle(R.string.n4_select_services_title)
                .setNavigation(R.drawable.n4_ic_back, R.string.n4_action_back, v -> finish());

        n4ViewModel = new ViewModelProvider(this).get(N4SelectServicesViewModel.class);
        if (n4Edit) {
            n4ViewModel.preselect(N4SelectionRepository.getInstance().getServiceIds());
        }
        n4DoneButton = findViewById(R.id.n4_services_done);
        n4DoneButton.setOnClickListener(v -> save());

        setUpList();
        n4ViewModel.getSelectedIds().observe(this, this::render);
    }

    private void setUpList() {
        RecyclerView list = findViewById(R.id.n4_services_list);
        list.setLayoutManager(new LinearLayoutManager(this));
        n4Adapter = new N4ServicesAdapter(n4ViewModel.getItems(), this);
        list.setAdapter(n4Adapter);
    }

    @Override
    public void onServiceClick(@NonNull N4StreamingService service) {
        n4ViewModel.toggle(service);
    }

    @Override
    public void onAddAll(@NonNull List<N4StreamingService> services) {
        n4ViewModel.addAll(services);
    }

    @Override
    public void onAddInstalled() {
        List<N4StreamingService> installed = N4ServiceApps.installed(this, n4ViewModel.getServices());
        n4ViewModel.addAll(installed);
        Toast.makeText(this, installed.isEmpty() ? R.string.n4_select_services_none_installed
                : R.string.n4_select_services_installed_added, Toast.LENGTH_SHORT).show();
    }

    private void render(@NonNull Set<String> selectedIds) {
        n4Adapter.setSelectedIds(selectedIds);
        n4DoneButton.setEnabled(!selectedIds.isEmpty());
        if (n4Edit) {
            n4DoneButton.setText(R.string.n4_action_done);
        } else if (selectedIds.isEmpty()) {
            n4DoneButton.setText(getResources().getQuantityString(R.plurals.n4_welcome_pick_more, 1, 1));
        } else {
            n4DoneButton.setText(R.string.n4_welcome_continue);
        }
    }

    /** Saves the picks; during onboarding opens the intro pages next. */
    private void save() {
        Set<String> ids = n4ViewModel.getSelectedIds().getValue();
        N4SelectionRepository.getInstance().setServiceIds(ids != null ? ids : new HashSet<>());
        if (n4Edit) {
            finish();
            return;
        }
        startActivity(new Intent(this, N4Onboarding13Activity.class));
    }
}
