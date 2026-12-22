package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.annotation.DrawableRes
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.DailyWisdom
import java.io.File
import java.io.FileOutputStream

object WisdomImageExporter {

    /**
     * Renders the exact currently displayed background drawable at 1080x1080
     * with an ornate Islamic border, Amiri quote text, source, and signature.
     */
    fun exportWisdomBitmap(
        context: Context,
        wisdom: DailyWisdom,
        @DrawableRes backgroundResId: Int,
        hasGoldenFrame: Boolean
    ): Bitmap {
        val size = 1080
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)

        // Draw actual background image center-cropped to 1080x1080
        val rawBg = BitmapFactory.decodeResource(context.resources, backgroundResId)
        if (rawBg != null) {
            val scale = maxOf(size.toFloat() / rawBg.width, size.toFloat() / rawBg.height)
            val srcW = (size / scale).toInt().coerceAtMost(rawBg.width)
            val srcH = (size / scale).toInt().coerceAtMost(rawBg.height)
            val srcLeft = (rawBg.width - srcW) / 2
            val srcTop = (rawBg.height - srcH) / 2
            canvas.drawBitmap(rawBg, Rect(srcLeft, srcTop, srcLeft + srcW, srcTop + srcH), Rect(0, 0, size, size), Paint(Paint.FILTER_BITMAP_FLAG))
            rawBg.recycle()
        } else {
            val bgPaint = Paint().apply {
                shader = LinearGradient(0f, 0f, 0f, size.toFloat(), Color.parseColor("#042018"), Color.parseColor("#0A4D3C"), Shader.TileMode.CLAMP)
            }
            canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)
        }

        // Gentle dark scrim for crisp Arabic typography legibility
        val scrimPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, size.toFloat(),
                intArrayOf(
                    Color.argb(110, 4, 16, 12),
                    Color.argb(165, 4, 16, 12),
                    Color.argb(200, 4, 16, 12)
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), scrimPaint)

        // Double Islamic frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = if (hasGoldenFrame) 8f else 4f
            color = if (hasGoldenFrame) Color.parseColor("#E6C25A") else Color.argb(165, 212, 175, 55)
        }
        canvas.drawRoundRect(RectF(42f, 42f, size - 42f, size - 42f), 36f, 36f, framePaint)
        framePaint.strokeWidth = 2f
        framePaint.color = Color.argb(120, 241, 215, 132)
        canvas.drawRoundRect(RectF(58f, 58f, size - 58f, size - 58f), 28f, 28f, framePaint)

        val amiriTypeface = ResourcesCompat.getFont(context, R.font.amiri)
        val ibmTypeface = ResourcesCompat.getFont(context, R.font.ibm_plex_sans_arabic)

        // Header badge
        val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F1D784")
            textSize = 36f
            textAlign = Paint.Align.CENTER
            typeface = ibmTypeface
        }
        canvas.drawText("بشارة اليوم • ${wisdom.kind}", size / 2f, 175f, badgePaint)

        // Main quote using StaticLayout for flawless Arabic shaping & wrapping
        val quotePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 62f
            typeface = amiriTypeface
            setShadowLayer(8f, 0f, 3f, Color.argb(160, 0, 0, 0))
        }
        val quoteLayout = StaticLayout.Builder.obtain(wisdom.text, 0, wisdom.text.length, quotePaint, 860)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(14f, 1.15f)
            .build()
        val quoteTop = ((size - quoteLayout.height) / 2f) - 40f
        canvas.save()
        canvas.translate((size - 860) / 2f, quoteTop)
        quoteLayout.draw(canvas)
        canvas.restore()

        // Source
        val sourcePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D4AF37")
            textSize = 34f
            textAlign = Paint.Align.CENTER
            typeface = ibmTypeface
        }
        val sourceY = quoteTop + quoteLayout.height + 64f
        canvas.drawText(wisdom.source, size / 2f, sourceY, sourcePaint)

        // Reflection
        val refPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(235, 240, 248, 244)
            textSize = 30f
            typeface = ibmTypeface
        }
        val refLayout = StaticLayout.Builder.obtain(wisdom.reflection, 0, wisdom.reflection.length, refPaint, 800)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(8f, 1.1f)
            .build()
        canvas.save()
        canvas.translate((size - 800) / 2f, sourceY + 34f)
        refLayout.draw(canvas)
        canvas.restore()

        // Signature at bottom
        val sigPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F1D784")
            textSize = 30f
            textAlign = Paint.Align.CENTER
            typeface = ibmTypeface
        }
        canvas.drawText("تطبيق يقين • 1.0.0", size / 2f, size - 98f, sigPaint)
        return out
    }

    fun saveToGallery(context: Context, bitmap: Bitmap): Boolean {
        val fileName = "yaqeen_wisdom_${System.currentTimeMillis()}.png"
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Yaqeen")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                context.contentResolver.update(uri, values, null, null)
                true
            } else {
                val dir = File(context.cacheDir, "shared").apply { mkdirs() }
                val file = File(dir, fileName)
                FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                true
            }
        } catch (_: Exception) {
            false
        }
    }

    fun shareBitmap(context: Context, bitmap: Bitmap) {
        try {
            val dir = File(context.cacheDir, "shared").apply { mkdirs() }
            val file = File(dir, "yaqeen_wisdom_share.png")
            FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "مشاركة بشارة اليوم"))
        } catch (_: Exception) {
        }
    }
}
