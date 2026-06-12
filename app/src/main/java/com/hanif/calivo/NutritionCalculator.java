package com.hanif.calivo;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Macro Distribution: 30% Protein, 40% Karbo, 30% Lemak
 */
public class NutritionCalculator {

    // ── SharedPreferences name & keys ─────────────────────────────────────────
    public static final String PREFS_NAME = "calivo_prefs";

    public static final String KEY_BERAT = "user_berat";
    public static final String KEY_TINGGI = "user_tinggi";
    public static final String KEY_TANGGAL_LAHIR = "user_tanggal_lahir";
    public static final String KEY_JENIS_KELAMIN = "user_jenis_kelamin";
    public static final String KEY_AKTIVITAS = "user_aktivitas";
    public static final String KEY_TUJUAN = "user_tujuan";
    public static final String KEY_NAMA = "user_nama";
    public static final String KEY_EMAIL = "user_email";
    public static final String KEY_TEMA = "user_tema";

    // Computed/cached keys
    public static final String KEY_TARGET_KCAL = "calc_target_kcal";
    public static final String KEY_TARGET_PROTEIN = "calc_target_protein";
    public static final String KEY_TARGET_KARBO = "calc_target_karbo";
    public static final String KEY_TARGET_LEMAK = "calc_target_lemak";
    public static final String KEY_BMI = "calc_bmi";
    public static final String KEY_BMR = "calc_bmr";
    public static final String KEY_TDEE = "calc_tdee";

    // ── Default values ─────────────────
    public static final float DEFAULT_BERAT = 0f;
    public static final float DEFAULT_TINGGI = 0f;
    public static final int DEFAULT_USIA = 0;
    public static final int DEFAULT_AKTIVITAS = -1;
    public static final int DEFAULT_TUJUAN = -1;
    public static final int DEFAULT_KELAMIN = -1;

    // Default targets
    public static final int DEFAULT_TARGET_KCAL = 0;
    public static final int DEFAULT_TARGET_PROTEIN = 0;
    public static final int DEFAULT_TARGET_KARBO = 0;
    public static final int DEFAULT_TARGET_LEMAK = 0;

    // Activity Multiplier
    private static final float[] ACTIVITY_MULTIPLIER = {
            1.2f, // 0 - Jarang gerak (Kantoran)
            1.375f, // 1 - Ringan (1-3x seminggu)
            1.55f, // 2 - Sedang (3-5x seminggu)
            1.725f, // 3 - Berat (6-7x seminggu)
            1.9f // 4 - Sangat Berat (Fisik)
    };

    public static final String[] AKTIVITAS_OPTIONS = {
            "Jarang gerak (Kantoran)",
            "Ringan (1-3x seminggu)",
            "Sedang (3-5x seminggu)",
            "Berat (6-7x seminggu)",
            "Sangat Berat (Fisik)"
    };

    public static final String[] AKTIVITAS_SHORT_OPTIONS = {
            "Jarang",
            "Ringan",
            "Sedang",
            "Berat",
            "Sangat Berat"
    };

    public static final String[] TUJUAN_OPTIONS = {
            "Jaga Berat Badan",
            "Kurangi Berat Badan",
            "Tambah Berat Badan"
    };

    public static final String[] KELAMIN_OPTIONS = {
            "Laki-laki",
            "Perempuan"
    };

    public static final String[] TEMA_OPTIONS = {
            "Terang",
            "Gelap"
    };

    // ── Main calculation method ───────────────────────────────────────────────
    public static void recalculateAndSave(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        float berat = prefs.getFloat(KEY_BERAT, DEFAULT_BERAT);
        float tinggi = prefs.getFloat(KEY_TINGGI, DEFAULT_TINGGI);
        int kelamin = prefs.getInt(KEY_JENIS_KELAMIN, DEFAULT_KELAMIN);
        int aktivitas = prefs.getInt(KEY_AKTIVITAS, DEFAULT_AKTIVITAS);
        int tujuan = prefs.getInt(KEY_TUJUAN, DEFAULT_TUJUAN);
        String tglLahir = prefs.getString(KEY_TANGGAL_LAHIR, "");

        int usia = hitungUsia(tglLahir);

        // Hitung BMI
        float bmi = hitungBmi(berat, tinggi);

        // Hitung BMR
        int bmr = hitungBmr(berat, tinggi, usia, kelamin);

        // Hitung TDEE
        int tdee = hitungTdee(bmr, aktivitas);

        // Hitung Target Kalori Final
        int targetKcal = hitungTargetKalori(tdee, tujuan);

        // Hitung Macro
        int targetProtein = (int) ((targetKcal * 0.30) / 4.0);
        int targetKarbo = (int) ((targetKcal * 0.40) / 4.0);
        int targetLemak = (int) ((targetKcal * 0.30) / 9.0);

        prefs.edit()
                .putFloat(KEY_BMI, bmi)
                .putInt(KEY_BMR, bmr)
                .putInt(KEY_TDEE, tdee)
                .putInt(KEY_TARGET_KCAL, targetKcal)
                .putInt(KEY_TARGET_PROTEIN, targetProtein)
                .putInt(KEY_TARGET_KARBO, targetKarbo)
                .putInt(KEY_TARGET_LEMAK, targetLemak)
                .apply();
    }

    // Individual Calculators
    public static int hitungUsia(String tanggalLahirStr) {
        if (tanggalLahirStr == null || tanggalLahirStr.isEmpty())
            return DEFAULT_USIA;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date lahir = sdf.parse(tanggalLahirStr);
            if (lahir == null)
                return DEFAULT_USIA;
            Calendar now = Calendar.getInstance();
            Calendar born = Calendar.getInstance();
            born.setTime(lahir);
            int usia = now.get(Calendar.YEAR) - born.get(Calendar.YEAR);
            if (now.get(Calendar.DAY_OF_YEAR) < born.get(Calendar.DAY_OF_YEAR))
                usia--;
            return Math.max(1, usia);
        } catch (ParseException e) {
            return DEFAULT_USIA;
        }
    }

    // BMI
    public static float hitungBmi(float beratKg, float tinggiCm) {
        if (tinggiCm <= 0)
            return 0f;
        float tinggiM = tinggiCm / 100f;
        return beratKg / (tinggiM * tinggiM);
    }

    public static String getBmiCategory(float bmi) {
        if (bmi <= 0f)
            return "";
        if (bmi <= 18.49f)
            return "BB Kurang";
        if (bmi <= 24.9f)
            return "BB Normal";
        if (bmi <= 27f)
            return "BB Berlebih";
        return "Obesitas";
    }

    // BMR
    public static int hitungBmr(float beratKg, float tinggiCm, int usia, int kelamin) {
        if (beratKg <= 0 || tinggiCm <= 0 || usia <= 0 || kelamin == -1)
            return 0;

        double bmrBase = (10.0 * beratKg) + (6.25 * tinggiCm) - (5.0 * usia);
        if (kelamin == 0) {
            // Laki-laki: +5
            return (int) (bmrBase + 5);
        } else {
            // Perempuan: -161
            return (int) (bmrBase - 161);
        }
    }

    /** TDEE = BMR × Activity Multiplier */
    public static int hitungTdee(int bmr, int aktivitasIndex) {
        if (bmr == 0 || aktivitasIndex < 0 || aktivitasIndex >= ACTIVITY_MULTIPLIER.length)
            return 0;
        return (int) (bmr * ACTIVITY_MULTIPLIER[aktivitasIndex]);
    }

    /**
     * Target Kalori berdasarkan tujuan.
     * 0=Jaga: TDEE, 1=Kurangi: TDEE-400, 2=Tambah: TDEE+400
     */
    public static int hitungTargetKalori(int tdee, int tujuanIndex) {
        if (tdee == 0 || tujuanIndex == -1)
            return 0;

        switch (tujuanIndex) {
            case 1:
                return Math.max(1200, tdee - 400);
            case 2:
                return tdee + 400;
            default:
                return tdee;
        }
    }

    // Getters

    public static int getTargetKcal(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_TARGET_KCAL, DEFAULT_TARGET_KCAL);
    }

    public static int getTargetProtein(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_TARGET_PROTEIN, DEFAULT_TARGET_PROTEIN);
    }

    public static int getTargetKarbo(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_TARGET_KARBO, DEFAULT_TARGET_KARBO);
    }

    public static int getTargetLemak(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_TARGET_LEMAK, DEFAULT_TARGET_LEMAK);
    }

    public static float getBmi(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getFloat(KEY_BMI, 0f);
    }

    public static float getBerat(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getFloat(KEY_BERAT, DEFAULT_BERAT);
    }

    public static float getTinggi(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getFloat(KEY_TINGGI, DEFAULT_TINGGI);
    }

    public static String getNama(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_NAMA, "Pengguna");
    }

    public static String getEmail(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_EMAIL, "-");
    }

    public static String formatDecimal(float value) {
        if (value == (int) value)
            return String.valueOf((int) value);
        return String.format(Locale.getDefault(), "%.1f", value);
    }
}
