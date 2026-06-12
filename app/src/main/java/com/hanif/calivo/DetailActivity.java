package com.hanif.calivo;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.Context;
import android.view.inputmethod.InputMethodManager;

import androidx.appcompat.app.AppCompatActivity;

import com.hanif.calivo.database.DatabaseHelper;
import com.hanif.calivo.model.DailyLog;
import com.hanif.calivo.view.DonutChartView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DetailActivity extends AppCompatActivity {
    public static final String EXTRA_READ_ONLY = "extra_read_only";

    private EditText etServingAmount;
    private TextView tvServingUnit;
    private TextView tvKarboDetail, tvFatDetail, tvProteinDetail;
    private TextView tvGiziPorsi, tvGiziEnergi, tvGiziLemak, tvGiziKarbo, tvGiziProtein;
    private DonutChartView donutChart;

    private double baseAmount = 1.0;
    private double baseCalories = 0;
    private double baseProtein = 0;
    private double baseCarbs = 0;
    private double baseFat = 0;
    private String servingUnit = "";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        ImageButton btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        TextView tvFoodName = findViewById(R.id.tv_food_name_detail);
        etServingAmount = findViewById(R.id.et_serving_amount);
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

        LinearLayout rowServingAmount = findViewById(R.id.row_serving_amount);
        ImageView btnEditServing = findViewById(R.id.btn_edit_serving);

        android.view.View.OnClickListener editServingListener = v -> {
            etServingAmount.requestFocus();
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showSoftInput(etServingAmount, InputMethodManager.SHOW_IMPLICIT);
            }
            if (etServingAmount.getText() != null) {
                etServingAmount.setSelection(etServingAmount.getText().length());
            }
        };

        boolean readOnly = getIntent().getBooleanExtra(EXTRA_READ_ONLY, false);
        String foodName = getIntent().getStringExtra(SearchActivity.EXTRA_FOOD_NAME);
        String serving = getIntent().getStringExtra(SearchActivity.EXTRA_SERVING);
        baseCalories = getIntent().getDoubleExtra(SearchActivity.EXTRA_CALORIES, 0);
        baseProtein = getIntent().getDoubleExtra(SearchActivity.EXTRA_PROTEIN, 0);
        baseCarbs = getIntent().getDoubleExtra(SearchActivity.EXTRA_CARBS, 0);
        baseFat = getIntent().getDoubleExtra(SearchActivity.EXTRA_FAT, 0);

        tvFoodName.setText(foodName);

        android.view.View btnSimpan = findViewById(R.id.btn_simpan);
        if (readOnly) {
            btnSimpan.setVisibility(android.view.View.GONE);
            etServingAmount.setEnabled(false);
            etServingAmount.setFocusable(false);
            btnEditServing.setVisibility(android.view.View.GONE);
            rowServingAmount.setClickable(false);
        } else {
            rowServingAmount.setOnClickListener(editServingListener);
            btnEditServing.setOnClickListener(editServingListener);
        }

        parseServing(serving);
        etServingAmount.setText(formatAmount(baseAmount));
        tvServingUnit.setText(servingUnit);

        refreshNutritionUI(baseCalories, baseProtein, baseCarbs, baseFat);

        etServingAmount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                double current = parseInputAmount(s.toString());
                if (current <= 0 || baseAmount <= 0)
                    return;
                double multiplier = current / baseAmount;
                refreshNutritionUI(
                        baseCalories * multiplier,
                        baseProtein * multiplier,
                        baseCarbs * multiplier,
                        baseFat * multiplier);
                tvGiziPorsi.setText(s.toString().trim() + " " + servingUnit);
            }
        });

        if (!readOnly) {
            final String finalFoodName = foodName;
            btnSimpan.setOnClickListener(v -> {
                double current = parseInputAmount(etServingAmount.getText().toString());
                double multiplier = (current > 0 && baseAmount > 0) ? current / baseAmount : 1.0;
                String finalServingDesc = etServingAmount.getText().toString().trim() + " " + servingUnit;
                saveAndFinish(
                        finalFoodName,
                        finalServingDesc,
                        baseCalories * multiplier,
                        baseProtein * multiplier,
                        baseCarbs * multiplier,
                        baseFat * multiplier);
            });
        }
    }

    private void parseServing(String serving) {
        if (serving == null || serving.isEmpty())
            return;

        String raw = serving.startsWith("Per ") ? serving.substring(4).trim() : serving.trim();

        Pattern p = Pattern.compile("^([\\d./]+)\\s*(.*)$");
        Matcher m = p.matcher(raw);
        if (m.find()) {
            baseAmount = evaluateFraction(m.group(1));
            servingUnit = m.group(2).trim();
        } else {
            servingUnit = raw;
        }
    }

    private double evaluateFraction(String raw) {
        try {
            if (raw.contains("/")) {
                String[] parts = raw.split("/");
                return Double.parseDouble(parts[0]) / Double.parseDouble(parts[1]);
            }
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            return 1.0;
        }
    }

    private double parseInputAmount(String text) {
        try {
            return Double.parseDouble(text.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String formatAmount(double val) {
        if (val == Math.floor(val) && !Double.isInfinite(val)) {
            return String.valueOf((int) val);
        }
        return String.format("%.2f", val).replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    private void refreshNutritionUI(double cal, double protein, double carbs, double fat) {
        donutChart.setMacros(protein, carbs, fat, cal);

        tvKarboDetail.setText(String.format("Karbo: %.1fg", carbs));
        tvFatDetail.setText(String.format("Lemak: %.1fg", fat));
        tvProteinDetail.setText(String.format("Protein: %.1fg", protein));

        String currentInput = etServingAmount.getText() != null
                ? etServingAmount.getText().toString().trim()
                : formatAmount(baseAmount);
        tvGiziPorsi.setText(currentInput + " " + servingUnit);
        tvGiziEnergi.setText((int) cal + " kkal");
        tvGiziLemak.setText(String.format("%.2fg", fat));
        tvGiziKarbo.setText(String.format("%.2fg", carbs));
        tvGiziProtein.setText(String.format("%.2fg", protein));
    }

    private void saveAndFinish(String foodName, String servingDesc, double calories, double protein, double carbs,
            double fat) {
        findViewById(R.id.btn_simpan).setEnabled(false);

        executor.execute(() -> {
            DailyLog log = new DailyLog(foodName, servingDesc, calories, protein, carbs, fat);
            DatabaseHelper.getInstance(getApplicationContext()).insertLog(log);
            runOnUiThread(this::finish);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
