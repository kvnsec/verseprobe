package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.ColorUtils
import com.example.MainActivity
import com.example.R
import com.example.data.DailyVersePreferences
import com.example.data.VerseEntity
import com.example.data.WidgetThemePreset
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object WidgetUpdater {

    fun updateAllVerseWidgetsFull(
        context: Context,
        verse: VerseEntity,
        prefs: DailyVersePreferences,
    ) {
        WidgetVerseCache.save(context, verse, prefs)
        val manager = AppWidgetManager.getInstance(context)
        val lockIds = manager.getAppWidgetIds(ComponentName(context, VerseLockWidgetProvider::class.java))
        for (id in lockIds) {
            manager.updateAppWidget(id, buildLockWidgetViews(context, verse.text, verse.reference, prefs))
        }
        val briefIds = manager.getAppWidgetIds(ComponentName(context, VerseBriefWidgetProvider::class.java))
        for (id in briefIds) {
            manager.updateAppWidget(id, buildBriefWidgetViews(context, id, verse.text, verse.reference, prefs))
        }
        val homeIds = manager.getAppWidgetIds(ComponentName(context, VerseHomeWidgetProvider::class.java))
        for (id in homeIds) {
            manager.updateAppWidget(id, buildHomeWidgetViews(context, verse.text, verse.reference, prefs))
        }
    }

    /**
     * Updates ONLY the verse text and reference section on active widgets using
     * partiallyUpdateAppWidget, leaving the theme, layout, background, and click intent untouched.
     */
    fun updateVerseOnlyOnAllWidgets(
        context: Context,
        verse: VerseEntity,
        prefs: DailyVersePreferences,
    ) {
        WidgetVerseCache.save(context, verse, prefs)
        val manager = AppWidgetManager.getInstance(context)
        val palette = resolveThemeColors(prefs)
        val textBitmap = renderFittedVerseBitmap(
            context = context,
            verseText = verse.text,
            reference = verse.reference,
            textColor = palette.textColor,
            refColor = palette.mutedTextColor,
        )

        val lockIds = manager.getAppWidgetIds(ComponentName(context, VerseLockWidgetProvider::class.java))
        for (id in lockIds) {
            val partial = RemoteViews(context.packageName, R.layout.widget_verse_lock).apply {
                setViewVisibility(R.id.widget_lock_fallback_text, View.GONE)
                setViewVisibility(R.id.widget_lock_text_img, View.VISIBLE)
                setImageViewBitmap(R.id.widget_lock_text_img, textBitmap)
            }
            manager.partiallyUpdateAppWidget(id, partial)
        }

        val briefIds = manager.getAppWidgetIds(ComponentName(context, VerseBriefWidgetProvider::class.java))
        for (id in briefIds) {
            // Full update: the bitmap is sized per widget.
            manager.updateAppWidget(id, buildBriefWidgetViews(context, id, verse.text, verse.reference, prefs))
        }

        val homeIds = manager.getAppWidgetIds(ComponentName(context, VerseHomeWidgetProvider::class.java))
        val dateStr = formatDateLine()
        for (id in homeIds) {
            val partial = RemoteViews(context.packageName, R.layout.widget_verse_home).apply {
                setTextViewText(R.id.home_widget_verse_text, "\u201C${verse.text}\u201D")
                setTextViewText(R.id.home_widget_verse_ref, verse.reference)
                setTextViewText(R.id.home_widget_date, dateStr)
                setViewVisibility(R.id.home_widget_date, if (prefs.showDate) View.VISIBLE else View.GONE)
            }
            manager.partiallyUpdateAppWidget(id, partial)
        }
    }

    fun buildLockWidgetViews(
        context: Context,
        verseText: String,
        reference: String,
        prefs: DailyVersePreferences,
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_verse_lock)
        val palette = resolveThemeColors(prefs)

        val bgBitmap = renderRoundedCardBitmap(
            width = 240,
            height = 112,
            radius = 28f,
            startColor = palette.bgStart,
            endColor = palette.bgEnd,
            borderColor = palette.borderColor,
            strokeWidth = 1.5f,
        )
        views.setImageViewBitmap(R.id.widget_lock_bg, bgBitmap)

        val textBitmap = renderFittedVerseBitmap(
            context = context,
            verseText = verseText,
            reference = reference,
            textColor = palette.textColor,
            refColor = palette.mutedTextColor,
        )
        views.setViewVisibility(R.id.widget_lock_fallback_text, View.GONE)
        views.setViewVisibility(R.id.widget_lock_text_img, View.VISIBLE)
        views.setImageViewBitmap(R.id.widget_lock_text_img, textBitmap)

        // Tapping the 2x1 Bible Verse widget opens the Daily Verse app
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            31601,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        views.setOnClickPendingIntent(R.id.widget_lock_root, pi)
        return views
    }

    /** Monotone Lock Screen verse: no themed card, One UI supplies the backdrop. */
    fun buildBriefWidgetViews(
        context: Context,
        appWidgetId: Int,
        verseText: String,
        reference: String,
        prefs: DailyVersePreferences,
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_verse_brief)
        views.setViewVisibility(R.id.widget_lock_fallback_text, View.GONE)
        views.setViewVisibility(R.id.widget_lock_text_img, View.VISIBLE)
        val typeface = runCatching {
            ResourcesCompat.getFont(context, R.font.inter)
        }.getOrNull() ?: Typeface.SANS_SERIF
        val bitmap = BriefVerseRenderer.render(
            context,
            AppWidgetManager.getInstance(context),
            appWidgetId,
            verseText,
            reference,
            typeface,
        )
        views.setImageViewBitmap(R.id.widget_lock_text_img, bitmap)
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            31603,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        views.setOnClickPendingIntent(R.id.widget_lock_root, pi)
        return views
    }

    fun buildHomeWidgetViews(
        context: Context,
        verseText: String,
        reference: String,
        prefs: DailyVersePreferences,
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_verse_home)
        val palette = resolveThemeColors(prefs)

        views.setTextViewText(R.id.home_widget_logo, context.getString(R.string.app_name))
        views.setViewVisibility(R.id.home_widget_logo, if (prefs.showLogo) View.VISIBLE else View.GONE)
        views.setTextColor(R.id.home_widget_logo, palette.textColor)

        views.setTextViewText(R.id.home_widget_date, formatDateLine())
        views.setViewVisibility(R.id.home_widget_date, if (prefs.showDate) View.VISIBLE else View.GONE)
        views.setTextColor(R.id.home_widget_date, palette.mutedTextColor)

        views.setTextViewText(R.id.home_widget_verse_text, "\u201C$verseText\u201D")
        views.setTextViewText(R.id.home_widget_verse_ref, reference)
        views.setTextColor(R.id.home_widget_verse_text, palette.textColor)
        views.setTextColor(R.id.home_widget_verse_ref, palette.mutedTextColor)

        val bgBitmap = renderRoundedCardBitmap(
            width = 320,
            height = 210,
            radius = 32f,
            startColor = palette.bgStart,
            endColor = palette.bgEnd,
            borderColor = palette.borderColor,
            strokeWidth = 2f,
        )
        views.setImageViewBitmap(R.id.home_widget_bg, bgBitmap)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            31602,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        views.setOnClickPendingIntent(R.id.home_widget_root, pi)
        return views
    }

    /**
     * Renders the complete verse + right-aligned reference onto a transparent crisp Bitmap
     * using binary-search auto-sizing with StaticLayout so 100% of any verse fits inside the
     * small Samsung One UI 2x1 Lock Screen pill without ellipsis or clipping.
     */
    private fun renderFittedVerseBitmap(
        context: Context,
        verseText: String,
        reference: String,
        textColor: Int,
        refColor: Int,
    ): Bitmap {
        val width = LOCK_WIDTH
        val height = LOCK_HEIGHT
        val padH = 20f
        val padTop = 14f
        val padBottom = 12f
        val maxTextWidth = (width - padH * 2).toInt()
        val maxTotalHeight = (height - padTop - padBottom)
        val gap = 4f

        val baseTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.inter)
        }.getOrNull() ?: Typeface.SANS_SERIF
        val refTypeface = Typeface.create(baseTypeface, Typeface.NORMAL)

        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            typeface = baseTypeface
        }
        val refPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = refColor
            typeface = refTypeface
        }

        // Binary-search the largest font size that fits BOTH body + reference cleanly
        var low = 9f
        var high = 38f
        var bestSize = low
        var bestLayout = createStaticLayout(verseText, bodyPaint.apply { textSize = low }, maxTextWidth)
        var bestRefSize = 9f

        for (i in 0 until 16) {
            val mid = (low + high) / 2f
            bodyPaint.textSize = mid
            val refSize = (mid * 0.88f).coerceIn(9f, 24f)
            refPaint.textSize = refSize

            val layout = createStaticLayout(verseText, bodyPaint, maxTextWidth)
            val refHeight = refPaint.fontMetrics.let { it.descent - it.ascent }
            val totalHeight = layout.height + gap + refHeight

            if (totalHeight <= maxTotalHeight) {
                bestSize = mid
                bestLayout = layout
                bestRefSize = refSize
                low = mid
            } else {
                high = mid
            }
        }

        bodyPaint.textSize = bestSize
        refPaint.textSize = bestRefSize
        val refMetrics = refPaint.fontMetrics
        val refHeight = refMetrics.descent - refMetrics.ascent
        val blockHeight = bestLayout.height + gap + refHeight
        val startY = padTop + ((maxTotalHeight - blockHeight) / 2f).coerceAtLeast(0f)

        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        canvas.save()
        canvas.translate(padH, startY)
        bestLayout.draw(canvas)
        canvas.restore()

        val refWidth = refPaint.measureText(reference)
        val refX = (width - padH - refWidth).coerceAtLeast(padH)
        val refBaselineY = startY + bestLayout.height + gap - refMetrics.ascent
        canvas.drawText(reference, refX, refBaselineY, refPaint)

        return bmp
    }

    @Suppress("DEPRECATION")
    private fun createStaticLayout(text: String, paint: TextPaint, width: Int): StaticLayout {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setIncludePad(false)
                .setLineSpacing(0f, 1.05f)
                .setBreakStrategy(Layout.BREAK_STRATEGY_BALANCED)
                .build()
        } else {
            StaticLayout(text, paint, width, Layout.Alignment.ALIGN_NORMAL, 1.05f, 0f, false)
        }
    }

    private data class ResolvedPalette(
        val bgStart: Int,
        val bgEnd: Int,
        val borderColor: Int,
        val textColor: Int,
        val mutedTextColor: Int,
    )

    private fun resolveThemeColors(prefs: DailyVersePreferences): ResolvedPalette {
        return when (prefs.themePreset) {
            WidgetThemePreset.MIDNIGHT -> ResolvedPalette(
                bgStart = Color.argb(215, 22, 42, 72),
                bgEnd = Color.argb(230, 9, 19, 34),
                borderColor = Color.argb(65, 255, 255, 255),
                textColor = Color.parseColor("#F4F7FB"),
                mutedTextColor = Color.parseColor("#C2CEE0"),
            )
            WidgetThemePreset.BLACK -> ResolvedPalette(
                bgStart = Color.argb(235, 18, 18, 22),
                bgEnd = Color.argb(245, 7, 7, 9),
                borderColor = Color.argb(52, 255, 255, 255),
                textColor = Color.parseColor("#F5F5F7"),
                mutedTextColor = Color.parseColor("#B0B4BC"),
            )
            WidgetThemePreset.PAPER -> ResolvedPalette(
                bgStart = Color.argb(245, 247, 243, 234),
                bgEnd = Color.argb(248, 237, 231, 218),
                borderColor = Color.argb(38, 30, 29, 26),
                textColor = Color.parseColor("#1E1D1A"),
                mutedTextColor = Color.parseColor("#5B574E"),
            )
            WidgetThemePreset.CUSTOM -> {
                val baseBg = prefs.customBgArgb.toInt()
                val alpha = (prefs.customOpacity.coerceIn(0.15f, 1f) * 255).toInt()
                val start = ColorUtils.setAlphaComponent(baseBg, alpha)
                val end = ColorUtils.setAlphaComponent(
                    ColorUtils.blendARGB(baseBg, Color.BLACK, 0.22f),
                    alpha,
                )
                val txt = prefs.customTextArgb.toInt()
                val muted = ColorUtils.setAlphaComponent(txt, 200)
                val border = ColorUtils.setAlphaComponent(txt, 58)
                ResolvedPalette(start, end, border, txt, muted)
            }
        }
    }

    private fun renderRoundedCardBitmap(
        width: Int,
        height: Int,
        radius: Float,
        startColor: Int,
        endColor: Int,
        borderColor: Int,
        strokeWidth: Float,
    ): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val rect = RectF(strokeWidth, strokeWidth, width - strokeWidth, height - strokeWidth)
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                startColor, endColor, Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRoundRect(rect, radius, radius, fillPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
            color = borderColor
        }
        canvas.drawRoundRect(rect, radius, radius, borderPaint)
        return bmp
    }

    private fun formatDateLine(): String {
        val sdf = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
        return sdf.format(Date())
    }

    private const val LOCK_WIDTH = 420
    private const val LOCK_HEIGHT = 196
}
