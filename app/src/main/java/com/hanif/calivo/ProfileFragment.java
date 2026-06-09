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

public class ProfileFragment extends Fragment {

    // ── Views ─────────────────────────────────────────────────────────────────
    private TextView tvNama, tvEmail;
    private TextView tvBerat, tvTinggi, tvBmi;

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

        TextView btnSettings = root.findViewById(R.id.btn_settings);
        if (btnSettings != null) {
            btnSettings.setOnClickListener(v -> startActivity(new Intent(requireActivity(), SettingsActivity.class)));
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
            tvBerat.setText(NutritionCalculator.formatDecimal(berat) + " kg");
        if (tvTinggi != null)
            tvTinggi.setText(NutritionCalculator.formatDecimal(tinggi) + " cm");
        if (tvBmi != null)
            tvBmi.setText(String.format("%.1f", bmi));
    }
}
