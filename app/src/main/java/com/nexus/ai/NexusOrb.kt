package com.nexus.ai

import android.view.View
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Color
import android.os.SystemClock
import kotlin.math.sin
import kotlin.math.cos

class NexusOrb(context: Context) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val t = SystemClock.uptimeMillis() / 1000.0
        val cx = width / 2f
        val cy = height / 2f
        val r = width.coerceAtMost(height) * 0.35f

        canvas.drawColor(Color.TRANSPARENT)

        // Halo exterior
        paint.shader = RadialGradient(
            cx, cy, r * 1.8f,
            intArrayOf(
                Color.argb(100, 0, 220, 255),
                Color.argb(30, 0, 100, 255),
                Color.TRANSPARENT
            ),
            null,
            Shader.TileMode.CLAMP
        )

        canvas.drawCircle(cx, cy, r * 1.8f, paint)

        // Esfera luminosa
        paint.shader = RadialGradient(
            cx - r * 0.3f,
            cy - r * 0.35f,
            r * 1.5f,
            intArrayOf(
                Color.WHITE,
                Color.rgb(40, 220, 255),
                Color.rgb(15, 55, 180),
                Color.rgb(5, 10, 40)
            ),
            floatArrayOf(0f, 0.25f, 0.7f, 1f),
            Shader.TileMode.CLAMP
        )

        canvas.drawCircle(cx, cy, r, paint)
        paint.shader = null

        // Anillos holográficos
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        paint.color = Color.CYAN

        canvas.save()
        canvas.rotate((t * 45).toFloat(), cx, cy)
        canvas.drawOval(
            cx-r*1.35f, cy-r*0.4f,
            cx+r*1.35f, cy+r*0.4f, paint
        )
        canvas.restore()

        canvas.save()
        canvas.rotate((-t * 35).toFloat(), cx, cy)
        canvas.drawOval(
            cx-r*0.4f, cy-r*1.35f,
            cx+r*0.4f, cy+r*1.35f, paint
        )
        canvas.restore()

        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE

        val pulse = 1f + 0.08f * sin(t * 2.5).toFloat()
        canvas.drawCircle(
            cx + r*0.15f,
            cy - r*0.15f,
            r * 0.12f * pulse,
            paint
        )

        postInvalidateDelayed(33)
    }
}
