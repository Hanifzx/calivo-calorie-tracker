package com.hanif.calivo;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.Locale;

public class ProfileFragment extends Fragment {

    // ── Views ─────────────────────────────────────────────────────────────────
    private TextView tvNama, tvEmail;
    private TextView tvBerat, tvTinggi, tvBmi, tvBmiStatus;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_profile, container, false);

        tvNama = root.findViewById(R.id.tv_nama);
        tvEmail = root.findViewById(R.id.tv_email);
        tvBerat = root.findViewById(R.id.tv_berat);
        tvTinggi = root.findViewById(R.id.tv_tinggi);
        tvBmi = root.findViewById(R.id.tv_bmi);
        tvBmiStatus = root.findViewById(R.id.tv_bmi_status);

        View btnSettings = root.findViewById(R.id.btn_settings);
        if (btnSettings != null) {
            btnSettings.setOnClickListener(v -> startActivity(new Intent(requireActivity(), SettingsActivity.class)));
        }

        android.widget.Button btnGetPremium = root.findViewById(R.id.btn_get_premium);
        if (btnGetPremium != null) {
            btnGetPremium.setOnClickListener(v -> showPremiumPromoDialog());
        }

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAndDisplayProfile();
    }

    // ── Load & display ────────────────────────────────────────────────────────

    private void loadAndDisplayProfile() {
        if (getContext() == null)
            return;

        String nama = NutritionCalculator.getNama(requireContext());
        String email = NutritionCalculator.getEmail(requireContext());
        float berat = NutritionCalculator.getBerat(requireContext());
        float tinggi = NutritionCalculator.getTinggi(requireContext());

        // Hitung BMI
        float bmi = NutritionCalculator.getBmi(requireContext());
        if (bmi == 0f) {
            bmi = NutritionCalculator.hitungBmi(berat, tinggi);
        }

        if (tvNama != null)
            tvNama.setText(nama);
        if (tvEmail != null)
            tvEmail.setText(email);
        if (tvBerat != null)
            tvBerat.setText(berat <= 0f ? "–" : NutritionCalculator.formatDecimal(berat) + " kg");
        if (tvTinggi != null)
            tvTinggi.setText(tinggi <= 0f ? "–" : NutritionCalculator.formatDecimal(tinggi) + " cm");
        if (tvBmi != null)
            tvBmi.setText(bmi <= 0f ? "–" : String.format(Locale.getDefault(), "%.1f", bmi));

        if (tvBmiStatus != null) {
            if (bmi <= 0f) {
                tvBmiStatus.setVisibility(View.GONE);
            } else {
                tvBmiStatus.setVisibility(View.VISIBLE);
                tvBmiStatus.setText(NutritionCalculator.getBmiCategory(bmi));
            }
        }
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
