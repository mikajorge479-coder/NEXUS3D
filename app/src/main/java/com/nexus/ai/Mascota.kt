package com.nexus.ai

import android.content.Context

object Mascota {
    private const val P = "nexus"

    fun actualizar(ctx: Context) {
        val p = ctx.getSharedPreferences(P, Context.MODE_PRIVATE)
        val ahora = System.currentTimeMillis()
        val t = p.getLong("m_t", 0L)
        if (t == 0L) {
            p.edit().putInt("m_comida", 80).putInt("m_animo", 80).putInt("m_energia", 80)
                .putInt("m_xp", 0).putLong("m_t", ahora).apply()
            return
        }
        val horas = (ahora - t) / 3600000.0
        if (horas < 0.01) return
        p.edit()
            .putInt("m_comida", maxOf(0, (p.getInt("m_comida", 80) - horas * 8).toInt()))
            .putInt("m_animo", maxOf(0, (p.getInt("m_animo", 80) - horas * 6).toInt()))
            .putInt("m_energia", maxOf(0, (p.getInt("m_energia", 80) - horas * 4).toInt()))
            .putLong("m_t", ahora)
            .apply()
    }

    fun sumar(ctx: Context, dComida: Int, dAnimo: Int, dEnergia: Int, dXp: Int) {
        actualizar(ctx)
        val p = ctx.getSharedPreferences(P, Context.MODE_PRIVATE)
        p.edit()
            .putInt("m_comida", (p.getInt("m_comida", 80) + dComida).coerceIn(0, 100))
            .putInt("m_animo", (p.getInt("m_animo", 80) + dAnimo).coerceIn(0, 100))
            .putInt("m_energia", (p.getInt("m_energia", 80) + dEnergia).coerceIn(0, 100))
            .putInt("m_xp", maxOf(0, p.getInt("m_xp", 0) + dXp))
            .apply()
    }

    private fun num(ctx: Context, k: String): Int =
        ctx.getSharedPreferences(P, Context.MODE_PRIVATE).getInt(k, 80)

    fun nivel(ctx: Context): Int =
        ctx.getSharedPreferences(P, Context.MODE_PRIVATE).getInt("m_xp", 0) / 50 + 1

    fun humor(ctx: Context): String {
        actualizar(ctx)
        val c = num(ctx, "m_comida")
        val a = num(ctx, "m_animo")
        val e = num(ctx, "m_energia")
        return if (c < 25) "hambre" else if (e < 20) "sueno" else if (a < 30) "triste" else "feliz"
    }

    fun resumen(ctx: Context): String =
        "Nivel " + nivel(ctx) + " | Comida " + num(ctx, "m_comida") +
            " | Animo " + num(ctx, "m_animo") + " | Energia " + num(ctx, "m_energia")
}
