package com.carlight.launcher.ui.glass

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import com.carlight.launcher.R

/**
 * Fondo de la ventana (translúcida): dibuja el wallpaper en todas partes MENOS en el hueco
 * del mapa, por donde se ve Organic Maps corriendo detrás.
 */
class WallpaperHoleDrawable(
    res: Resources,
    /** Degradado de respaldo mientras se genera el fondo real (colores del estilo elegido). */
    private val fallback: IntArray = intArrayOf(
        res.getColor(R.color.wp_start, null),
        res.getColor(R.color.wp_center, null),
        res.getColor(R.color.wp_end, null),
    ),
) : Drawable() {

    private val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG)
    private var bitmap: Bitmap? = null
    private val holePath = Path()
    private val holeRect = RectF()
    private var radius = 0f
    private var glowColor = 0
    var glowStrength = 1f
        set(value) {
            field = value
            invalidateSelf()
        }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1f }
    private val glowRect = RectF()
    private val glowWidth = res.getDimension(R.dimen.gap)

    /** Halo suave del color dado alrededor del hueco (por fuera), para separar el mapa del panel. */
    fun setHoleGlow(color: Int) {
        glowColor = color
        invalidateSelf()
    }

    fun setBitmap(b: Bitmap) {
        bitmap = b
        invalidateSelf()
    }

    /** Hueco con las esquinas redondeadas (la tarjeta del mapa es todo hueco). */
    fun setHole(r: Rect?, radiusPx: Float) {
        holePath.reset()
        if (r == null || r.isEmpty) {
            holeRect.setEmpty()
        } else {
            holeRect.set(r)
            radius = radiusPx
            holePath.addRoundRect(holeRect, radius, radius, Path.Direction.CW)
        }
        invalidateSelf()
    }

    override fun onBoundsChange(bounds: Rect) {
        paint.shader = LinearGradient(0f, 0f, bounds.width().toFloat(), bounds.height().toFloat(), fallback, null, Shader.TileMode.CLAMP)
    }

    override fun draw(canvas: Canvas) {
        val save = canvas.save()
        if (!holeRect.isEmpty) canvas.clipOutPath(holePath)
        val b = bitmap
        if (b != null) canvas.drawBitmap(b, 0f, 0f, paint.also { it.shader = null })
        else {
            if (paint.shader == null) onBoundsChange(bounds)
            canvas.drawRect(bounds, paint)
        }
        // El recorte del hueco mantiene el halo fuera del mapa. La intensidad
        // cae de forma cuadrática hasta desaparecer en el espacio entre tarjetas.
        if (glowColor != 0 && !holeRect.isEmpty) {
            glowPaint.color = glowColor
            for (i in 0 until glowWidth.toInt()) {
                val t = 1f - (i + 0.5f) / glowWidth
                val offset = i + 0.5f
                glowRect.set(holeRect)
                glowRect.inset(-offset, -offset)
                glowPaint.alpha = (180f * glowStrength * t * t).toInt().coerceIn(0, 255)
                canvas.drawRoundRect(glowRect, radius + offset, radius + offset, glowPaint)
            }
        }
        canvas.restoreToCount(save)
    }

    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(colorFilter: ColorFilter?) {}
    @Deprecated("Drawable API")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}
