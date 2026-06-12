package com.hanif.calivo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class AiFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_ai, container, false);
        android.widget.Button btnUpgrade = root.findViewById(R.id.btn_upgrade);
        if (btnUpgrade != null) {
            btnUpgrade.setOnClickListener(v -> showPremiumPromoDialog());
        }
        return root;
    }

    private void showPremiumPromoDialog() {
        android.app.Dialog dialog = new android.app.Dialog(requireContext());
        dialog.setContentView(R.layout.dialog_premium_promo);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setLayout(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT, 
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
        dialog.findViewById(R.id.btn_dismiss).setOnClickListener(v -> dialog.dismiss());
        dialog.findViewById(R.id.btn_upgrade).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}
