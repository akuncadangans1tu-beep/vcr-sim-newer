package com.vcrsim.app;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;

import java.util.Locale;

/** Reference-inspired VCR tracking and tape-status displays. */
final class VcrOsd {
    static final int OFF = -1;
    static final int TRACKING_DASHES = 0;
    static final int TRACKING_SLIDER = 1;
    static final int TAPE_STATUS = 2;

    private static final int W = Renderer.W;
    private static final int H = Renderer.H;

    int[] pixels;
    int x, y, width, height;
    int[] iconPixels;
    int iconX, iconY, iconWidth, iconHeight;

    void render(int style, double tracking, long countSeconds, long remainingSeconds) {
        tracking = Math.max(0, Math.min(1, tracking));
        iconPixels = null;
        if (style == TAPE_STATUS) {
            renderTapeStatus(countSeconds, remainingSeconds);
        } else if (style == TRACKING_SLIDER) {
            renderTrackingSlider(tracking);
        } else {
            renderTrackingDashes(tracking);
        }
    }

    private void renderTrackingDashes(double tracking) {
        x = 98;
        y = 348;
        width = 548;
        height = 68;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint p = outlinedPaint(25);
        p.setTextScaleX(1.24f);
        drawOutlinedText(canvas, p, "TRACKING", 2, 42);

        final float start = 247;
        final float end = 542;
        p.clearShadowLayer();
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFFE6E8E4);
        for (int i = 0; i < 18; i++) {
            float dx = start + i * ((end - start) / 17f);
            canvas.drawRect(dx - 3, 31, dx + 3, 34, p);
        }
        p.setTypeface(Typeface.create("monospace", Typeface.BOLD));
        p.setTextSize(19);
        p.setColor(0xFF101010);
        float marker = start + (float) tracking * (end - start);
        canvas.drawText("*", marker - p.measureText("*") / 2, 41, p);
        p.setColor(0xFFF4F4F0);
        canvas.drawText("*", marker - p.measureText("*") / 2, 38, p);
        finish(bitmap);
        renderTapeIcon();
    }

    private void renderTrackingSlider(double tracking) {
        x = 76;
        y = 408;
        width = 558;
        height = 58;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint p = outlinedPaint(25);
        p.setTextScaleX(1.24f);
        drawOutlinedText(canvas, p, "TRACKING", 7, 47);

        float left = 294, top = 18, right = 536, bottom = 43;
        p.clearShadowLayer();
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(4);
        p.setColor(0xFF090909);
        canvas.drawRect(left - 2, top - 2, right + 2, bottom + 2, p);
        p.setStrokeWidth(2.5f);
        p.setColor(0xFFE5E6E2);
        canvas.drawRect(left, top, right, bottom, p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFF262626);
        canvas.drawRect(left + 5, top + 6, right - 5, bottom - 6, p);
        float markerX = left + 7 + (float) tracking * (right - left - 14);
        p.setColor(0xFFF1F1ED);
        canvas.drawRect(markerX - 5, top + 5, markerX + 5, bottom - 5, p);
        finish(bitmap);
    }

    private void renderTapeStatus(long countSeconds, long remainingSeconds) {
        x = 0;
        y = 0;
        width = W;
        height = H;
        Bitmap bitmap = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(0xFF394A9B);
        Paint p = new Paint();
        p.setTypeface(Typeface.create("monospace", Typeface.NORMAL));
        p.setAntiAlias(false);
        p.setSubpixelText(false);
        p.setColor(0xFFE9E9E2);
        p.setTextSize(37);

        canvas.drawText("CH 11", 98, 87, p);
        canvas.drawText("B", 94, 299, p);
        canvas.drawText("E", 618, 299, p);

        float start = 143, end = 596, baseline = 290;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(3);
        for (float dx = start; dx < end; dx += 22) canvas.drawLine(dx, baseline, dx + 12, baseline, p);
        p.setStyle(Paint.Style.FILL);
        for (int i = 1; i <= 3; i++) {
            float dx = start + (end - start) * i / 4f;
            canvas.drawText("+", dx - p.measureText("+") / 2, baseline + 9, p);
        }
        p.setTextSize(34);
        canvas.drawText("REMAIN  " + formatRemain(remainingSeconds), 294, 380, p);
        canvas.drawText("COUNT  -" + formatCount(countSeconds), 294, 418, p);
        finish(bitmap);
    }

    private void renderTapeIcon() {
        iconX = 630;
        iconY = 27;
        iconWidth = 40;
        iconHeight = 68;
        Bitmap bitmap = Bitmap.createBitmap(iconWidth, iconHeight, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.5f);
        p.setColor(0xFF111111);
        canvas.drawRoundRect(new RectF(5, 2, 35, 65), 5, 5, p);
        p.setColor(0xFFE8EBE8);
        canvas.drawRoundRect(new RectF(7, 4, 33, 63), 4, 4, p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFF1F282B);
        canvas.drawRoundRect(new RectF(11, 11, 29, 39), 2, 2, p);
        p.setColor(0xFFB9C5C3);
        canvas.drawRect(13, 15, 27, 17, p);
        canvas.drawRect(13, 21, 25, 23, p);
        canvas.drawCircle(15, 47, 3, p);
        canvas.drawCircle(25, 47, 3, p);
        iconPixels = new int[iconWidth * iconHeight];
        bitmap.getPixels(iconPixels, 0, iconWidth, 0, 0, iconWidth, iconHeight);
        bitmap.recycle();
    }

    private static Paint outlinedPaint(float size) {
        Paint p = new Paint();
        p.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        p.setAntiAlias(false);
        p.setSubpixelText(false);
        p.setTextSize(size);
        return p;
    }

    private static void drawOutlinedText(Canvas canvas, Paint p, String text, float x, float baseline) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setStrokeWidth(4);
        p.setColor(0xFF080808);
        canvas.drawText(text, x, baseline, p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFFEAEAE5);
        canvas.drawText(text, x, baseline, p);
    }

    private static String formatRemain(long seconds) {
        long mins = Math.max(0, seconds) / 60;
        return String.format(Locale.US, "%d:%02d", mins / 60, mins % 60);
    }

    private static String formatCount(long seconds) {
        seconds = Math.max(0, seconds);
        return String.format(Locale.US, "%d:%02d:%02d", seconds / 3600, (seconds / 60) % 60, seconds % 60);
    }

    private void finish(Bitmap bitmap) {
        pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
        bitmap.recycle();
    }
}
