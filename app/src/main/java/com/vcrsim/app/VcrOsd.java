package com.vcrsim.app;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;

import java.util.Locale;

/** Draws a compact, transparent VCR playback display for compositing into video frames. */
final class VcrOsd {
    private static final int WIDTH = 300;
    private static final int HEIGHT = 112;
    private static final int X = 18;
    private static final int Y = 18;

    int[] pixels;

    void render(String state, long elapsedSeconds) {
        Bitmap bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        paint.setColor(0xB8000000);
        canvas.drawRoundRect(new RectF(0, 0, WIDTH, HEIGHT), 8, 8, paint);

        paint.setTypeface(Typeface.create("monospace", Typeface.BOLD));
        paint.setTextSize(20);
        paint.setColor("REC".equals(state) ? 0xFFFF5757 : "PAUSE".equals(state) ? 0xFFFFD36A : 0xFFF0F0E8);
        canvas.drawText(state, 15, 27, paint);

        paint.setTextSize(13);
        paint.setColor(0xFF86D985);
        canvas.drawText("SP", WIDTH - 42, 26, paint);
        paint.setColor(0x66D8E0D4);
        canvas.drawLine(13, 36, WIDTH - 13, 36, paint);

        long seconds = Math.max(0, elapsedSeconds);
        long hours = seconds / 3600;
        long minutes = (seconds / 60) % 60;
        long remainder = seconds % 60;
        paint.setTextSize(22);
        paint.setColor(0xFF9CF18F);
        canvas.drawText(String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, remainder), 15, 63, paint);

        paint.setTextSize(10);
        paint.setColor(0xFFC6C9C0);
        canvas.drawText("TRACKING", 15, 91, paint);
        final int bars = 11;
        final float startX = 105;
        final float barW = 11;
        final float gap = 4;
        for (int i = 0; i < bars; i++) {
            boolean active = i >= 2 && i <= 8;
            paint.setColor(active ? 0xFF8DDA7D : 0xFF667064);
            canvas.drawRect(startX + i * (barW + gap), 81, startX + i * (barW + gap) + barW, 91, paint);
        }

        pixels = new int[WIDTH * HEIGHT];
        bitmap.getPixels(pixels, 0, WIDTH, 0, 0, WIDTH, HEIGHT);
        bitmap.recycle();
    }

    int x() { return X; }
    int y() { return Y; }
    int width() { return WIDTH; }
    int height() { return HEIGHT; }
}
