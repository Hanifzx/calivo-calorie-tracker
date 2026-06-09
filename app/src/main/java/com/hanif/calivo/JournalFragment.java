package com.hanif.calivo;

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

    private static final int TARGET_KCAL = 2000;
    private static final int TARGET_PROTEIN = 150;
    private static final int TARGET_CARBS = 250;
    private static final int TARGET_FAT = 65;

    private CircularProgressView circularProgress;
    private ProgressBar pbProtein, pbKarbo, pbLemak;
    private TextView tvProtein, tvKarbo, tvLemak, tvSummaryText;
    private RecyclerView rvJournal;

    private DailyLogAdapter adapter;
    private List<DailyLog> logList = new ArrayList<>();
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
        rvJournal = view.findViewById(R.id.rv_journal_log);

        adapter = new DailyLogAdapter(requireContext(), logList, this);
        rvJournal.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvJournal.setAdapter(adapter);

        loadData();
    }

    @Override
    public void onResume() {
        super.onResume();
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
                    adapter.notifyDataSetChanged();
                    updateSummary(summary[0], summary[1], summary[2], summary[3]);
                });
            }
        });
    }

    private void updateSummary(double kcal, double protein, double carbs, double fat) {
        float kcalProgress = (float) (kcal / TARGET_KCAL);
        circularProgress.setProgress(kcalProgress);
        circularProgress.setCenterText(String.valueOf((int) kcal));
        circularProgress.setLabelText("Kcal");
        circularProgress.setSubLabelText("");

        tvProtein.setText((int) protein + "/" + TARGET_PROTEIN + "g");
        pbProtein.setProgress((int) Math.min(100, (protein / TARGET_PROTEIN) * 100));

        tvKarbo.setText((int) carbs + "/" + TARGET_CARBS + "g");
        pbKarbo.setProgress((int) Math.min(100, (carbs / TARGET_CARBS) * 100));

        tvLemak.setText((int) fat + "/" + TARGET_FAT + "g");
        pbLemak.setProgress((int) Math.min(100, (fat / TARGET_FAT) * 100));

        tvSummaryText.setText((int) kcal + " Kcal masuk hari ini dari target " + TARGET_KCAL + " Kcal");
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
