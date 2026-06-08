package com.hanif.calivo.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.util.AttributeSet;
import android.view.View;

/**
 * Custom circular progress view for calories.
 * Dark: lime (#ADF800) on dark gray (#333333) track.
 * Light: same lime on light gray track.
 */
public class CircularProgressView extends View {

    private Paint trackPaint;
    private Paint progressPaint;
    private Paint textPaint;
    private Paint labelPaint;

    private float progress = 0f; // 0.0 to 1.0
    private String centerText = "0";
    private String labelText = "Kcal Tersisa";
    private String subLabelText = "DARI 2000 HARIAN";

    private static final int TRACK_COLOR = 0xFF333333;
    private static final int PROGRESS_COLOR = 0xFFADF800;
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final int LABEL_COLOR = 0xFFC1CAAD;
    private static final int SUBLABEL_COLOR = 0x99C1CAAD;

    private RectF arcRect = new RectF();

    public CircularProgressView(Context context) {
        super(context);
        init();
    }

    public CircularProgressView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CircularProgressView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setColor(TRACK_COLOR);
        trackPaint.setStrokeCap(Paint.Cap.ROUND);

        progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setColor(PROGRESS_COLOR);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(TEXT_COLOR);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);

        labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelPaint.setColor(LABEL_COLOR);
        labelPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setProgress(float progress) {
        this.progress = Math.max(0f, Math.min(1f, progress));
        invalidate();
    }

    public void setCenterText(String text) {
        this.centerText = text;
        invalidate();
    }

    public void setLabelText(String label) {
        this.labelText = label;
        invalidate();
    }

    public void setSubLabelText(String subLabel) {
        this.subLabelText = subLabel;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int w = getWidth();
        int h = getHeight();
        int size = Math.min(w, h);
        float strokeWidth = size * 0.08f;
        float padding = strokeWidth / 2f + size * 0.02f;
        float cx = w / 2f;
        float cy = h / 2f;
        float radius = size / 2f - padding;

        trackPaint.setStrokeWidth(strokeWidth);
        progressPaint.setStrokeWidth(strokeWidth);

        // Draw track
        arcRect.set(cx - radius, cy - radius, cx + radius, cy + radius);
        canvas.drawCircle(cx, cy, radius, trackPaint);

        // Draw progress arc (start from -90 degrees = top)
        float sweepAngle = 360f * progress;
        canvas.drawArc(arcRect, -90f, sweepAngle, false, progressPaint);

        // Draw center number
        float textSize = size * 0.20f;
        textPaint.setTextSize(textSize);
        canvas.drawText(centerText, cx, cy - (textSize * 0.1f), textPaint);

        // Draw label
        float labelSize = size * 0.075f;
        labelPaint.setTextSize(labelSize);
        labelPaint.setColor(LABEL_COLOR);
        canvas.drawText(labelText, cx, cy + labelSize * 1.3f, labelPaint);

        // Draw sub label
        float subLabelSize = size * 0.055f;
        labelPaint.setTextSize(subLabelSize);
        labelPaint.setColor(SUBLABEL_COLOR);
        canvas.drawText(subLabelText, cx, cy + labelSize * 1.3f + subLabelSize * 1.5f, labelPaint);
    }
}
