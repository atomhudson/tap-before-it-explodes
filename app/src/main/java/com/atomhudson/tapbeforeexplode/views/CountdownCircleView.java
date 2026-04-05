package com.atomhudson.tapbeforeexplode.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.atomhudson.tapbeforeexplode.R;

/**
 * Custom view that draws an animated countdown arc around the bomb.
 * The arc sweeps from 360° down to 0° as time runs out.
 * Color transitions smoothly: green → orange → red based on remaining fraction.
 */
public class CountdownCircleView extends View {

    private Paint arcPaint;
    private Paint bgCirclePaint;
    private Paint glowPaint;
    private Paint dotPaint;
    private Paint dotGlowPaint;
    private RectF arcRect;
    private float progress = 1.0f; // 1.0 = full, 0.0 = empty
    private int colorSafe;
    private int colorWarning;
    private int colorDanger;

    public CountdownCircleView(Context context) {
        super(context);
        init();
    }

    public CountdownCircleView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CountdownCircleView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        colorSafe = ContextCompat.getColor(getContext(), R.color.timer_safe);
        colorWarning = ContextCompat.getColor(getContext(), R.color.timer_warning);
        colorDanger = ContextCompat.getColor(getContext(), R.color.timer_danger);

        arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeWidth(12f);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);
        arcPaint.setColor(colorSafe);

        glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setStrokeWidth(24f);
        glowPaint.setStrokeCap(Paint.Cap.ROUND);
        glowPaint.setColor(colorSafe);
        glowPaint.setAlpha(50);

        bgCirclePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgCirclePaint.setStyle(Paint.Style.STROKE);
        bgCirclePaint.setStrokeWidth(12f);
        bgCirclePaint.setColor(0x18FFFFFF);

        // Dot at arc tip
        dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dotPaint.setStyle(Paint.Style.FILL);
        dotPaint.setColor(colorSafe);

        dotGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dotGlowPaint.setStyle(Paint.Style.FILL);
        dotGlowPaint.setColor(colorSafe);
        dotGlowPaint.setAlpha(60);

        arcRect = new RectF();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float padding = 20f;
        arcRect.set(padding, padding, w - padding, h - padding);
    }

    /**
     * Smoothly interpolate between two colors.
     */
    private int blendColors(int from, int to, float ratio) {
        float inverseRatio = 1f - ratio;
        float a = Color.alpha(from) * inverseRatio + Color.alpha(to) * ratio;
        float r = Color.red(from) * inverseRatio + Color.red(to) * ratio;
        float g = Color.green(from) * inverseRatio + Color.green(to) * ratio;
        float b = Color.blue(from) * inverseRatio + Color.blue(to) * ratio;
        return Color.argb((int) a, (int) r, (int) g, (int) b);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // Background circle track
        canvas.drawArc(arcRect, 0, 360, false, bgCirclePaint);

        // Smooth color interpolation based on progress
        int currentColor;
        if (progress > 0.5f) {
            // Blend safe → warning as progress goes from 1.0 to 0.5
            float t = (1.0f - progress) / 0.5f; // 0 at full, 1 at half
            currentColor = blendColors(colorSafe, colorWarning, t);
        } else {
            // Blend warning → danger as progress goes from 0.5 to 0.0
            float t = (0.5f - progress) / 0.5f; // 0 at half, 1 at empty
            currentColor = blendColors(colorWarning, colorDanger, t);
        }

        arcPaint.setColor(currentColor);
        glowPaint.setColor(currentColor);
        glowPaint.setAlpha(50);
        dotPaint.setColor(currentColor);
        dotGlowPaint.setColor(currentColor);
        dotGlowPaint.setAlpha(60);

        float sweepAngle = 360f * progress;

        // Draw glow layer (wider, transparent)
        canvas.drawArc(arcRect, -90, sweepAngle, false, glowPaint);

        // Draw main arc
        canvas.drawArc(arcRect, -90, sweepAngle, false, arcPaint);

        // Draw dot/cap glow at the end of the arc
        if (progress > 0.01f && progress < 1.0f) {
            float endAngle = (float) Math.toRadians(-90 + sweepAngle);
            float cx = arcRect.centerX() + (arcRect.width() / 2f) * (float) Math.cos(endAngle);
            float cy = arcRect.centerY() + (arcRect.height() / 2f) * (float) Math.sin(endAngle);

            // Outer glow dot
            canvas.drawCircle(cx, cy, 10f, dotGlowPaint);
            // Inner bright dot
            canvas.drawCircle(cx, cy, 6f, dotPaint);
        }
    }

    /**
     * Set the countdown progress.
     * @param progress value from 0.0 (empty) to 1.0 (full)
     */
    public void setProgress(float progress) {
        this.progress = Math.max(0f, Math.min(1f, progress));
        invalidate();
    }

    public float getProgress() {
        return progress;
    }
}
