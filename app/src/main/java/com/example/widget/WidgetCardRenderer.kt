package com.example.widget

import android.content.Context
import android.graphics.*
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.ui.MosqueBoardTheme
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class PrayerWidgetRow(
    val nameAr: String,
    val adhan12: String,
    val iqamah12: String,
    val isNext: Boolean
)

/**
 * High-DPI Canvas Bitmap renderer for Home Screen Widgets.
 * Renders authentic Arabic calligraphy (R.font.khalid_art_bold) and ornamental frames
 * scaled dynamically to the user's exact resized widget bounds while staying safely within
 * Android RemoteViews Binder IPC limits.
 */
object WidgetCardRenderer {

    private fun resolveSafeCanvasSize(widthDp: Int, heightDp: Int): Pair<Int, Int> {
        val safeW = widthDp.coerceIn(140, 480)
        val safeH = heightDp.coerceIn(140, 720)
        // Render at crisp ~2.0x density while capping total pixels <= 620,000 (~2.4 MB ARGB_8888, safe for RemoteViews)
        var scale = 2.0f
        var pxW = (safeW * scale).roundToInt()
        var pxH = (safeH * scale).roundToInt()
        val maxPixels = 580_000f
        if (pxW * pxH > maxPixels) {
            val ratio = kotlin.math.sqrt(maxPixels / (pxW.toFloat() * pxH.toFloat()))
            pxW = max(240, (pxW * ratio).roundToInt())
            pxH = max(240, (pxH * ratio).roundToInt())
        }
        return pxW to pxH
    }

    private fun loadCalligraphyTypeface(context: Context): Typeface {
        return try {
            ResourcesCompat.getFont(context, R.font.khalid_art_bold) ?: Typeface.DEFAULT_BOLD
        } catch (_: Exception) {
            Typeface.DEFAULT_BOLD
        }
    }

    /**
     * Renders an ornate gallery-style Daily Azkar card matching the app's exported PNG cards.
     */
    fun renderAzkarCardBitmap(
        context: Context,
        widthDp: Int,
        heightDp: Int,
        chapterTitle: String,
        zikrText: String,
        hadithNote: String?,
        countLabel: String?
    ): Bitmap {
        val (w, h) = resolveSafeCanvasSize(widthDp, heightDp)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val tf = loadCalligraphyTypeface(context)
        val cornerRadius = min(w, h) * 0.085f

        val clipPath = Path().apply {
            addRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), cornerRadius, cornerRadius, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(clipPath)

        // 1. Rich deep emerald-teal background gradient (luxury Islamic manuscript style)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(
                    Color.parseColor("#0C3B36"),
                    Color.parseColor("#072624"),
                    Color.parseColor("#041918")
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        // Subtle warm golden top-center ambient glow
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.5f, h * 0.25f, max(w, h) * 0.65f,
                Color.parseColor("#2EE7C26B"),
                Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), glowPaint)

        // Subtle Islamic diamond lattice background watermark
        val latticePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#12E7C26B")
            style = Paint.Style.STROKE
            strokeWidth = max(1f, w * 0.0022f)
        }
        val step = max(36f, min(w, h) * 0.14f)
        var y = 0f
        while (y < h + step) {
            var x = 0f
            while (x < w + step) {
                val p = Path().apply {
                    moveTo(x, y - step * 0.42f)
                    lineTo(x + step * 0.42f, y)
                    lineTo(x, y + step * 0.42f)
                    lineTo(x - step * 0.42f, y)
                    close()
                }
                canvas.drawPath(p, latticePaint)
                x += step
            }
            y += step
        }

        // 2. Ornate double golden manuscript frame
        val inset1 = max(10f, min(w, h) * 0.028f)
        val inset2 = inset1 + max(6f, min(w, h) * 0.016f)
        val framePaintOuter = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D8E7C26B")
            style = Paint.Style.STROKE
            strokeWidth = max(2.2f, min(w, h) * 0.0055f)
        }
        val framePaintInner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#66E7C26B")
            style = Paint.Style.STROKE
            strokeWidth = max(1.2f, min(w, h) * 0.003f)
        }
        canvas.drawRoundRect(
            RectF(inset1, inset1, w - inset1, h - inset1),
            cornerRadius * 0.78f, cornerRadius * 0.78f,
            framePaintOuter
        )
        canvas.drawRoundRect(
            RectF(inset2, inset2, w - inset2, h - inset2),
            cornerRadius * 0.65f, cornerRadius * 0.65f,
            framePaintInner
        )

        val padX = inset2 + max(18f, w * 0.055f)
        val contentWidth = (w - padX * 2f).toInt().coerceAtLeast(120)

        // 3. Header: «حصن المسلم» + Chapter badge
        val headerY = inset2 + max(24f, h * 0.065f)
        val appLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F4D47D")
            typeface = tf
            textSize = (min(w, h) * 0.044f).coerceIn(18f, 34f)
            textAlign = Paint.Align.CENTER
        }
        val headerTitle = if (chapterTitle.isNotBlank()) "❁  $chapterTitle  ❁" else "❁  حصن المسلم  ❁"
        val headerLayout = buildRtlLayout(headerTitle, appLabelPaint, contentWidth, maxLines = 2)
        canvas.save()
        // Push slightly below top-end refresh pill area
        val topHeaderStart = headerY + max(22f, h * 0.045f)
        canvas.translate(padX, topHeaderStart)
        headerLayout.draw(canvas)
        canvas.restore()

        // Thin golden ornamental divider below header
        val dividerY = topHeaderStart + headerLayout.height + max(8f, h * 0.02f)
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                padX, dividerY, w - padX, dividerY,
                intArrayOf(Color.TRANSPARENT, Color.parseColor("#CCE7C26B"), Color.TRANSPARENT),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
            strokeWidth = max(1.5f, min(w, h) * 0.0035f)
        }
        canvas.drawLine(padX, dividerY, w - padX, dividerY, divPaint)

        // 4. Footer reservation (brand + optional repetition & hadith note)
        val footerAreaH = if (h >= 460 && (!hadithNote.isNullOrBlank() || !countLabel.isNullOrBlank())) {
            h * 0.20f
        } else {
            h * 0.13f
        }
        val bodyTop = dividerY + max(12f, h * 0.025f)
        val bodyBottom = h - inset2 - footerAreaH
        val availableBodyH = (bodyBottom - bodyTop).coerceAtLeast(80f)

        // 5. Auto-fit Zikr Arabic text cleanly in the center
        var bodyFontSize = (min(w, h) * 0.078f).coerceIn(22f, 52f)
        val minBodyFontSize = 18f
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFFDF7")
            typeface = tf
            textSize = bodyFontSize
            setShadowLayer(4f, 0f, 2f, Color.parseColor("#70000000"))
        }

        val cleanZikr = zikrText.trim().ifBlank { "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ" }
        var bodyLayout = buildRtlLayout(cleanZikr, bodyPaint, contentWidth, maxLines = 12)
        while (bodyLayout.height > availableBodyH && bodyFontSize > minBodyFontSize) {
            bodyFontSize -= 2f
            bodyPaint.textSize = bodyFontSize
            bodyLayout = buildRtlLayout(cleanZikr, bodyPaint, contentWidth, maxLines = 14)
        }
        // If still taller than space, clip nicely with ellipsis lines
        if (bodyLayout.height > availableBodyH) {
            val maxFitLines = max(2, (availableBodyH / (bodyPaint.fontSpacing * 1.1f)).toInt())
            bodyLayout = buildRtlLayout(cleanZikr, bodyPaint, contentWidth, maxLines = maxFitLines)
        }

        val centeredBodyY = bodyTop + max(0f, (availableBodyH - bodyLayout.height) / 2f)
        canvas.save()
        canvas.translate(padX, centeredBodyY)
        bodyLayout.draw(canvas)
        canvas.restore()

        // 6. Footer: optional Hadith/repetition + «حصن المسلم» emblem
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CCEAD8AC")
            typeface = tf
            textSize = (min(w, h) * 0.036f).coerceIn(14f, 26f)
        }
        val footerText = buildString {
            if (!countLabel.isNullOrBlank()) {
                append(countLabel)
                append("  •  ")
            }
            if (!hadithNote.isNullOrBlank() && h >= 460) {
                append(hadithNote.take(80))
                if (hadithNote.length > 80) append("…")
            } else {
                append("تطبيق حصن المسلم")
            }
        }
        val footerLayout = buildRtlLayout(footerText, footerPaint, contentWidth, maxLines = 2)
        val footerY = h - inset2 - footerLayout.height - max(12f, h * 0.03f)
        canvas.save()
        canvas.translate(padX, footerY)
        footerLayout.draw(canvas)
        canvas.restore()

        canvas.restore()
        return bitmap
    }

    /**
     * Renders the Tawkit-inspired Mosque Clock Prayer Board matching the user's chosen theme
     * (scalloped Mihrab arch, Hijri/Gregorian dates, city, next prayer pill, and 3-column table).
     */
    fun renderPrayerBoardBitmap(
        context: Context,
        widthDp: Int,
        heightDp: Int,
        theme: MosqueBoardTheme,
        cityName: String,
        hijriDate: String,
        gregorianDate: String,
        nextPrayerStatus: String,
        rows: List<PrayerWidgetRow>
    ): Bitmap {
        val (w, h) = resolveSafeCanvasSize(widthDp, heightDp)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val tf = loadCalligraphyTypeface(context)
        val cornerRadius = min(w, h) * 0.075f

        val clipPath = Path().apply {
            addRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), cornerRadius, cornerRadius, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(clipPath)

        // 1. Main Mosque Board Gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                theme.bgTop.toArgb(),
                theme.bgBottom.toArgb(),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        // 2. Scalloped Islamic Mihrab Arch Spandrels at Top
        val archH = h * 0.25f
        val leftSpandrel = Path().apply {
            moveTo(0f, 0f)
            lineTo(w * 0.50f, 0f)
            lineTo(w * 0.50f, archH * 0.14f)
            cubicTo(w * 0.44f, archH * 0.28f, w * 0.36f, archH * 0.30f, w * 0.31f, archH * 0.42f)
            cubicTo(w * 0.25f, archH * 0.46f, w * 0.18f, archH * 0.54f, w * 0.14f, archH * 0.68f)
            cubicTo(w * 0.08f, archH * 0.72f, w * 0.03f, archH * 0.84f, 0f, archH)
            close()
        }
        val rightSpandrel = Path().apply {
            moveTo(w.toFloat(), 0f)
            lineTo(w * 0.50f, 0f)
            lineTo(w * 0.50f, archH * 0.14f)
            cubicTo(w * 0.56f, archH * 0.28f, w * 0.64f, archH * 0.30f, w * 0.69f, archH * 0.42f)
            cubicTo(w * 0.75f, archH * 0.46f, w * 0.82f, archH * 0.54f, w * 0.86f, archH * 0.68f)
            cubicTo(w * 0.92f, archH * 0.72f, w * 0.97f, archH * 0.84f, w.toFloat(), archH)
            close()
        }
        val spandrelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.spandrelBg.toArgb()
            style = Paint.Style.FILL
        }
        canvas.drawPath(leftSpandrel, spandrelPaint)
        canvas.drawPath(rightSpandrel, spandrelPaint)

        // Golden Arch Trim
        val archLine = Path().apply {
            moveTo(0f, archH)
            cubicTo(w * 0.03f, archH * 0.84f, w * 0.08f, archH * 0.72f, w * 0.14f, archH * 0.68f)
            cubicTo(w * 0.18f, archH * 0.54f, w * 0.25f, archH * 0.46f, w * 0.31f, archH * 0.42f)
            cubicTo(w * 0.36f, archH * 0.30f, w * 0.44f, archH * 0.28f, w * 0.50f, archH * 0.14f)
            cubicTo(w * 0.56f, archH * 0.28f, w * 0.64f, archH * 0.30f, w * 0.69f, archH * 0.42f)
            cubicTo(w * 0.75f, archH * 0.46f, w * 0.82f, archH * 0.54f, w * 0.86f, archH * 0.68f)
            cubicTo(w * 0.92f, archH * 0.72f, w * 0.97f, archH * 0.84f, w.toFloat(), archH)
        }
        val trimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.archBorder.toArgb()
            style = Paint.Style.STROKE
            strokeWidth = max(2.5f, min(w, h) * 0.0065f)
        }
        canvas.drawPath(archLine, trimPaint)

        // Outer border frame
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.archBorder.toArgb()
            alpha = 180
            style = Paint.Style.STROKE
            strokeWidth = max(2.5f, min(w, h) * 0.006f)
        }
        canvas.drawRoundRect(
            RectF(2f, 2f, w - 2f, h - 2f),
            cornerRadius, cornerRadius, borderPaint
        )

        // 3. Header Text inside Mihrab Arch: City + Hijri Date + Next Prayer Pill
        val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            textAlign = Paint.Align.CENTER
        }
        val cityY = archH * 0.54f
        centerPaint.color = theme.timeAccent.toArgb()
        centerPaint.textSize = (min(w, h) * 0.055f).coerceIn(18f, 34f)
        canvas.drawText(cityName.take(24), w * 0.5f, cityY, centerPaint)

        val dateY = cityY + centerPaint.textSize * 1.05f
        centerPaint.color = theme.primaryText.toArgb()
        centerPaint.textSize = (min(w, h) * 0.042f).coerceIn(15f, 26f)
        canvas.drawText(hijriDate.ifBlank { gregorianDate }.take(34), w * 0.5f, dateY, centerPaint)

        // Next prayer countdown pill
        val statusY = dateY + centerPaint.textSize * 1.15f
        val pillH = (h * 0.072f).coerceIn(30f, 52f)
        val pillPadX = w * 0.08f
        val pillRect = RectF(pillPadX, statusY - pillH * 0.68f, w - pillPadX, statusY + pillH * 0.32f)
        val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.highlightRowBg.toArgb()
        }
        val pillStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.archBorder.toArgb()
            alpha = 135
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        canvas.drawRoundRect(pillRect, pillH * 0.5f, pillH * 0.5f, pillBg)
        canvas.drawRoundRect(pillRect, pillH * 0.5f, pillH * 0.5f, pillStroke)

        centerPaint.color = theme.timeAccent.toArgb()
        centerPaint.textSize = (min(w, h) * 0.042f).coerceIn(15f, 26f)
        canvas.drawText(nextPrayerStatus.take(36), w * 0.5f, pillRect.centerY() + centerPaint.textSize * 0.32f, centerPaint)

        // 4. Three-Column Table Header (الإقامة | الصلاة | الأذان — RTL visual order: Right=الأذان, Center=الصلاة, Left=الإقامة)
        val tableTop = pillRect.bottom + max(10f, h * 0.024f)
        val tablePadX = w * 0.06f
        val rightColX = w - tablePadX - (w - tablePadX * 2f) * 0.16f
        val centerColX = w * 0.50f
        val leftColX = tablePadX + (w - tablePadX * 2f) * 0.16f

        val colHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            textAlign = Paint.Align.CENTER
            color = theme.headerMuted.toArgb()
            textSize = (min(w, h) * 0.040f).coerceIn(14f, 24f)
        }
        val colHeaderBaseline = tableTop + colHeaderPaint.textSize
        canvas.drawText("الأذان", rightColX, colHeaderBaseline, colHeaderPaint)
        canvas.drawText("الصلاة", centerColX, colHeaderBaseline, colHeaderPaint)
        canvas.drawText("الإقامة", leftColX, colHeaderBaseline, colHeaderPaint)

        // Thin divider under column headers
        val headerDivY = colHeaderBaseline + max(6f, h * 0.012f)
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.archBorder.toArgb()
            alpha = 110
            strokeWidth = 1.5f
        }
        canvas.drawLine(tablePadX, headerDivY, w - tablePadX, headerDivY, divPaint)

        // 5. Six Prayer Rows evenly distributed into remaining height
        val footerReserve = h * 0.055f
        val rowsStart = headerDivY + max(4f, h * 0.01f)
        val rowsAvailH = (h - footerReserve - rowsStart).coerceAtLeast(120f)
        val rowCount = rows.size.coerceAtLeast(1)
        val rowH = rowsAvailH / rowCount

        val timePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
            textSize = min(rowH * 0.56f, (min(w, h) * 0.060f)).coerceIn(16f, 36f)
        }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            textAlign = Paint.Align.CENTER
            textSize = min(rowH * 0.58f, (min(w, h) * 0.062f)).coerceIn(16f, 36f)
        }

        rows.forEachIndexed { idx, row ->
            val rTop = rowsStart + idx * rowH
            val rBottom = rTop + rowH
            val rMidY = (rTop + rBottom) / 2f

            if (row.isNext) {
                val hlRect = RectF(tablePadX * 0.7f, rTop + 2f, w - tablePadX * 0.7f, rBottom - 2f)
                canvas.drawRoundRect(hlRect, 12f, 12f, pillBg)
                canvas.drawRoundRect(hlRect, 12f, 12f, pillStroke)
            }

            val baselineOffset = timePaint.textSize * 0.34f
            timePaint.color = theme.timeAccent.toArgb()
            namePaint.color = if (row.isNext) theme.timeAccent.toArgb() else theme.primaryText.toArgb()

            // Right = Adhan, Center = Prayer Name, Left = Iqamah (matching Tawkit Arabic boards)
            canvas.drawText(row.adhan12, rightColX, rMidY + baselineOffset, timePaint)
            canvas.drawText(row.nameAr, centerColX, rMidY + baselineOffset, namePaint)
            canvas.drawText(row.iqamah12, leftColX, rMidY + baselineOffset, timePaint)
        }

        // Subtle footer dhikr
        val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            textAlign = Paint.Align.CENTER
            color = theme.headerMuted.toArgb()
            alpha = 200
            textSize = (min(w, h) * 0.032f).coerceIn(12f, 20f)
        }
        canvas.drawText("سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ", w * 0.5f, h - footerReserve * 0.35f, footPaint)

        canvas.restore()
        return bitmap
    }

    private fun buildRtlLayout(
        text: String,
        paint: TextPaint,
        widthPx: Int,
        maxLines: Int
    ): StaticLayout {
        return StaticLayout.Builder
            .obtain(text, 0, text.length, paint, widthPx.coerceAtLeast(60))
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setLineSpacing(0f, 1.18f)
            .setIncludePad(false)
            .setMaxLines(maxLines)
            .setEllipsize(android.text.TextUtils.TruncateAt.END)
            .build()
    }
}
