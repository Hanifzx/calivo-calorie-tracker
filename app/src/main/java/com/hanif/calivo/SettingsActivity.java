package com.hanif.calivo;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import java.util.Calendar;
import java.util.Locale;

public class SettingsActivity extends AppCompatActivity {

    private SharedPreferences prefs;

    private TextView tvNilaiNama, tvNilaiEmail, tvNilaiTglLahir;
    private TextView tvNilaiKelamin, tvNilaiBB, tvNilaiTB;
    private TextView tvNilaiAktivitas, tvNilaiTujuan, tvNilaiTema;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs = getSharedPreferences(NutritionCalculator.PREFS_NAME, Context.MODE_PRIVATE);

        ImageButton btnBack = findViewById(R.id.btn_back);
        if (btnBack != null)
            btnBack.setOnClickListener(v -> finish());

        tvNilaiNama = findSecondaryText(R.id.layout_nama);
        tvNilaiEmail = findSecondaryText(R.id.layout_email);
        tvNilaiTglLahir = findSecondaryText(R.id.layout_tanggal_lahir);
        tvNilaiKelamin = findSecondaryText(R.id.layout_jenis_kelamin);
        tvNilaiBB = findSecondaryText(R.id.layout_berat_badan);
        tvNilaiTB = findSecondaryText(R.id.layout_tinggi_badan);
        tvNilaiAktivitas = findSecondaryText(R.id.layout_tingkat_aktivitas);
        tvNilaiTujuan = findSecondaryText(R.id.layout_tujuan);
        tvNilaiTema = findSecondaryText(R.id.layout_tema);

        refreshAllDisplayValues();

        // ── 1. PROFIL PENGGUNA ────────────────────────────────────────────────
        // Nama
        setupTextInput(R.id.layout_nama, "Ubah Nama", "Nama pengguna",
                prefs.getString(NutritionCalculator.KEY_NAMA, ""),
                value -> {
                    prefs.edit().putString(NutritionCalculator.KEY_NAMA, value).apply();
                    if (tvNilaiNama != null)
                        tvNilaiNama.setText(value);
                });

        // Email
        setupTextInput(R.id.layout_email, "Ubah Email", "Alamat email",
                prefs.getString(NutritionCalculator.KEY_EMAIL, ""),
                value -> {
                    prefs.edit().putString(NutritionCalculator.KEY_EMAIL, value).apply();
                    if (tvNilaiEmail != null)
                        tvNilaiEmail.setText(value);
                });

        // Tanggal Lahir
        setupRow(R.id.layout_tanggal_lahir, () -> showDatePicker());

        // ── 2. DATA FISIK & TARGET ────────────────────────────────────────────
        // Jenis Kelamin
        setupRow(R.id.layout_jenis_kelamin, () -> showSingleChoice("Jenis Kelamin", NutritionCalculator.KELAMIN_OPTIONS,
                prefs.getInt(NutritionCalculator.KEY_JENIS_KELAMIN, NutritionCalculator.DEFAULT_KELAMIN),
                idx -> {
                    if (idx < 0)
                        return;
                    prefs.edit().putInt(NutritionCalculator.KEY_JENIS_KELAMIN, idx).apply();
                    if (tvNilaiKelamin != null)
                        tvNilaiKelamin.setText(NutritionCalculator.KELAMIN_OPTIONS[idx]);
                    recalculate();
                }));

        // Berat Badan
        setupRow(R.id.layout_berat_badan, () -> {
            String current = NutritionCalculator.formatDecimal(
                    prefs.getFloat(NutritionCalculator.KEY_BERAT, NutritionCalculator.DEFAULT_BERAT));
            showNumberInput("Ubah Berat Badan", "Berat (kg)", current, value -> {
                try {
                    float bb = Float.parseFloat(value);
                    if (bb > 0 && bb < 500) {
                        prefs.edit().putFloat(NutritionCalculator.KEY_BERAT, bb).apply();
                        if (tvNilaiBB != null)
                            tvNilaiBB.setText(NutritionCalculator.formatDecimal(bb) + " kg");
                        recalculate();
                    }
                } catch (NumberFormatException ignored) {
                }
            });
        });

        // Tinggi Badan
        setupRow(R.id.layout_tinggi_badan, () -> {
            String current = NutritionCalculator.formatDecimal(
                    prefs.getFloat(NutritionCalculator.KEY_TINGGI, NutritionCalculator.DEFAULT_TINGGI));
            showNumberInput("Ubah Tinggi Badan", "Tinggi (cm)", current, value -> {
                try {
                    float tb = Float.parseFloat(value);
                    if (tb > 0 && tb < 300) {
                        prefs.edit().putFloat(NutritionCalculator.KEY_TINGGI, tb).apply();
                        if (tvNilaiTB != null)
                            tvNilaiTB.setText(NutritionCalculator.formatDecimal(tb) + " cm");
                        recalculate();
                    }
                } catch (NumberFormatException ignored) {
                }
            });
        });

        // Tingkat Aktivitas
        setupRow(R.id.layout_tingkat_aktivitas,
                () -> showSingleChoice("Tingkat Aktivitas", NutritionCalculator.AKTIVITAS_OPTIONS,
                        prefs.getInt(NutritionCalculator.KEY_AKTIVITAS, NutritionCalculator.DEFAULT_AKTIVITAS),
                        idx -> {
                            if (idx < 0)
                                return;
                            prefs.edit().putInt(NutritionCalculator.KEY_AKTIVITAS, idx).apply();
                            if (tvNilaiAktivitas != null)
                                tvNilaiAktivitas.setText(NutritionCalculator.AKTIVITAS_SHORT_OPTIONS[idx]);
                            recalculate();
                        }));

        // Tujuan
        setupRow(R.id.layout_tujuan, () -> showSingleChoice("Tujuan", NutritionCalculator.TUJUAN_OPTIONS,
                prefs.getInt(NutritionCalculator.KEY_TUJUAN, NutritionCalculator.DEFAULT_TUJUAN),
                idx -> {
                    if (idx < 0)
                        return;
                    prefs.edit().putInt(NutritionCalculator.KEY_TUJUAN, idx).apply();
                    if (tvNilaiTujuan != null)
                        tvNilaiTujuan.setText(NutritionCalculator.TUJUAN_OPTIONS[idx]);
                    recalculate();
                }));

        // ── 3. APLIKASI ───────────────────────────────────────────────────────
        // Tema
        setupRow(R.id.layout_tema, () -> showSingleChoice("Tema Aplikasi", NutritionCalculator.TEMA_OPTIONS,
                prefs.getInt(NutritionCalculator.KEY_TEMA, 1), // default Gelap
                idx -> {
                    prefs.edit().putInt(NutritionCalculator.KEY_TEMA, idx).apply();
                    int nightMode = (idx == 1)
                            ? AppCompatDelegate.MODE_NIGHT_YES
                            : AppCompatDelegate.MODE_NIGHT_NO;
                    AppCompatDelegate.setDefaultNightMode(nightMode);
                    recreate();
                }));
    }

    // ── Refresh display values ────────────────────────────────────────────────

    private void refreshAllDisplayValues() {
        String nama = prefs.getString(NutritionCalculator.KEY_NAMA, "–");
        String email = prefs.getString(NutritionCalculator.KEY_EMAIL, "–");
        String tgl = prefs.getString(NutritionCalculator.KEY_TANGGAL_LAHIR, "–");
        int kelamin = prefs.getInt(NutritionCalculator.KEY_JENIS_KELAMIN, NutritionCalculator.DEFAULT_KELAMIN);
        float bb = prefs.getFloat(NutritionCalculator.KEY_BERAT, NutritionCalculator.DEFAULT_BERAT);
        float tb = prefs.getFloat(NutritionCalculator.KEY_TINGGI, NutritionCalculator.DEFAULT_TINGGI);
        int aktivitas = prefs.getInt(NutritionCalculator.KEY_AKTIVITAS, NutritionCalculator.DEFAULT_AKTIVITAS);
        int tujuan = prefs.getInt(NutritionCalculator.KEY_TUJUAN, NutritionCalculator.DEFAULT_TUJUAN);
        int tema = prefs.getInt(NutritionCalculator.KEY_TEMA, 1);

        setText(tvNilaiNama, nama);
        setText(tvNilaiEmail, email);
        setText(tvNilaiTglLahir, tgl.isEmpty() ? "–" : tgl);
        setText(tvNilaiKelamin, kelamin == -1 ? "–" : NutritionCalculator.KELAMIN_OPTIONS[kelamin]);
        setText(tvNilaiBB, bb <= 0f ? "–" : NutritionCalculator.formatDecimal(bb) + " kg");
        setText(tvNilaiTB, tb <= 0f ? "–" : NutritionCalculator.formatDecimal(tb) + " cm");
        setText(tvNilaiAktivitas, aktivitas == -1 ? "–" : NutritionCalculator.AKTIVITAS_SHORT_OPTIONS[aktivitas]);
        setText(tvNilaiTujuan, tujuan == -1 ? "–" : NutritionCalculator.TUJUAN_OPTIONS[tujuan]);
        setText(tvNilaiTema, NutritionCalculator.TEMA_OPTIONS[tema]);
    }

    private void setText(TextView tv, String value) {
        if (tv != null)
            tv.setText(value);
    }

    // Recalculate
    private void recalculate() {
        NutritionCalculator.recalculateAndSave(this);
    }

    // UI helper: DatePickerDialog
    private void showDatePicker() {
        String stored = prefs.getString(NutritionCalculator.KEY_TANGGAL_LAHIR, "");
        Calendar cal = Calendar.getInstance();
        if (!stored.isEmpty()) {
            try {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                java.util.Date d = sdf.parse(stored);
                if (d != null)
                    cal.setTime(d);
            } catch (Exception ignored) {
            }
        }

        DatePickerDialog picker = new DatePickerDialog(this,
                (view, year, month, day) -> {
                    String result = String.format(Locale.getDefault(), "%02d/%02d/%04d", day, month + 1, year);
                    prefs.edit().putString(NutritionCalculator.KEY_TANGGAL_LAHIR, result).apply();
                    if (tvNilaiTglLahir != null)
                        tvNilaiTglLahir.setText(result);
                    recalculate();
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH));

        picker.getDatePicker().setMaxDate(System.currentTimeMillis());
        picker.show();
    }

    // UI helper: SingleChoiceDialog
    private void showSingleChoice(String title, String[] options, int currentIndex,
            OnIndexSelected callback) {
        final int[] selected = { currentIndex };
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setSingleChoiceItems(options, currentIndex, (dialog, which) -> selected[0] = which)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    callback.onSelected(selected[0]);
                    dialog.dismiss();
                })
                .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                .show();
    }

    // UI helper: NumberInput

    private void showNumberInput(String title, String hint, String currentValue,
            OnValueSaved callback) {
        EditText editText = new EditText(this);
        editText.setHint(hint);
        editText.setText(currentValue);
        editText.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        editText.setSelectAllOnFocus(true);

        android.widget.FrameLayout container = new android.widget.FrameLayout(this);
        android.widget.FrameLayout.LayoutParams params = new android.widget.FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.leftMargin = dpToPx(20);
        params.rightMargin = dpToPx(20);
        params.topMargin = dpToPx(8);
        editText.setLayoutParams(params);
        container.addView(editText);

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(container)
                .setCancelable(true)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String input = editText.getText().toString().trim();
                    if (!input.isEmpty())
                        callback.onSaved(input);
                    dialog.dismiss();
                })
                .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                .show();
    }

    // UI helper: TextInput

    private void showTextInput(String title, String hint, String currentValue,
            OnValueSaved callback) {
        EditText editText = new EditText(this);
        editText.setHint(hint);
        editText.setText(currentValue);
        editText.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        editText.setSelectAllOnFocus(true);

        android.widget.FrameLayout container = new android.widget.FrameLayout(this);
        android.widget.FrameLayout.LayoutParams params = new android.widget.FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.leftMargin = dpToPx(20);
        params.rightMargin = dpToPx(20);
        params.topMargin = dpToPx(8);
        editText.setLayoutParams(params);
        container.addView(editText);

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(container)
                .setCancelable(true)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String input = editText.getText().toString().trim();
                    if (!input.isEmpty())
                        callback.onSaved(input);
                    dialog.dismiss();
                })
                .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                .show();
    }

    // ── Setup helper ──────────────────────────────────────────────────────────

    private void setupRow(int layoutId, Runnable action) {
        android.view.View row = findViewById(layoutId);
        if (row != null)
            row.setOnClickListener(v -> action.run());
    }

    private void setupTextInput(int layoutId, String title, String hint,
            String current, OnValueSaved callback) {
        setupRow(layoutId, () -> showTextInput(title, hint, current, callback));
    }

    private TextView findSecondaryText(int relativeLayoutId) {
        RelativeLayout layout = findViewById(relativeLayoutId);
        if (layout == null)
            return null;
        TextView found = null;
        for (int i = 0; i < layout.getChildCount(); i++) {
            android.view.View child = layout.getChildAt(i);
            if (child instanceof TextView) {
                if (found == null) {
                    found = (TextView) child;
                } else {
                    return (TextView) child;
                }
            }
        }
        return null;
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    // ── Interfaces ────────────────────────────────────────────────────────────

    interface OnValueSaved {
        void onSaved(String value);
    }

    interface OnIndexSelected {
        void onSelected(int index);
    }
}
