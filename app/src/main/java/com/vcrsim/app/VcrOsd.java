package com.vcrsim.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;

import java.util.Locale;

/** Reference-inspired VCR tracking, tape-status, and camcorder displays. */
final class VcrOsd {
    static final int OFF = -1;
    static final int TRACKING_DASHES = 0;
    static final int TRACKING_SLIDER = 1;
    static final int TAPE_STATUS = 2;
    static final int VIEWFINDER = 3;

    static final int WHITE = 0;
    static final int GREEN = 1;
    static final int AMBER = 2;

    static final int COUNTER_NEGATIVE = 0;
    static final int COUNTER_ELAPSED = 1;
    static final int COUNTER_DIGITS = 2;

    static final class Config {
        int style = TRACKING_DASHES;
        int color = WHITE;
        int font = 0;
        int channel = 11;
        int counterFormat = COUNTER_NEGATIVE;
        boolean showRemaining = true;
        boolean showTransport;
    }

    private static final int W = Renderer.W;
    private static final int H = Renderer.H;
    private final Typeface cameraFont;

    int[] pixels;
    int x, y, width, height;
    int[] iconPixels;
    int iconX, iconY, iconWidth, iconHeight;
    int[] transportPixels;
    int transportX, transportY, transportWidth, transportHeight;

    VcrOsd(Context ctx) {
        Typeface f;
        try {
            f = Typeface.createFromAsset(ctx.getAssets(), "tcfont.otf");
        } catch (Exception e) {
            f = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL);
        }
        cameraFont = f;
    }

    void render(Config cfg, double tracking, long countSeconds, long remainingSeconds, String transport,
                String timestamp, boolean blinkOn) {
        tracking = Math.max(0, Math.min(1, tracking));
        iconPixels = null;
        transportPixels = null;
        switch (cfg.style) {
            case TRACKING_SLIDER:
                renderTrackingSlider(cfg, tracking);
                break;
            case TAPE_STATUS:
                renderTapeStatus(cfg, countSeconds, remainingSeconds);
                break;
            case VIEWFINDER:
                renderViewfinder(cfg, transport, timestamp, blinkOn);
                break;
            default:
                renderTrackingDashes(cfg, tracking);
                break;
        }
        if (cfg.showTransport && cfg.style != VIEWFINDER)
            renderTransport(cfg, transport, blinkOn, cfg.style == TAPE_STATUS);
    }

    void renderFeedback(double tracking) {
        tracking = Math.max(0, Math.min(1, tracking));
        x = 98;
        y = 348;
        width = 548;
        height = 68;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint p = fontPaint(0, 25, WHITE);
        p.setTextScaleX(1.24f);
        drawOutlinedText(canvas, p, "TRACKING", 2, 42, palette(WHITE));
        drawTrackingDashes(canvas, tracking, 247, 542, 31, palette(WHITE));
        finish(bitmap);
    }

    private void renderTrackingDashes(Config cfg, double tracking) {
        x = 98;
        y = 348;
        width = 548;
        height = 68;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint p = fontPaint(cfg.font, 25, cfg.color);
        p.setTextScaleX(1.24f);
        drawOutlinedText(canvas, p, "TRACKING", 2, 42, palette(cfg.color));
        drawTrackingDashes(canvas, tracking, 247, 542, 31, palette(cfg.color));
        finish(bitmap);
        renderTapeIcon(cfg.color);
    }

    private void drawTrackingDashes(Canvas canvas, double tracking, float start, float end, float y, int color) {
        Paint p = new Paint();
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        for (int i = 0; i < 18; i++) {
            float dx = start + i * ((end - start) / 17f);
            canvas.drawRect(dx - 3, y, dx + 3, y + 3, p);
        }
        p.setTypeface(Typeface.create("monospace", Typeface.BOLD));
        p.setTextSize(19);
        float marker = start + (float) tracking * (end - start);
        p.setColor(0xFF101010);
        canvas.drawText("*", marker - p.measureText("*") / 2, y + 10, p);
        p.setColor(color);
        canvas.drawText("*", marker - p.measureText("*") / 2, y + 7, p);
    }

    private void renderTrackingSlider(Config cfg, double tracking) {
        x = 76;
        y = 408;
        width = 558;
        height = 58;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint p = fontPaint(cfg.font, 25, cfg.color);
        p.setTextScaleX(1.24f);
        drawOutlinedText(canvas, p, "TRACKING", 7, 47, palette(cfg.color));

        float left = 294, top = 18, right = 536, bottom = 43;
        p.clearShadowLayer();
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(4);
        p.setColor(0xFF090909);
        canvas.drawRect(left - 2, top - 2, right + 2, bottom + 2, p);
        p.setStrokeWidth(2.5f);
        p.setColor(palette(cfg.color));
        canvas.drawRect(left, top, right, bottom, p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFF262626);
        canvas.drawRect(left + 5, top + 6, right - 5, bottom - 6, p);
        float markerX = left + 7 + (float) tracking * (right - left - 14);
        p.setColor(palette(cfg.color));
        canvas.drawRect(markerX - 5, top + 5, markerX + 5, bottom - 5, p);
        finish(bitmap);
    }

    private void renderTapeStatus(Config cfg, long countSeconds, long remainingSeconds) {
        x = 0;
        y = 0;
        width = W;
        height = H;
        Bitmap bitmap = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(0xFF394A9B);
        Paint p = fontPaint(cfg.font, 37, cfg.color);
        int ink = palette(cfg.color);
        p.setColor(ink);
        canvas.drawText(String.format(Locale.US, "CH %02d", cfg.channel), 98, 87, p);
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
        if (cfg.showRemaining)
            canvas.drawText("REMAIN  " + formatRemain(remainingSeconds), 294, 380, p);
        canvas.drawText("COUNT  " + formatCount(countSeconds, cfg.counterFormat), 294, 418, p);
        finish(bitmap);
    }

    private void renderViewfinder(Config cfg, String transport, String timestamp, boolean blinkOn) {
        x = 0;
        y = 0;
        width = W;
        height = H;
        Bitmap bitmap = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        int ink = palette(cfg.color);
        p.setColor(ink);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.5f);
        // Focus brackets near frame center.
        float cx = W / 2f, cy = H / 2f;
        float l = 29, arm = 18;
        canvas.drawLine(cx - l, cy - l, cx - l + arm, cy - l, p);
        canvas.drawLine(cx - l, cy - l, cx - l, cy - l + arm, p);
        canvas.drawLine(cx + l, cy - l, cx + l - arm, cy - l, p);
        canvas.drawLine(cx + l, cy - l, cx + l, cy - l + arm, p);
        canvas.drawLine(cx - l, cy + l, cx - l + arm, cy + l, p);
        canvas.drawLine(cx - l, cy + l, cx - l, cy + l - arm, p);
        canvas.drawLine(cx + l, cy + l, cx + l - arm, cy + l, p);
        canvas.drawLine(cx + l, cy + l, cx + l, cy + l - arm, p);

        Paint text = fontPaint(cfg.font, 22, cfg.color);
        String state = transport == null ? "STOP" : transport;
        if ("REC".equals(state)) {
            if (blinkOn) {
                p.setStyle(Paint.Style.FILL);
                p.setColor(0xFFFF3030);
                canvas.drawCircle(30, 31, 8, p);
            }
            drawOutlinedText(canvas, text, "REC", 46, 39, ink);
        } else {
            String label;
            switch (state) {
                case "PLAY": label = "> PLAY"; break;
                case "PAUSE": label = "|| PAUSE"; break;
                case "REW": label = "<< REW"; break;
                case "FF": label = ">> FF"; break;
                case "STOP": label = "STBY"; break;
                default: label = state;
            }
            drawOutlinedText(canvas, text, label, 23, 39, ink);
        }
        drawBattery(canvas, 646, 24, ink);

        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.5f);
        p.setColor(ink);
        canvas.drawRect(30, 74, 224, 82, p);
        p.setStyle(Paint.Style.FILL);
        canvas.drawRect(34, 77, 152, 79, p);
        text.setTextSize(14);
        drawOutlinedText(canvas, text, "ZOOM  W  T", 30, 69, ink);
        text.setTextSize(19);
        String dt = timestamp == null ? "" : timestamp;
        drawOutlinedText(canvas, text, dt, 30, 452, ink);
        text.setTextSize(14);
        drawOutlinedText(canvas, text, "FOCUS", 574, 452, ink);
        finish(bitmap);
    }

    private void renderTransport(Config cfg, String transport, boolean blinkOn, boolean statusScreen) {
        if (transport == null || transport.isEmpty()) return;
        transportX = statusScreen ? 515 : 20;
        transportY = 22;
        transportWidth = 180;
        transportHeight = 42;
        Bitmap bitmap = Bitmap.createBitmap(transportWidth, transportHeight, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint p = fontPaint(cfg.font, 22, cfg.color);
        String label;
        switch (transport) {
            case "PLAY": label = "> PLAY"; break;
            case "REC": label = "REC"; break;
            case "PAUSE": label = "|| PAUSE"; break;
            case "STOP": label = "[] STOP"; break;
            case "REW": label = "<< REW"; break;
            case "FF": label = ">> FF"; break;
            default: label = transport;
        }
        int ink = "REC".equals(transport) ? 0xFFFF4A42 : palette(cfg.color);
        if ("REC".equals(transport)) {
            if (blinkOn) {
                p.setColor(0xFFFF3030);
                canvas.drawCircle(9, 18, 6, p);
            }
            drawOutlinedText(canvas, p, label, 22, 26, ink);
        } else {
            drawOutlinedText(canvas, p, label, 1, 26, ink);
        }
        transportPixels = new int[transportWidth * transportHeight];
        bitmap.getPixels(transportPixels, 0, transportWidth, 0, 0, transportWidth, transportHeight);
        bitmap.recycle();
    }

    private void renderTapeIcon(int color) {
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
        p.setColor(palette(color));
        canvas.drawRoundRect(new RectF(7, 4, 33, 63), 4, 4, p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFF1F282B);
        canvas.drawRoundRect(new RectF(11, 11, 29, 39), 2, 2, p);
        p.setColor(palette(color));
        canvas.drawRect(13, 15, 27, 17, p);
        canvas.drawRect(13, 21, 25, 23, p);
        canvas.drawCircle(15, 47, 3, p);
        canvas.drawCircle(25, 47, 3, p);
        iconPixels = new int[iconWidth * iconHeight];
        bitmap.getPixels(iconPixels, 0, iconWidth, 0, 0, iconWidth, iconHeight);
        bitmap.recycle();
    }

    private static void drawBattery(Canvas canvas, float x, float y, int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2);
        p.setColor(color);
        canvas.drawRoundRect(new RectF(x, y, x + 35, y + 55), 4, 4, p);
        canvas.drawRect(x + 11, y - 4, x + 24, y, p);
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 4; i++) canvas.drawRect(x + 6, y + 7 + i * 10, x + 29, y + 13 + i * 10, p);
    }

    private Paint fontPaint(int font, float size, int color) {
        Paint p = new Paint();
        p.setTypeface(typeface(font));
        p.setAntiAlias(false);
        p.setSubpixelText(false);
        p.setTextSize(size);
        p.setColor(palette(color));
        return p;
    }

    private static void drawOutlinedText(Canvas canvas, Paint p, String text, float x, float baseline, int color) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setStrokeWidth(3.5f);
        p.setColor(0xFF080808);
        canvas.drawText(text, x, baseline, p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        canvas.drawText(text, x, baseline, p);
    }

    private static String formatRemain(long seconds) {
        long mins = Math.max(0, seconds) / 60;
        return String.format(Locale.US, "%d:%02d", mins / 60, mins % 60);
    }

    private static String formatCount(long seconds, int format) {
        seconds = Math.max(0, seconds);
        if (format == COUNTER_DIGITS) return String.format(Locale.US, "%06d", seconds % 1_000_000);
        String value = String.format(Locale.US, "%d:%02d:%02d", seconds / 3600, (seconds / 60) % 60, seconds % 60);
        return format == COUNTER_NEGATIVE ? "-" + value : value;
    }

    private static int palette(int color) {
        if (color == GREEN) return 0xFFB8E8A0;
        if (color == AMBER) return 0xFFFFCF78;
        return 0xFFF1F1EA;
    }

    private Typeface typeface(int font) {
        if (font == 1) return Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL);
        if (font == 2) return cameraFont;
        return Typeface.create("sans-serif", Typeface.NORMAL);
    }

    private void finish(Bitmap bitmap) {
        pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
        bitmap.recycle();
    }
}
