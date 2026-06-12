package com.hanif.calivo;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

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

public class JournalFragment extends Fragment implements DailyLogAdapter.OnDeleteClickListener {

    private int targetKcal;
    private int targetProtein;
    private int targetKarbo;
    private int targetLemak;

    private CircularProgressView circularProgress;
    private ProgressBar pbProtein, pbKarbo, pbLemak;
    private TextView tvProtein, tvKarbo, tvLemak, tvSummaryText, tvEmpty;
    private TextView tvBerat, tvTinggi, tvBmi, tvBmr, tvBmiStatus;
    private RecyclerView rvJournal;

    private DailyLogAdapter adapter;
    private final List<DailyLog> logList = new ArrayList<>();
    private DatabaseHelper dbHelper;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_journal, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = DatabaseHelper.getInstance(requireContext());

        circularProgress = view.findViewById(R.id.circular_progress_journal);
        pbProtein = view.findViewById(R.id.pb_journal_protein);
        pbKarbo = view.findViewById(R.id.pb_journal_karbo);
        pbLemak = view.findViewById(R.id.pb_journal_lemak);
        tvProtein = view.findViewById(R.id.tv_journal_protein);
        tvKarbo = view.findViewById(R.id.tv_journal_karbo);
        tvLemak = view.findViewById(R.id.tv_journal_lemak);
        tvSummaryText = view.findViewById(R.id.tv_journal_summary_text);
        tvEmpty = view.findViewById(R.id.tv_empty);
        tvBerat = view.findViewById(R.id.tv_journal_berat);
        tvTinggi = view.findViewById(R.id.tv_journal_tinggi);
        tvBmi = view.findViewById(R.id.tv_journal_bmi);
        tvBmiStatus = view.findViewById(R.id.tv_journal_bmi_status);
        tvBmr = view.findViewById(R.id.tv_journal_bmr);
        rvJournal = view.findViewById(R.id.rv_journal_log);

        adapter = new DailyLogAdapter(requireContext(), logList, this);
        rvJournal.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvJournal.setAdapter(adapter);
        adapter.setOnItemClickListener(log -> showFoodDetailDialog(log));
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

    @Override
    public void onResume() {
        super.onResume();
        Context ctx = requireContext();
        targetKcal = NutritionCalculator.getTargetKcal(ctx);
        targetProtein = NutritionCalculator.getTargetProtein(ctx);
        targetKarbo = NutritionCalculator.getTargetKarbo(ctx);
        targetLemak = NutritionCalculator.getTargetLemak(ctx);

        float berat = NutritionCalculator.getBerat(ctx);
        float tinggi = NutritionCalculator.getTinggi(ctx);
        float bmi = NutritionCalculator.getBmi(ctx);
        if (bmi <= 0f) {
            bmi = NutritionCalculator.hitungBmi(berat, tinggi);
        }
        android.content.SharedPreferences prefs = ctx.getSharedPreferences(NutritionCalculator.PREFS_NAME, Context.MODE_PRIVATE);
        String tglLahir = prefs.getString(NutritionCalculator.KEY_TANGGAL_LAHIR, "");
        int usia = NutritionCalculator.hitungUsia(tglLahir);
        int kelamin = prefs.getInt(NutritionCalculator.KEY_JENIS_KELAMIN, NutritionCalculator.DEFAULT_KELAMIN);
        int bmr = NutritionCalculator.hitungBmr(berat, tinggi, usia, kelamin);

        if (tvBerat != null) tvBerat.setText(berat <= 0f ? "–" : NutritionCalculator.formatDecimal(berat) + " kg");
        if (tvTinggi != null) tvTinggi.setText(tinggi <= 0f ? "–" : NutritionCalculator.formatDecimal(tinggi) + " cm");
        if (tvBmi != null) tvBmi.setText(bmi <= 0f ? "–" : String.format(java.util.Locale.getDefault(), "%.1f", bmi));
        if (tvBmiStatus != null) {
            if (bmi <= 0f) {
                tvBmiStatus.setVisibility(View.GONE);
            } else {
                tvBmiStatus.setVisibility(View.VISIBLE);
                tvBmiStatus.setText(NutritionCalculator.getBmiCategory(bmi));
            }
        }
        if (tvBmr != null) tvBmr.setText(bmr <= 0 ? "–" : String.format(java.util.Locale.getDefault(), "%,d", bmr) + " Kcal");

        loadData();
    }

    private void loadData() {
        executor.execute(() -> {
            List<DailyLog> logs = dbHelper.getTodayLogs();  
            double[] summary = dbHelper.getTodaySummary();
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    logList.clear();
                    logList.addAll(logs);
                    if (logList.isEmpty()) {
                        tvEmpty.setVisibility(View.VISIBLE);
                        rvJournal.setVisibility(View.GONE);
                    } else {
                        tvEmpty.setVisibility(View.GONE);
                        rvJournal.setVisibility(View.VISIBLE);
                    }
                    adapter.notifyDataSetChanged();
                    updateSummary(summary[0], summary[1], summary[2], summary[3]);
                });
            }
        });
    }

    private void updateSummary(double kcal, double protein, double carbs, double fat) {
        if (targetKcal <= 0) {
            circularProgress.setProgress(0f);
            circularProgress.setCenterText(String.valueOf((int) kcal));
            circularProgress.setLabelText("Kcal");
            circularProgress.setSubLabelText("");

            tvProtein.setText((int) protein + "/–");
            pbProtein.setProgress(0);

            tvKarbo.setText((int) carbs + "/–");
            pbKarbo.setProgress(0);

            tvLemak.setText((int) fat + "/–");
            pbLemak.setProgress(0);

            tvSummaryText.setText((int) kcal + " Kcal masuk hari ini dari target – Kcal");
        } else {
            float kcalProgress = (float) Math.min(1.0, kcal / targetKcal);
            circularProgress.setProgress(kcalProgress);
            circularProgress.setCenterText(String.valueOf((int) kcal));
            circularProgress.setLabelText("Kcal");
            circularProgress.setSubLabelText("");

            // Protein
            tvProtein.setText((int) protein + "/" + targetProtein + "g");
            pbProtein.setProgress(targetProtein > 0
                    ? (int) Math.min(100, (protein / targetProtein) * 100)
                    : 0);

            // Karbo
            tvKarbo.setText((int) carbs + "/" + targetKarbo + "g");
            pbKarbo.setProgress(targetKarbo > 0
                    ? (int) Math.min(100, (carbs / targetKarbo) * 100)
                    : 0);

            // Lemak
            tvLemak.setText((int) fat + "/" + targetLemak + "g");
            pbLemak.setProgress(targetLemak > 0
                    ? (int) Math.min(100, (fat / targetLemak) * 100)
                    : 0);

            tvSummaryText.setText((int) kcal + " Kcal masuk hari ini dari target " + targetKcal + " Kcal");
        }
    }

    @Override
    public void onDeleteClick(DailyLog log, int position) {
        executor.execute(() -> {
            dbHelper.deleteLog(log.getId());
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    adapter.removeItem(position);
                    loadData();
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
