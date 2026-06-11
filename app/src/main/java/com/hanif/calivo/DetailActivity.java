package com.hanif.calivo;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.hanif.calivo.database.DatabaseHelper;
import com.hanif.calivo.model.DailyLog;
import com.hanif.calivo.view.DonutChartView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DetailActivity extends AppCompatActivity {
    public static final String EXTRA_READ_ONLY = "extra_read_only";

    private TextView tvFoodName, tvServingAmount, tvServingUnit;
    private TextView tvKarboDetail, tvFatDetail, tvProteinDetail;
    private TextView tvGiziPorsi, tvGiziEnergi, tvGiziLemak, tvGiziKarbo, tvGiziProtein;
    private DonutChartView donutChart;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        // Back button
        ImageButton btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        // Bind views
        tvFoodName = findViewById(R.id.tv_food_name_detail);
        tvServingAmount = findViewById(R.id.tv_serving_amount);
        tvServingUnit = findViewById(R.id.tv_serving_unit);
        tvKarboDetail = findViewById(R.id.tv_karbo_detail);
        tvFatDetail = findViewById(R.id.tv_fat_detail);
        tvProteinDetail = findViewById(R.id.tv_protein_detail);
        tvGiziPorsi = findViewById(R.id.tv_gizi_porsi);
        tvGiziEnergi = findViewById(R.id.tv_gizi_energi);
        tvGiziLemak = findViewById(R.id.tv_gizi_lemak);
        tvGiziKarbo = findViewById(R.id.tv_gizi_karbo);
        tvGiziProtein = findViewById(R.id.tv_gizi_protein);
        donutChart = findViewById(R.id.donut_chart);

        // Get data from Intent
        boolean readOnly = getIntent().getBooleanExtra(EXTRA_READ_ONLY, false);
        String foodName = getIntent().getStringExtra(SearchActivity.EXTRA_FOOD_NAME);
        String serving = getIntent().getStringExtra(SearchActivity.EXTRA_SERVING);
        double calories = getIntent().getDoubleExtra(SearchActivity.EXTRA_CALORIES, 0);
        double protein = getIntent().getDoubleExtra(SearchActivity.EXTRA_PROTEIN, 0);
        double carbs = getIntent().getDoubleExtra(SearchActivity.EXTRA_CARBS, 0);
        double fat = getIntent().getDoubleExtra(SearchActivity.EXTRA_FAT, 0);

        // Populate UI
        tvFoodName.setText(foodName);

        // Parse serving string: "Per 100g" → show "100" as amount, "gram (g)" as unit
        String servingAmount = "100";
        String servingUnit = "gram (g)";
        if (serving != null && serving.contains("Per ")) {
            String raw = serving.replace("Per ", "").trim();
            // Try to split number from unit
            String[] parts = raw.split("(?<=\\d)(?=\\D)");
            if (parts.length >= 2) {
                servingAmount = parts[0];
                servingUnit = parts[1];
            } else {
                servingAmount = raw;
            }
        }
        tvServingAmount.setText(servingAmount);
        tvServingUnit.setText(servingUnit);

        // Donut chart
        donutChart.setMacros(protein, carbs, fat, calories);

        // Macro legend
        tvKarboDetail.setText(String.format("Karbo: %.1fg", carbs));
        tvFatDetail.setText(String.format("Lemak: %.1fg", fat));
        tvProteinDetail.setText(String.format("Protein: %.1fg", protein));

        // Nutrition table
        tvGiziPorsi.setText(serving != null ? serving.replace("Per ", "") + " gram (g)" : "100 gram (g)");
        tvGiziEnergi.setText((int) calories + " kkal");
        tvGiziLemak.setText(String.format("%.2fg", fat));
        tvGiziKarbo.setText(String.format("%.2fg", carbs));
        tvGiziProtein.setText(String.format("%.2fg", protein));

        // SIMPAN button
        android.view.View btnSimpan = findViewById(R.id.btn_simpan);
        if (readOnly) {
            btnSimpan.setVisibility(android.view.View.GONE);
        } else {
            final double finalCalories = calories;
            final double finalProtein = protein;
            final double finalCarbs = carbs;
            final double finalFat = fat;
            final String finalFoodName = foodName;
            btnSimpan.setOnClickListener(v -> saveAndFinish(
                    finalFoodName, finalCalories, finalProtein, finalCarbs, finalFat));
        }
    }

    private void saveAndFinish(String foodName, double calories, double protein, double carbs, double fat) {
        findViewById(R.id.btn_simpan).setEnabled(false);

        executor.execute(() -> {
            DailyLog log = new DailyLog(foodName, calories, protein, carbs, fat);
            DatabaseHelper.getInstance(getApplicationContext()).insertLog(log);

            runOnUiThread(() -> {
                finish();
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
