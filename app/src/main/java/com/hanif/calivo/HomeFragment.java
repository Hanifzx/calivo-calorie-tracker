package com.hanif.calivo;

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

    // Constants: Daily targets
    private static final int TARGET_KCAL = 2000;
    private static final int TARGET_PROTEIN = 150;
    private static final int TARGET_CARBS = 250;
    private static final int TARGET_FAT = 65;

    private CircularProgressView circularProgress;
    private ProgressBar pbProtein, pbKarbo, pbLemak;
    private TextView tvProtein, tvKarbo, tvLemak;
    private RecyclerView rvDailyLog;
    private TextView tvEmpty;

    private DailyLogAdapter adapter;
    private List<DailyLog> logList = new ArrayList<>();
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

        // Bind views
        circularProgress = view.findViewById(R.id.circular_progress);
        pbProtein = view.findViewById(R.id.pb_protein);
        pbKarbo = view.findViewById(R.id.pb_karbo);
        pbLemak = view.findViewById(R.id.pb_lemak);
        tvProtein = view.findViewById(R.id.tv_protein_value);
        tvKarbo = view.findViewById(R.id.tv_karbo_value);
        tvLemak = view.findViewById(R.id.tv_lemak_value);
        rvDailyLog = view.findViewById(R.id.rv_daily_log);
        tvEmpty = view.findViewById(R.id.tv_empty);

        // Setup RecyclerView
        adapter = new DailyLogAdapter(requireContext(), logList, this);
        rvDailyLog.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvDailyLog.setAdapter(adapter);

        // Initial load
        loadTodayData();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh when returning from DetailActivity
        loadTodayData();
    }

    /**
     * Load today's data from SQLite on background thread.
     */
    private void loadTodayData() {
        executor.execute(() -> {
            List<DailyLog> logs = dbHelper.getTodayLogs();
            double[] summary = dbHelper.getTodaySummary();

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    logList.clear();
                    logList.addAll(logs);
                    adapter.notifyDataSetChanged();
                    updateUI(summary[0], summary[1], summary[2], summary[3]);
                    tvEmpty.setVisibility(logList.isEmpty() ? View.VISIBLE : View.GONE);
                });
            }
        });
    }

    /**
     * Update all progress indicators with today's totals.
     */
    private void updateUI(double kcal, double protein, double carbs, double fat) {
        // Circular progress: remaining kcal
        double remaining = Math.max(0, TARGET_KCAL - kcal);
        float kcalProgress = (float) (kcal / TARGET_KCAL);
        circularProgress.setProgress(kcalProgress);
        circularProgress.setCenterText(String.valueOf((int) remaining));
        circularProgress.setLabelText("Kcal Tersisa");
        circularProgress.setSubLabelText("DARI " + TARGET_KCAL + " HARIAN");

        // Protein
        tvProtein.setText((int) protein + "g");
        pbProtein.setProgress((int) Math.min(100, (protein / TARGET_PROTEIN) * 100));

        // Karbo
        tvKarbo.setText((int) carbs + "g");
        pbKarbo.setProgress((int) Math.min(100, (carbs / TARGET_CARBS) * 100));

        // Lemak
        tvLemak.setText((int) fat + "g");
        pbLemak.setProgress((int) Math.min(100, (fat / TARGET_FAT) * 100));
    }

    /**
     * Called when delete button in RecyclerView is tapped.
     * Runs DELETE on background thread, then refreshes UI.
     */
    @Override
    public void onDeleteClick(DailyLog log, int position) {
        executor.execute(() -> {
            dbHelper.deleteLog(log.getId());
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    adapter.removeItem(position);
                    // Reload summary to recalculate totals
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
