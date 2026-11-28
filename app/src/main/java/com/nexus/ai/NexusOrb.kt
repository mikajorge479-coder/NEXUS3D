package com.nexus.ai

import android.content.Context
import android.graphics.*
import android.view.View

class NexusOrb(context: Context) : View(context) {

    private val cuerpo = Paint(Paint.ANTI_ALIAS_FLAG)
    private val anillo = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ojo = Paint(Paint.ANTI_ALIAS_FLAG)
    private val boca = Paint(Paint.ANTI_ALIAS_FLAG)
    private var humor = "feliz"
    private var ultimo = 0L

    init {
        anillo.style = Paint.Style.STROKE
        anillo.strokeWidth = 5f
        ojo.color = Color.WHITE
        boca.style = Paint.Style.STROKE
        boca.strokeWidth = 5f
        boca.strokeCap = Paint.Cap.ROUND
        boca.color = Color.WHITE
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val t = System.currentTimeMillis()
        if (t - ultimo > 3000) {
            humor = Mascota.humor(context)
            ultimo = t
        }
        val cx = width / 2f
        val cy = height / 2f
        val respira = 1f + 0.05f * Math.sin(t / 400.0).toFloat()
        val r = width * 0.30f * respira

        var c1 = 0xFF7DF9FF.toInt()
        var c2 = 0xFF0A3CCB.toInt()
        if (humor == "hambre") { c1 = 0xFFFFC27A.toInt(); c2 = 0xFFB34700.toInt() }
        if (humor == "sueno") { c1 = 0xFFC6A6FF.toInt(); c2 = 0xFF4B2A99.toInt() }
        if (humor == "triste") { c1 = 0xFFA9B8C9.toInt(); c2 = 0xFF3A4A5E.toInt() }

        cuerpo.shader = RadialGradient(cx - r / 3, cy - r / 3, r * 1.4f, c1, c2, Shader.TileMode.CLAMP)
        canvas.drawCircle(cx, cy, r, cuerpo)

        anillo.color = Color.argb(150, 255, 255, 255)
        canvas.drawCircle(cx, cy, r + 6f, anillo)

        // Parpadeo
        val parpadeo = Math.sin(t / 900.0) > 0.95
        val ojoR = r * 0.12f
        val ojoY = cy - r * 0.15f
        if (parpadeo) {
            boca.strokeWidth = 4f
            canvas.drawLine(cx - r * 0.3f, ojoY, cx - r * 0.1f, ojoY, boca)
            canvas.drawLine(cx + r * 0.1f, ojoY, cx + r * 0.3f, ojoY, boca)
        } else {
            canvas.drawCircle(cx - r * 0.2f, ojoY, ojoR, ojo)
            canvas.drawCircle(cx + r * 0.2f, ojoY, ojoR, ojo)
        }

        // Boca según humor
        boca.strokeWidth = 5f
        when (humor) {
            "feliz" -> canvas.drawArc(RectF(cx - r * 0.3f, cy, cx + r * 0.3f, cy + r * 0.4f), 0f, 180f, false, boca)
            "triste" -> canvas.drawArc(RectF(cx - r * 0.3f, cy + r * 0.1f, cx + r * 0.3f, cy + r * 0.5f), 180f, 180f, false, boca)
            "hambre" -> canvas.drawCircle(cx, cy + r * 0.2f, r * 0.15f, boca)
            "sueno" -> canvas.drawLine(cx - r * 0.2f, cy + r * 0.25f, cx + r * 0.2f, cy + r * 0.25f, boca)
        }
        invalidate()
    }
}
