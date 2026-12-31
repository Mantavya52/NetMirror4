package com.example.netmirror4.ui.country;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netmirror4.R;
import com.example.netmirror4.data.repository.N4SelectionRepository;
import com.example.netmirror4.ui.base.N4BaseActivity;
import com.example.netmirror4.ui.common.N4ToolbarController;
import com.example.netmirror4.ui.services.N4SelectServicesActivity;

/**
 * Onboarding, after the onboarding screens: pick a country (the USA is picked at first). The button saves it
 * and opens the services picker. Opened from Settings or Discover (edit mode) it starts on the
 * saved country, and "Done" saves and goes back.
 */
public class N4SelectCountryActivity extends N4BaseActivity {

    private static final String N4_EXTRA_EDIT = "n4_edit";

    private N4SelectCountryViewModel n4ViewModel;
    private N4CountryAdapter n4Adapter;

    /** Country picker opened from Settings / Discover to change the saved country. */
    @NonNull
    public static Intent editIntent(@NonNull Context context) {
        return new Intent(context, N4SelectCountryActivity.class).putExtra(N4_EXTRA_EDIT, true);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.n4_activity_select_country);
        applySystemBarPadding(findViewById(R.id.n4_country_root));

        boolean edit = getIntent().getBooleanExtra(N4_EXTRA_EDIT, false);
        N4ToolbarController toolbar = new N4ToolbarController(findViewById(R.id.n4_toolbar))
                .setTitle(R.string.n4_select_country_title);
        if (edit) {
            toolbar.setNavigation(R.drawable.n4_ic_back, R.string.n4_action_back, v -> finish());
        }

        n4ViewModel = new ViewModelProvider(this).get(N4SelectCountryViewModel.class);
        // The saved country; the USA for new users.
        n4ViewModel.preselect(N4SelectionRepository.getInstance().getCountry().getCode());
        TextView doneButton = findViewById(R.id.n4_country_done);
        doneButton.setText(edit ? R.string.n4_action_done : R.string.n4_welcome_continue);
        doneButton.setOnClickListener(v -> {
            String code = n4ViewModel.getSelectedCode().getValue();
            if (code != null) {
                N4SelectionRepository.getInstance().setCountry(code);
            }
            if (edit) {
                finish();
            } else {
                startActivity(new Intent(this, N4SelectServicesActivity.class));
            }
        });

        setUpList();
        n4ViewModel.getSelectedCode().observe(this, n4Adapter::setSelectedCode);
    }

    private void setUpList() {
        RecyclerView list = findViewById(R.id.n4_country_list);
        list.setLayoutManager(new LinearLayoutManager(this));
        n4Adapter = new N4CountryAdapter(n4ViewModel.getCountries(), n4ViewModel::select);
        list.setAdapter(n4Adapter);
    }
}
