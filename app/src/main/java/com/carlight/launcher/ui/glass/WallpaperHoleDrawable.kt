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
    private val holeRect = Rect()
    private var radius = 0f
    private var glowColor = 0
    var glowStrength = 1f
        set(value) {
            if (field == value) return
            field = value
            invalidateSelf()
        }
    private val glowWidth = res.getDimensionPixelSize(R.dimen.gap)
    private val glowPaint = Paint()
    private var halo: Bitmap? = null
    private val patches = ArrayList<Pair<Rect, Rect>>(8)

    // Una textura pequeña (69 × 69 en la TS7). Se estiran los lados sin deformar las esquinas.
    private fun prepareHalo() {
        patches.clear()
        if (glowColor == 0 || holeRect.isEmpty) return
        val edge = glowWidth + radius.toInt()
        val size = 2 * edge + 1
        val texture = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(texture)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1f
            color = glowColor
        }
        for (i in 0 until glowWidth) {
            val offset = i + 0.5f
            val t = 1f - offset / glowWidth
            val inset = glowWidth - offset
            stroke.alpha = (255f * t * t).toInt()
            canvas.drawRoundRect(inset, inset, size - inset, size - inset, radius + offset, radius + offset, stroke)
        }
        halo = texture
        val src = intArrayOf(0, edge, edge + 1, size)
        val outer = Rect(holeRect).apply { inset(-glowWidth, -glowWidth) }
        val x = intArrayOf(outer.left, outer.left + edge, outer.right - edge, outer.right)
        val y = intArrayOf(outer.top, outer.top + edge, outer.bottom - edge, outer.bottom)
        for (j in 0..2) for (i in 0..2) {
            if (i == 1 && j == 1) continue
            patches.add(Rect(src[i], src[j], src[i + 1], src[j + 1]) to Rect(x[i], y[j], x[i + 1], y[j + 1]))
        }
    }

    /** Halo suave del color dado alrededor del hueco (por fuera), para separar el mapa del panel. */
    fun setHoleGlow(color: Int) {
        if (glowColor == color) return
        glowColor = color
        prepareHalo()
        invalidateSelf()
    }

    fun setBitmap(b: Bitmap) {
        bitmap = b
        invalidateSelf()
    }

    /** Hueco con las esquinas redondeadas (la tarjeta del mapa es todo hueco). */
    fun setHole(r: Rect?, radiusPx: Float) {
        if (r == holeRect && radius == radiusPx) return
        holePath.reset()
        if (r == null || r.isEmpty) {
            holeRect.setEmpty()
        } else {
            holeRect.set(r)
            radius = radiusPx
            holePath.addRoundRect(r.left.toFloat(), r.top.toFloat(), r.right.toFloat(), r.bottom.toFloat(),
                radius, radius, Path.Direction.CW)
        }
        prepareHalo()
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
        halo?.let { texture ->
            glowPaint.alpha = (180f * glowStrength).toInt().coerceIn(0, 255)
            for (i in patches.indices) {
                val (src, dst) = patches[i]
                canvas.drawBitmap(texture, src, dst, glowPaint)
            }
        }
        canvas.restoreToCount(save)
    }

    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(colorFilter: ColorFilter?) {}
    @Deprecated("Drawable API")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}
