package com.example.widget;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;

/** Draws the Samsung Lock Screen verse bitmap at the widget's real size, so it is never rescaled. */
public final class BriefVerseRenderer {
    private static final float DEFAULT_W = 128f, DEFAULT_H = 57f;

    public static Bitmap render(Context context, AppWidgetManager manager, int widgetId,
                                String verse, String reference, Typeface typeface) {
        Bundle options = manager.getAppWidgetOptions(widgetId);
        // Portrait size is min width x max height.
        float w = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
        float h = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
        // Some hosts report nothing or home-grid values: fall back to the Lock Screen 2x1 pill.
        if (w < 80 || w > 400 || h < 36 || h > 160 || w / h < 1.4f || w / h > 3.6f) {
            w = DEFAULT_W;
            h = DEFAULT_H;
        }
        final float d = context.getResources().getDisplayMetrics().density;
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG | Paint.LINEAR_TEXT_FLAG);
        paint.setTypeface(typeface);
        VerseFit.Result r = VerseFit.fit(verse, reference, w, h, (s, size) -> {
            paint.setTextSize(size * d);
            return paint.measureText(s) / d;
        });

        Bitmap bitmap = Bitmap.createBitmap(Math.round(w * d), Math.round(h * d), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        paint.setColor(0xFFFFFFFF);
        paint.setTextSize(r.bodySize * d);
        for (int i = 0; i < r.lines.size(); i++) {
            canvas.drawText(r.lines.get(i), r.x * d, r.baseline(i) * d, paint);
        }
        paint.setColor(0xE6FFFFFF);
        paint.setTextSize(r.refSize * d);
        canvas.drawText(reference, r.refX * d, r.refBaseline * d, paint);
        return bitmap;
    }
}
