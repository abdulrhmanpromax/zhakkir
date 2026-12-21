package com.example.engine

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.domain.model.ShareCardPayload
import java.io.File
import java.io.FileOutputStream

enum class ShareCardStyle(val key: String, val labelAr: String, val topColor: Int, val bottomColor: Int, val goldColor: Int, val textColor: Int) {
    APPLE_EMERALD("emerald", "زمردي فحمي", 0xFF0A1F1C.toInt(), 0xFF000000.toInt(), 0xFFE5C158.toInt(), 0xFFFFFFFF.toInt()),
    APPLE_OLED("oled", "فحمي أبل نقي", 0xFF1C1C1E.toInt(), 0xFF000000.toInt(), 0xFF30D158.toInt(), 0xFFFFFFFF.toInt()),
    WARM_PARCHMENT("parchment", "ورق مصحف فاخر", 0xFFFBF8F1.toInt(), 0xFFEDE5D3.toInt(), 0xFF9C7618.toInt(), 0xFF1C1C1E.toInt())
}

/**
 * Generates high-resolution Apple-styled Da'wah share cards locally offline
 * and shares them via FileProvider + Intent.ACTION_SEND.
 */
object ShareCardEngine {

    fun shareAsImage(context: Context, payload: ShareCardPayload, style: ShareCardStyle) {
        val bitmap = renderCardBitmap(context, payload, style)
        val dir = File(context.cacheDir, "share_cards").apply { if (!exists()) mkdirs() }
        val file = File(dir, "dhikr_card_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 96, out)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "${payload.bodyText}\n\n— ${payload.sourceText}\nتطبيق ذَكِّر")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة البطاقة الدعوية").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }

    fun shareAsText(context: Context, payload: ShareCardPayload) {
        val text = buildString {
            appendLine("✦ ${payload.categoryLabel} ✦")
            appendLine()
            appendLine(payload.bodyText)
            if (payload.sourceText.isNotBlank()) {
                appendLine()
                appendLine("— ${payload.sourceText}")
            }
            appendLine()
            append("تطبيق ذَكِّر")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة النص").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }

    fun renderCardBitmap(context: Context, payload: ShareCardPayload, style: ShareCardStyle): Bitmap {
        val width = 1080
        val height = 1350
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                style.topColor, style.bottomColor, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Subtle inner rounded frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            color = style.goldColor
            alpha = 85
            strokeWidth = 3f
        }
        canvas.drawRoundRect(RectF(56f, 56f, width - 56f, height - 56f), 44f, 44f, framePaint)

        val amiri = ResourcesCompat.getFont(context, R.font.amiri)
        val plex = ResourcesCompat.getFont(context, R.font.ibm_plex_sans_arabic)

        // Header badge
        val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.goldColor
            textSize = 36f
            typeface = plex
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("✦  ${payload.categoryLabel}  ✦", width / 2f, 165f, badgePaint)

        // Main vocalized Arabic body
        val bodySize = when {
            payload.bodyText.length > 340 -> 40f
            payload.bodyText.length > 200 -> 48f
            else -> 58f
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.textColor
            textSize = bodySize
            typeface = amiri ?: plex
        }
        val textWidth = width - 176
        val layout = StaticLayout.Builder
            .obtain(payload.bodyText, 0, payload.bodyText.length, bodyPaint, textWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(18f, 1.38f)
            .setIncludePad(true)
            .build()

        val startY = ((height - layout.height) / 2f).coerceIn(220f, 440f)
        canvas.save()
        canvas.translate(88f, startY)
        layout.draw(canvas)
        canvas.restore()

        // Source text
        if (payload.sourceText.isNotBlank()) {
            val srcPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = style.goldColor
                textSize = 32f
                typeface = plex
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(payload.sourceText, width / 2f, height - 195f, srcPaint)
        }

        // Brand footer
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(150, Color.red(style.textColor), Color.green(style.textColor), Color.blue(style.textColor))
            textSize = 28f
            typeface = plex
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("تطبيق ذَكِّر  •  القرآن والأذكار والعلم الشرعي", width / 2f, height - 115f, footerPaint)

        return bmp
    }
}
