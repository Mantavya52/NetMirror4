package com.example.netmirror4.ui.details;

import android.app.Dialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.netmirror4.R;
import com.example.netmirror4.data.model.N4MediaDetails;
import com.example.netmirror4.data.model.N4WatchOption;
import com.example.netmirror4.ui.common.N4ServiceApps;
import com.example.netmirror4.ui.common.N4ServiceBadges;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

/** "All Options to Play": every service the title is on, with how (subscription, free...). */
public class N4AllOptionsSheet extends BottomSheetDialogFragment {

    static final String N4_TAG = "n4_all_options";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.n4_sheet_all_options, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.findViewById(R.id.n4_sheet_close).setOnClickListener(v -> dismiss());

        N4DetailsViewModel viewModel = new ViewModelProvider(requireActivity())
                .get(N4DetailsViewModel.class);
        N4DetailsViewModel.N4State state = viewModel.getState().getValue();
        N4MediaDetails details = state != null ? state.n4Details : null;
        if (details == null) {
            dismiss();
            return;
        }
        LinearLayout rows = view.findViewById(R.id.n4_sheet_rows);
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        int index = 0;
        for (N4WatchOption option : details.n4WatchOptions) {
            View row = inflater.inflate(R.layout.n4_item_sheet_option, rows, false);
            N4ServiceBadges.apply(row.findViewById(R.id.n4_option_logo), option.n4Service,
                    R.drawable.n4_bg_logo_badge);
            ((TextView) row.findViewById(R.id.n4_option_name)).setText(option.n4Service.getName());
            ((TextView) row.findViewById(R.id.n4_option_offer)).setText(option.getLabelRes());
            row.setOnClickListener(v -> {
                N4ServiceApps.play(requireContext(), option.n4Service, details.n4WatchLink);
                dismiss();
            });
            // Rows go above the JustWatch credit, which is the last child.
            rows.addView(row, index++);
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        View sheet = dialog == null ? null
                : dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (sheet != null) {
            // The layout draws its own light, rounded panel.
            sheet.setBackgroundColor(Color.TRANSPARENT);
            BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(sheet);
            behavior.setSkipCollapsed(true);
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }
    }
}
