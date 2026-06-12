package com.hanif.calivo;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hanif.calivo.adapter.DailyLogAdapter;
import com.hanif.calivo.database.DatabaseHelper;
import com.hanif.calivo.model.DailyLog;
import com.hanif.calivo.view.CircularProgressView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomeFragment extends Fragment implements DailyLogAdapter.OnDeleteClickListener {

    private int targetKcal;
    private int targetProtein;
    private int targetKarbo;
    private int targetLemak;

    private CircularProgressView circularProgress;
    private ProgressBar pbProtein, pbKarbo, pbLemak;
    private TextView tvProtein, tvKarbo, tvLemak;
    private TextView tvProteinTarget, tvKarboTarget, tvLemakTarget;
    private RecyclerView rvDailyLog;
    private TextView tvEmpty;
    private TextView tvLihatSemua;

    private DailyLogAdapter adapter;
    private final List<DailyLog> logList = new ArrayList<>();
    private DatabaseHelper dbHelper;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = DatabaseHelper.getInstance(requireContext());

        circularProgress = view.findViewById(R.id.circular_progress);
        pbProtein = view.findViewById(R.id.pb_protein);
        pbKarbo = view.findViewById(R.id.pb_karbo);
        pbLemak = view.findViewById(R.id.pb_lemak);
        tvProtein = view.findViewById(R.id.tv_protein_value);
        tvKarbo = view.findViewById(R.id.tv_karbo_value);
        tvLemak = view.findViewById(R.id.tv_lemak_value);
        tvProteinTarget = view.findViewById(R.id.tv_protein_target);
        tvKarboTarget = view.findViewById(R.id.tv_karbo_target);
        tvLemakTarget = view.findViewById(R.id.tv_lemak_target);
        rvDailyLog = view.findViewById(R.id.rv_daily_log);
        tvEmpty = view.findViewById(R.id.tv_empty);
        tvLihatSemua = view.findViewById(R.id.tv_lihat_semua);

        adapter = new DailyLogAdapter(requireContext(), logList, this);
        rvDailyLog.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvDailyLog.setAdapter(adapter);
        adapter.setOnItemClickListener(log -> showFoodDetailDialog(log));

        android.widget.ImageButton btnNotification = view.findViewById(R.id.btn_notification);
        if (btnNotification != null) {
            btnNotification.setOnClickListener(v -> showPremiumPromoDialog());
        }

        if (tvLihatSemua != null) {
            tvLihatSemua.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).navigateToTab(1);
                }
            });
        }
    }

    private void showFoodDetailDialog(com.hanif.calivo.model.DailyLog log) {
        android.content.Intent intent = new android.content.Intent(requireContext(), DetailActivity.class);
        intent.putExtra(DetailActivity.EXTRA_READ_ONLY, true);
        intent.putExtra(SearchActivity.EXTRA_FOOD_NAME, log.getFoodName());
        String serving = log.getServingDesc() != null ? log.getServingDesc() : "1 porsi";
        intent.putExtra(SearchActivity.EXTRA_SERVING, serving);
        intent.putExtra(SearchActivity.EXTRA_CALORIES, log.getCalories());
        intent.putExtra(SearchActivity.EXTRA_PROTEIN, log.getProtein());
        intent.putExtra(SearchActivity.EXTRA_CARBS, log.getCarbs());
        intent.putExtra(SearchActivity.EXTRA_FAT, log.getFat());
        startActivity(intent);
    }

    private void showPremiumPromoDialog() {
        android.app.Dialog dialog = new android.app.Dialog(requireContext());
        dialog.setContentView(R.layout.dialog_premium_promo);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setLayout(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.findViewById(R.id.btn_dismiss).setOnClickListener(v -> dialog.dismiss());
        dialog.findViewById(R.id.btn_upgrade).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    @Override
    public void onResume() {
        super.onResume();
        Context ctx = requireContext();
        targetKcal = NutritionCalculator.getTargetKcal(ctx);
        targetProtein = NutritionCalculator.getTargetProtein(ctx);
        targetKarbo = NutritionCalculator.getTargetKarbo(ctx);
        targetLemak = NutritionCalculator.getTargetLemak(ctx);

        if (targetKcal == NutritionCalculator.DEFAULT_TARGET_KCAL) {
            NutritionCalculator.recalculateAndSave(ctx);
            targetKcal = NutritionCalculator.getTargetKcal(ctx);
            targetProtein = NutritionCalculator.getTargetProtein(ctx);
            targetKarbo = NutritionCalculator.getTargetKarbo(ctx);
            targetLemak = NutritionCalculator.getTargetLemak(ctx);
        }

        loadTodayData();
    }

    /**
     * Load data
     */
    private void loadTodayData() {
        executor.execute(() -> {
            List<DailyLog> logs = dbHelper.getTodayLogs();
            double[] summary = dbHelper.getTodaySummary();

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    List<DailyLog> displayList = logs.size() >= 3 ? logs.subList(0, 3) : logs;
                    logList.clear();
                    logList.addAll(displayList);
                    adapter.notifyDataSetChanged();
                    updateUI(summary[0], summary[1], summary[2], summary[3]);
                    boolean isEmpty = logs.isEmpty();
                    tvEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
                    if (tvLihatSemua != null) {
                        tvLihatSemua.setVisibility(logs.size() >= 3 ? View.VISIBLE : View.GONE);
                    }
                });
            }
        });
    }

    private void updateUI(double kcal, double protein, double carbs, double fat) {
        if (targetKcal <= 0) {
            circularProgress.setProgress(0f);
            circularProgress.setCenterText("–");
            circularProgress.setLabelText("Kcal Tersisa");
            circularProgress.setSubLabelText("DARI – HARIAN");
        } else {
            double remaining = Math.max(0, targetKcal - kcal);
            float kcalProgress = (float) Math.min(1.0, kcal / targetKcal);
            circularProgress.setProgress(kcalProgress);
            circularProgress.setCenterText(String.valueOf((int) remaining));
            circularProgress.setLabelText("Kcal Tersisa");
            circularProgress.setSubLabelText("DARI " + targetKcal + " HARIAN");
        }

        // Protein
        tvProtein.setText((int) protein + "g");
        tvProteinTarget.setText(targetProtein > 0 ? "dari " + targetProtein + "g" : "dari –");
        pbProtein.setProgress(targetProtein > 0
                ? (int) Math.min(100, (protein / targetProtein) * 100)
                : 0);

        // Karbo
        tvKarbo.setText((int) carbs + "g");
        tvKarboTarget.setText(targetKarbo > 0 ? "dari " + targetKarbo + "g" : "dari –");
        pbKarbo.setProgress(targetKarbo > 0
                ? (int) Math.min(100, (carbs / targetKarbo) * 100)
                : 0);

        // Lemak
        tvLemak.setText((int) fat + "g");
        tvLemakTarget.setText(targetLemak > 0 ? "dari " + targetLemak + "g" : "dari –");
        pbLemak.setProgress(targetLemak > 0
                ? (int) Math.min(100, (fat / targetLemak) * 100)
                : 0);
    }

    @Override
    public void onDeleteClick(DailyLog log, int position) {
        executor.execute(() -> {
            dbHelper.deleteLog(log.getId());
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    adapter.removeItem(position);
                    loadTodayData();
                    Toast.makeText(requireContext(), "Makanan dihapus", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
