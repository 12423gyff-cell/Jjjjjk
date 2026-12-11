package com.example.ui

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R

object ZikrCardImageExporter {

    fun renderZikrCardBitmap(
        context: Context,
        title: String,
        zikrText: String,
        subtitle: String,
        isDark: Boolean,
        width: Int = 1080,
        height: Int = 1350
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgStart = if (isDark) 0xFF0B162C.toInt() else 0xFFFBF7EE.toInt()
        val bgEnd = if (isDark) 0xFF15284C.toInt() else 0xFFF0E6D2.toInt()
        val goldColor = if (isDark) 0xFFD4AF37.toInt() else 0xFF9C7A1F.toInt()
        val mainTextColor = if (isDark) 0xFFF7F2E7.toInt() else 0xFF1A1E2E.toInt()
        val mutedTextColor = if (isDark) 0xFFB8C4DA.toInt() else 0xFF565D72.toInt()

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                bgStart, bgEnd, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(
            RectF(0f, 0f, width.toFloat(), height.toFloat()),
            48f, 48f, bgPaint
        )

        // Outer and inner antique gold ornamental borders
        val outerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = goldColor
        }
        val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            color = (goldColor and 0x00FFFFFF) or 0x88000000.toInt()
        }
        val padOuter = width * 0.045f
        val padInner = width * 0.062f
        canvas.drawRoundRect(
            RectF(padOuter, padOuter, width - padOuter, height - padOuter),
            36f, 36f, outerBorder
        )
        canvas.drawRoundRect(
            RectF(padInner, padInner, width - padInner, height - padInner),
            26f, 26f, innerBorder
        )

        val amiriBold = ResourcesCompat.getFont(context, R.font.vesterbro_bold)
            ?: ResourcesCompat.getFont(context, R.font.amiri_bold)
            ?: Typeface.DEFAULT_BOLD
        val amiriReg = ResourcesCompat.getFont(context, R.font.vesterbro_regular)
            ?: ResourcesCompat.getFont(context, R.font.amiri_regular)
            ?: Typeface.DEFAULT

        // Top ornamental title pill
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldColor
            textSize = width * 0.044f
            typeface = amiriBold
            textAlign = Paint.Align.CENTER
        }
        val titleY = height * 0.145f
        canvas.drawText("✦  $title  ✦", width / 2f, titleY, titlePaint)

        // Subtle gold divider
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = (goldColor and 0x00FFFFFF) or 0x77000000.toInt()
            strokeWidth = 2.5f
        }
        canvas.drawLine(width * 0.24f, titleY + 30f, width * 0.76f, titleY + 30f, divPaint)

        // Main Zikr text dynamically sized to fit comfortably inside the frame
        val contentWidth = (width * 0.78f).toInt()
        val maxContentHeight = height * 0.56f
        var bodySize = width * 0.056f
        var layout: StaticLayout
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mainTextColor
            typeface = amiriReg
        }
        while (true) {
            bodyPaint.textSize = bodySize
            layout = StaticLayout.Builder
                .obtain(zikrText, 0, zikrText.length, bodyPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(12f, 1.25f)
                .build()
            if (layout.height <= maxContentHeight || bodySize <= width * 0.028f) break
            bodySize -= 3f
        }

        val textTop = (height * 0.21f) + ((maxContentHeight - layout.height) / 2f).coerceAtLeast(0f)
        canvas.save()
        canvas.translate((width - contentWidth) / 2f, textTop)
        layout.draw(canvas)
        canvas.restore()

        // Subtitle / source / virtue near bottom
        if (subtitle.isNotBlank()) {
            val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = mutedTextColor
                textSize = width * 0.031f
                typeface = amiriReg
            }
            val subLayout = StaticLayout.Builder
                .obtain(subtitle, 0, subtitle.length, subPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setMaxLines(3)
                .build()
            canvas.save()
            canvas.translate((width - contentWidth) / 2f, height * 0.80f)
            subLayout.draw(canvas)
            canvas.restore()
        }

        // Brand signature footer
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldColor
            textSize = width * 0.032f
            typeface = amiriBold
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("حصن المسلم", width / 2f, height * 0.925f, footerPaint)

        return bitmap
    }

    fun saveCardToGallery(
        context: Context,
        title: String,
        zikrText: String,
        subtitle: String,
        isDark: Boolean
    ): Boolean {
        return try {
            val bitmap = renderZikrCardBitmap(context, title, zikrText, subtitle, isDark)
            val filename = "HisnAlMuslim_${System.currentTimeMillis()}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(
                        MediaStore.Images.Media.RELATIVE_PATH,
                        Environment.DIRECTORY_PICTURES + "/HisnAlMuslim"
                    )
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return false
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            bitmap.recycle()
            true
        } catch (_: Exception) {
            false
        }
    }
}
