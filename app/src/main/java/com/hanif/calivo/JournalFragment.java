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
        if (targetKcal <= 0)
            targetKcal = NutritionCalculator.DEFAULT_TARGET_KCAL;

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
