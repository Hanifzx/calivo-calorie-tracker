package com.hanif.calivo.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.hanif.calivo.model.DailyLog;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "calivo.db";
    private static final int DATABASE_VERSION = 2;

    // Table name
    public static final String TABLE_DAILY_LOG = "daily_log";

    // Columns
    public static final String COL_ID = "id";
    public static final String COL_FOOD_NAME = "food_name";
    public static final String COL_SERVING_DESC = "serving_desc";
    public static final String COL_CALORIES = "calories";
    public static final String COL_PROTEIN = "protein";
    public static final String COL_CARBS = "carbs";
    public static final String COL_FAT = "fat";
    public static final String COL_TIMESTAMP = "timestamp";

    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_DAILY_LOG + " ("
                    + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_FOOD_NAME + " TEXT NOT NULL, "
                    + COL_SERVING_DESC + " TEXT DEFAULT '1 porsi', "
                    + COL_CALORIES + " REAL NOT NULL, "
                    + COL_PROTEIN + " REAL NOT NULL, "
                    + COL_CARBS + " REAL NOT NULL, "
                    + COL_FAT + " REAL NOT NULL, "
                    + COL_TIMESTAMP + " INTEGER NOT NULL"
                    + ");";

    // Singleton instance
    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_DAILY_LOG + " ADD COLUMN " + COL_SERVING_DESC + " TEXT DEFAULT '1 porsi'");
        }
    }

    /**
     * Insert a new food log entry.
     */
    public long insertLog(DailyLog log) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FOOD_NAME, log.getFoodName());
        values.put(COL_SERVING_DESC, log.getServingDesc() != null ? log.getServingDesc() : "1 porsi");
        values.put(COL_CALORIES, log.getCalories());
        values.put(COL_PROTEIN, log.getProtein());
        values.put(COL_CARBS, log.getCarbs());
        values.put(COL_FAT, log.getFat());
        values.put(COL_TIMESTAMP, System.currentTimeMillis());
        long id = db.insert(TABLE_DAILY_LOG, null, values);
        return id;
    }

    /**
     * Get all logs for today (midnight to now).
     */
    public List<DailyLog> getTodayLogs() {
        List<DailyLog> logs = new ArrayList<>();
        // Calculate start of today midnight
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long startOfDay = calendar.getTimeInMillis();

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_DAILY_LOG,
                null,
                COL_TIMESTAMP + " >= ?",
                new String[]{String.valueOf(startOfDay)},
                null, null,
                COL_TIMESTAMP + " DESC"
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                DailyLog log = cursorToLog(cursor);
                logs.add(log);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return logs;
    }

    /**
     * Get ALL logs (for journal history).
     */
    public List<DailyLog> getAllLogs() {
        List<DailyLog> logs = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_DAILY_LOG,
                null, null, null, null, null,
                COL_TIMESTAMP + " DESC"
        );
        if (cursor != null && cursor.moveToFirst()) {
            do {
                logs.add(cursorToLog(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return logs;
    }

    /**
     * Delete a log entry by ID.
     */
    public int deleteLog(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_DAILY_LOG, COL_ID + " = ?", new String[]{String.valueOf(id)});
        return rows;
    }

    /**
     * Get today's summary totals.
     */
    public double[] getTodaySummary() {
        // Returns [totalCalories, totalProtein, totalCarbs, totalFat]
        double[] summary = new double[]{0, 0, 0, 0};
        List<DailyLog> todayLogs = getTodayLogs();
        for (DailyLog log : todayLogs) {
            summary[0] += log.getCalories();
            summary[1] += log.getProtein();
            summary[2] += log.getCarbs();
            summary[3] += log.getFat();
        }
        return summary;
    }

    private DailyLog cursorToLog(Cursor cursor) {
        DailyLog log = new DailyLog();
        log.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
        log.setFoodName(cursor.getString(cursor.getColumnIndexOrThrow(COL_FOOD_NAME)));
        int servingIndex = cursor.getColumnIndex(COL_SERVING_DESC);
        if (servingIndex != -1) {
            log.setServingDesc(cursor.getString(servingIndex));
        } else {
            log.setServingDesc("1 porsi");
        }
        log.setCalories(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_CALORIES)));
        log.setProtein(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PROTEIN)));
        log.setCarbs(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_CARBS)));
        log.setFat(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_FAT)));
        log.setTimestamp(cursor.getLong(cursor.getColumnIndexOrThrow(COL_TIMESTAMP)));
        return log;
    }
}
