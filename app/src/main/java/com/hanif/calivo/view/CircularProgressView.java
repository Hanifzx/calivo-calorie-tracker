package com.hanif.calivo.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.util.AttributeSet;
import android.view.View;

public class CircularProgressView extends View {

    private Paint trackPaint;
    private Paint progressPaint;
    private Paint textPaint;
    private Paint labelPaint;
    private Paint subLabelPaint;

    private float progress = 0f;
    private String centerText = "0";
    private String labelText = "Kcal Tersisa";
    private String subLabelText = "DARI 2000 HARIAN";

    private int trackColor;
    private int progressColor;
    private int textColor;
    private int labelColor;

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

    private int getThemeColor(String attrName) {
        int attrResId = getResources().getIdentifier(attrName, "attr", getContext().getPackageName());
        if (attrResId == 0)
            return 0xFF000000;
        android.util.TypedValue typedValue = new android.util.TypedValue();
        getContext().getTheme().resolveAttribute(attrResId, typedValue, true);
        return typedValue.data;
    }

    private void init() {
        trackColor = getThemeColor("colorSurfaceVariant");
        progressColor = getThemeColor("colorPrimary");
        textColor = getThemeColor("colorOnSurface");
        labelColor = getThemeColor("colorOnSurfaceVariant");

        trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setColor(trackColor);
        trackPaint.setStrokeCap(Paint.Cap.ROUND);

        progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setColor(progressColor);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(textColor);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);

        labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelPaint.setColor(labelColor);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setFakeBoldText(true);

        subLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        subLabelPaint.setColor(labelColor);
        subLabelPaint.setTextAlign(Paint.Align.CENTER);
        subLabelPaint.setFakeBoldText(false);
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

        // Draw progress arc
        float sweepAngle = 360f * progress;
        canvas.drawArc(arcRect, -90f, sweepAngle, false, progressPaint);

        // Draw center number
        float textSize = size * 0.20f;
        textPaint.setTextSize(textSize);
        canvas.drawText(centerText, cx, cy - (textSize * 0.1f), textPaint);

        // Draw label
        float labelSize = size * 0.075f;
        labelPaint.setTextSize(labelSize);
        labelPaint.setColor(labelColor);
        canvas.drawText(labelText, cx, cy + labelSize * 1.3f, labelPaint);

        // Draw sub label
        float subLabelSize = size * 0.055f;
        subLabelPaint.setTextSize(subLabelSize);
        subLabelPaint.setColor(textColor);
        canvas.drawText(subLabelText, cx, cy + labelSize * 1.3f + subLabelSize * 1.5f, subLabelPaint);
    }
}
