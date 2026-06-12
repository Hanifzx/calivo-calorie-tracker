package com.hanif.calivo.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import com.hanif.calivo.R;

/**
 * Custom donut / ring chart for the Detail screen.
 * Segments: Protein (lime), Carbs (blue), Fat (purple)
 */
public class DonutChartView extends View {

    private Paint proteinPaint;
    private Paint carbsPaint;
    private Paint fatPaint;
    private Paint holePaint;
    private Paint textPaint;
    private Paint labelPaint;

    private float proteinDeg = 120f;
    private float carbsDeg = 120f;
    private float fatDeg = 120f;

    private String centerText = "0";
    private String centerLabel = "Kal";

    private static final int PROTEIN_COLOR = 0xFFB2FF05;
    private static final int CARBS_COLOR = 0xFF38BDF8;
    private static final int FAT_COLOR = 0xFFE072FF;
    private static final int HOLE_COLOR = 0xFF222222;

    private RectF arcRect = new RectF();

    public DonutChartView(Context context) {
        super(context);
        init(context);
    }

    public DonutChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public DonutChartView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        proteinPaint = makePaint(androidx.core.content.ContextCompat.getColor(context, R.color.protein_color));
        carbsPaint = makePaint(androidx.core.content.ContextCompat.getColor(context, R.color.karbo_color));
        fatPaint = makePaint(androidx.core.content.ContextCompat.getColor(context, R.color.fat_color));

        holePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        holePaint.setColor(androidx.core.content.ContextCompat.getColor(context, R.color.surface));
        holePaint.setStyle(Paint.Style.FILL);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(androidx.core.content.ContextCompat.getColor(context, R.color.text_primary));
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);

        labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelPaint.setColor(androidx.core.content.ContextCompat.getColor(context, R.color.text_secondary));
        labelPaint.setTextAlign(Paint.Align.CENTER);
    }

    private Paint makePaint(int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setStyle(Paint.Style.FILL);
        return p;
    }

    /**
     * Set macro values in grams. Will auto-calculate segment degrees.
     */
    public void setMacros(double protein, double carbs, double fat, double totalCalories) {
        double total = protein + carbs + fat;
        if (total <= 0) {
            proteinDeg = 120f;
            carbsDeg = 120f;
            fatDeg = 120f;
        } else {
            proteinDeg = (float) (protein / total * 360f);
            carbsDeg = (float) (carbs / total * 360f);
            fatDeg = 360f - proteinDeg - carbsDeg;
        }
        centerText = String.valueOf((int) totalCalories);
        invalidate();
    }

    public void setCenterText(String text, String label) {
        this.centerText = text;
        this.centerLabel = label;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        float size = Math.min(w, h);
        float cx = w / 2f;
        float cy = h / 2f;
        float outerR = size / 2f;
        float holeR = outerR * 0.70f;

        arcRect.set(cx - outerR, cy - outerR, cx + outerR, cy + outerR);

        // Draw segments
        float startAngle = 0f;
        canvas.drawArc(arcRect, startAngle, proteinDeg, true, proteinPaint);
        startAngle += proteinDeg;
        canvas.drawArc(arcRect, startAngle, carbsDeg, true, carbsPaint);
        startAngle += carbsDeg;
        canvas.drawArc(arcRect, startAngle, fatDeg, true, fatPaint);

        // Draw hole
        canvas.drawCircle(cx, cy, holeR, holePaint);

        // Draw center text
        float textSize = holeR * 0.42f;
        textPaint.setTextSize(textSize);
        canvas.drawText(centerText, cx, cy + textSize * 0.15f, textPaint);

        float labelSize = holeR * 0.25f;
        labelPaint.setTextSize(labelSize);
        canvas.drawText(centerLabel, cx, cy + textSize * 0.15f + labelSize * 1.2f, labelPaint);
    }
}
