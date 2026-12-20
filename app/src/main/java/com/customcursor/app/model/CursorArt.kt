package com.customcursor.app.model

import android.graphics.*
import kotlin.math.*

/** One cached raster per applied configuration. Coordinates are in a 32-unit square. */
class CursorArt(config: CursorConfig, density: Float) {
    val bitmap: Bitmap
    val hotX: Float
    val hotY: Float

    init {
        val mac = config.preset == CursorSet.MAC
        val shape = config.shape
        val path = Path()
        var x = 16f
        var y = 16f
        when (shape) {
            CursorShape.ARROW -> {
                x = 0f
                y = 0f
                path.moveTo(0f, 0f)
                if (mac) {
                    path.lineTo(.4f, 25f)
                    path.quadTo(.4f, 26.4f, 1.5f, 25.4f)
                    path.lineTo(7.6f, 19.7f)
                    path.lineTo(12.1f, 30.3f)
                    path.quadTo(12.5f, 31.2f, 13.4f, 30.8f)
                    path.lineTo(17.1f, 29.2f)
                    path.quadTo(18f, 28.8f, 17.6f, 27.9f)
                    path.lineTo(13f, 17.6f)
                    path.lineTo(21.2f, 17.6f)
                    path.quadTo(22.7f, 17.6f, 21.6f, 16.6f)
                } else {
                    path.lineTo(0f, 24f)
                    path.lineTo(6.2f, 18.1f)
                    path.lineTo(11.6f, 30.8f)
                    path.lineTo(16.2f, 28.8f)
                    path.lineTo(10.9f, 16.5f)
                    path.lineTo(18.9f, 16.5f)
                }
                path.close()
            }
            CursorShape.TEXT -> {
                if (mac) {
                    path.moveTo(9f, 1f)
                    path.quadTo(14f, 1f, 16f, 3f)
                    path.quadTo(18f, 1f, 23f, 1f)
                    path.lineTo(23f, 3.2f)
                    path.quadTo(17.2f, 3.2f, 17.2f, 6f)
                    path.lineTo(17.2f, 26f)
                    path.quadTo(17.2f, 28.8f, 23f, 28.8f)
                    path.lineTo(23f, 31f)
                    path.quadTo(18f, 31f, 16f, 29f)
                    path.quadTo(14f, 31f, 9f, 31f)
                    path.lineTo(9f, 28.8f)
                    path.quadTo(14.8f, 28.8f, 14.8f, 26f)
                    path.lineTo(14.8f, 6f)
                    path.quadTo(14.8f, 3.2f, 9f, 3.2f)
                    path.close()
                } else {
                    path.addRect(10f, 1f, 22f, 3f, Path.Direction.CW)
                    path.addRect(15f, 2f, 17f, 30f, Path.Direction.CW)
                    path.addRect(10f, 29f, 22f, 31f, Path.Direction.CW)
                }
            }
            CursorShape.HAND -> {
                x = if (mac) 11f else 10f
                y = 1f
                path.moveTo(x, y)
                if (mac) {
                    path.cubicTo(12.6f, 1f, 13.5f, 2f, 13.5f, 4f)
                    path.lineTo(13.5f, 11f)
                    path.cubicTo(15f, 9f, 18.3f, 9.8f, 18.5f, 12f)
                    path.cubicTo(20.5f, 10.5f, 23.3f, 11.6f, 23.5f, 14f)
                    path.cubicTo(26.5f, 13f, 28f, 15f, 27.7f, 18f)
                    path.cubicTo(27.5f, 24f, 25f, 26f, 24f, 30f)
                    path.quadTo(17f, 32f, 11.5f, 30f)
                    path.cubicTo(10f, 26f, 4f, 21f, 2.6f, 17f)
                    path.cubicTo(1.6f, 14f, 5f, 13f, 8.5f, 17f)
                    path.lineTo(8.5f, 4f)
                    path.quadTo(8.5f, 1f, x, y)
                } else {
                    path.quadTo(12.4f, 1f, 12.4f, 3f)
                    path.lineTo(12.4f, 11f)
                    path.quadTo(16f, 9f, 17.4f, 12f)
                    path.quadTo(21f, 10.5f, 22.4f, 14f)
                    path.quadTo(27f, 13f, 27f, 17f)
                    path.lineTo(27f, 23f)
                    path.lineTo(24f, 29f)
                    path.lineTo(24f, 31f)
                    path.lineTo(11f, 31f)
                    path.lineTo(11f, 29f)
                    path.lineTo(2f, 17f)
                    path.quadTo(3f, 13f, 7.6f, 17f)
                    path.lineTo(7.6f, 3f)
                    path.quadTo(7.6f, 1f, x, y)
                }
                path.close()
            }
            CursorShape.CIRCLE -> path.addCircle(x, y, 15f, Path.Direction.CW)
            CursorShape.CROSSHAIR -> {
                path.addRect(14.5f, 0f, 17.5f, 32f, Path.Direction.CW)
                path.addRect(0f, 14.5f, 32f, 17.5f, Path.Direction.CW)
            }
            CursorShape.STAR, CursorShape.DIAMOND -> {
                val n = if (shape == CursorShape.STAR) 10 else 4
                repeat(n) { i ->
                    val a = 2 * PI * i / n - PI / 2
                    val r = if (n == 10 && i % 2 == 1) 7f else 16f
                    if (i == 0) path.moveTo(x, 0f)
                    else path.lineTo(x + r * cos(a).toFloat(), y + r * sin(a).toFloat())
                }
                path.close()
            }
        }
        val size = (config.sizeDp * density).coerceIn(1f, 192f)
        val width = (config.borderThicknessDp * density).coerceIn(0f, 14f)
        val pad = ceil(width * 2) + 1
        val side = ceil(size + pad * 2).toInt()
        hotX = pad + x * size / 32
        hotY = pad + y * size / 32
        bitmap = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.translate(pad, pad)
        path.transform(Matrix().apply { setScale(size / 32, size / 32) })
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        // Stroke behind the fill so even the narrow I-beam keeps its dark core.
        if (width > 0) {
            paint.color = config.borderColorArgb
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = width * 2
            paint.strokeJoin = if (mac) Paint.Join.ROUND else Paint.Join.MITER
            paint.strokeMiter = 2f
            canvas.drawPath(path, paint)
        }
        paint.style = Paint.Style.FILL
        paint.color = config.fillColorArgb
        canvas.drawPath(path, paint)
        if (config.opacity < 1f) {
            canvas.drawColor(Color.argb((255 * config.opacity).toInt(), 0, 0, 0), PorterDuff.Mode.DST_IN)
        }
    }
}
