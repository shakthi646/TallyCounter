package com.ksp.tallycounter.core.util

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
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object ShareCard {

    fun share(
        context: Context,
        counterName: String,
        unit: String,
        value: Int,
        accentColor: Int,
    ) {
        val bitmap = render(counterName, unit, value, accentColor)
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(dir, "countzen_share.png")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val authority = "${context.packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(context, authority, file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "$counterName · $value${if (unit.isNotBlank()) " $unit" else ""} — tracked with CountZen")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Share").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun render(name: String, unit: String, value: Int, accent: Int): Bitmap {
        val w = 1080
        val h = 1080
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bg = Paint().apply {
            isAntiAlias = true
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                accent,
                blend(accent, Color.BLACK, 0.25f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bg)

        val pad = 80f
        val cardRect = RectF(pad, pad, w - pad, h - pad)
        val cardPaint = Paint().apply {
            isAntiAlias = true
            color = Color.argb(40, 0, 0, 0)
        }
        canvas.drawRoundRect(cardRect, 56f, 56f, cardPaint)

        val brandPaint = Paint().apply {
            isAntiAlias = true
            color = Color.argb(200, 0, 0, 0)
            textSize = 36f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        canvas.drawText("COUNTZEN", pad + 56f, pad + 96f, brandPaint)

        val namePaint = Paint().apply {
            isAntiAlias = true
            color = Color.BLACK
            textSize = 88f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val nameLines = wrap(name, namePaint, w - pad * 2 - 112f)
        var y = pad + 240f
        nameLines.forEach { line ->
            canvas.drawText(line, pad + 56f, y, namePaint)
            y += 100f
        }

        val labelPaint = Paint().apply {
            isAntiAlias = true
            color = Color.argb(180, 0, 0, 0)
            textSize = 42f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val labelText = if (unit.isNotBlank()) "Total · $unit" else "Total"
        canvas.drawText(labelText, pad + 56f, h - pad - 220f, labelPaint)

        val valuePaint = Paint().apply {
            isAntiAlias = true
            color = Color.BLACK
            textSize = 240f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(value.toString(), pad + 56f, h - pad - 60f, valuePaint)

        return bitmap
    }

    private fun blend(a: Int, b: Int, ratio: Float): Int {
        val inv = 1f - ratio
        val r = (Color.red(a) * inv + Color.red(b) * ratio).toInt()
        val g = (Color.green(a) * inv + Color.green(b) * ratio).toInt()
        val bl = (Color.blue(a) * inv + Color.blue(b) * ratio).toInt()
        return Color.rgb(r, g, bl)
    }

    private fun wrap(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(' ')
        val lines = mutableListOf<String>()
        var current = ""
        for (w in words) {
            val candidate = if (current.isEmpty()) w else "$current $w"
            if (paint.measureText(candidate) <= maxWidth) {
                current = candidate
            } else {
                if (current.isNotEmpty()) lines.add(current)
                current = w
            }
        }
        if (current.isNotEmpty()) lines.add(current)
        return lines.take(3)
    }
}
