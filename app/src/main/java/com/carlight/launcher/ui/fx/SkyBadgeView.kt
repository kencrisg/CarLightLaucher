package com.carlight.launcher.ui.fx

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.SystemClock
import android.util.AttributeSet
import android.view.View
import kotlin.math.min
import kotlin.math.sin

/** Reloj ilustrado en coordenadas de 40 × 40. Los trazados y degradados se reutilizan. */
class SkyBadgeView @JvmOverloads constructor(ctx: Context, attrs: AttributeSet? = null) : View(ctx, attrs) {

    private enum class Scene { MORNING, AFTERNOON, NIGHT }
    private var scene = Scene.MORNING
    private var moving = false
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sunGlow = RadialGradient(0f, 0f, 20f, 0xAAFFD04A.toInt(), 0x00FFA000, Shader.TileMode.CLAMP)
    private val sun = RadialGradient(-3f, -4f, 15f,
        intArrayOf(0xFFFFF3A4.toInt(), 0xFFFFBE24.toInt(), 0xFFFF7617.toInt()), null, Shader.TileMode.CLAMP)
    private val cloud = Path().apply {
        addCircle(13f, 28f, 5f, Path.Direction.CW)
        addCircle(21f, 25.5f, 7.5f, Path.Direction.CW)
        addCircle(29f, 28f, 5f, Path.Direction.CW)
        addRect(13f, 26f, 29f, 33f, Path.Direction.CW)
    }
    private val cloudFill = LinearGradient(0f, 20f, 0f, 33f, 0xFFFFFFFF.toInt(), 0xFFBCD6F3.toInt(), Shader.TileMode.CLAMP)
    private val moon = Path().apply {
        addCircle(18f, 20f, 13f, Path.Direction.CW)
        val cut = Path().apply { addCircle(25f, 14f, 11.5f, Path.Direction.CW) }
        op(cut, Path.Op.DIFFERENCE)
    }
    private val moonFill = LinearGradient(10f, 9f, 25f, 33f, 0xFFFFF6C9.toInt(), 0xFF96AEED.toInt(), Shader.TileMode.CLAMP)
    private val moonGlow = RadialGradient(18f, 20f, 18f, 0x9999A7FF.toInt(), 0x0099A7FF, Shader.TileMode.CLAMP)
    private val star = Path().apply {
        moveTo(0f, -1f)
        quadTo(0.12f, -0.12f, 1f, 0f)
        quadTo(0.12f, 0.12f, 0f, 1f)
        quadTo(-0.12f, 0.12f, -1f, 0f)
        quadTo(-0.12f, -0.12f, 0f, -1f)
    }

    // Partes independientes de 40 px en la TS7. Los degradados y trazados se
    // rasterizan una vez, y cada actualización solo transforma las texturas.
    private val texturePaint = Paint(Paint.FILTER_BITMAP_FLAG)
    private fun layer(draw: Canvas.() -> Unit): Bitmap {
        val bitmap = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888)
        bitmap.density = Bitmap.DENSITY_NONE
        Canvas(bitmap).draw()
        return bitmap
    }

    private val sunLayer by lazy {
        layer {
            translate(20f, 20f)
            paint.shader = sunGlow
            drawCircle(0f, 0f, 20f, paint)
            paint.shader = sun
            drawCircle(0f, 0f, 10.5f, paint)
        }
    }
    private val rayLayer by lazy {
        layer {
            translate(20f, 20f)
            paint.shader = null
            paint.color = 0xFFFFA51C.toInt()
            repeat(8) {
                drawRoundRect(-1.25f, -18.5f, 1.25f, -13.5f, 1.25f, 1.25f, paint)
                rotate(45f)
            }
        }
    }
    private val cloudLayer by lazy {
        layer {
            paint.shader = cloudFill
            drawPath(cloud, paint)
        }
    }
    private val moonLayer by lazy {
        layer {
            paint.shader = moonGlow
            drawCircle(18f, 20f, 18f, paint)
            paint.shader = moonFill
            drawPath(moon, paint)
        }
    }

    fun update(minutes: Int, dayStart: Int, nightStart: Int, animate: Boolean) {
        val next = when {
            minutes !in dayStart until nightStart -> Scene.NIGHT
            minutes < 12 * 60 -> Scene.MORNING
            else -> Scene.AFTERNOON
        }
        if (scene == next && moving == animate) return
        scene = next
        moving = animate
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val scale = min(width, height) / 40f
        val time = if (moving) SystemClock.uptimeMillis() else 0L
        val phase = (time % 6000L) * (2 * Math.PI / 6000)
        canvas.save()
        canvas.scale(scale, scale)
        if (scene == Scene.NIGHT) {
            drawMoon(canvas, phase)
        } else {
            val morning = scene == Scene.MORNING
            canvas.save()
            canvas.translate(if (morning) 16f else 20f, if (morning) 16f else 20f)
            if (morning) canvas.scale(0.82f, 0.82f)
            canvas.drawBitmap(sunLayer, -20f, -20f, texturePaint)
            canvas.rotate((time % 24000L) * 360f / 24000f)
            canvas.drawBitmap(rayLayer, -20f, -20f, texturePaint)
            canvas.restore()
            if (morning) {
                canvas.translate(4.5f * sin(phase).toFloat(), 0.8f * sin(phase * 2).toFloat())
                canvas.drawBitmap(cloudLayer, 0f, 0f, texturePaint)
            }
        }
        canvas.restore()
    }

    private fun drawMoon(canvas: Canvas, phase: Double) {
        canvas.drawBitmap(moonLayer, 0f, 1.6f * sin(phase).toFloat(), texturePaint)
        paint.shader = null
        paint.color = 0xFFFFCF59.toInt()
        sparkle(canvas, 29f, 9f, 4f, phase * 2)
        sparkle(canvas, 34f, 19f, 2.6f, phase * 2 + 2)
        sparkle(canvas, 25f, 17f, 2f, phase * 2 + 4)
    }

    private fun sparkle(canvas: Canvas, x: Float, y: Float, size: Float, phase: Double) {
        val r = size * (0.82f + 0.28f * sin(phase).toFloat())
        canvas.save()
        canvas.translate(x, y)
        canvas.scale(r, r)
        canvas.drawPath(star, paint)
        canvas.restore()
    }
}
