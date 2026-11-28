package com.nexus.ai
import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject
class CerebroAprendizaje(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("nexus_brain", Context.MODE_PRIVATE)
    fun aprenderDeInteraccion(textoUsuario: String) {
        val palabras = textoUsuario.lowercase().split(" ", ",", ".", "?", "!").filter { it.length > 3 }
        val memoria = JSONObject(prefs.getString("memoria", "{}") ?: "{}")
        for (palabra in palabras) { memoria.put(palabra, memoria.optInt(palabra, 0) + 1) }
        val nivel = prefs.getInt("nivel", 1) + 1
        prefs.edit().putString("memoria", memoria.toString()).putInt("nivel", nivel).apply()
    }
    fun obtenerContexto(): String {
        val memoria = JSONObject(prefs.getString("memoria", "{}") ?: "{}")
        val palabras = mutableListOf<Pair<String, Int>>()
        val keys = memoria.keys()
        while (keys.hasNext()) { val k = keys.next(); palabras.add(Pair(k, memoria.getInt(k))) }
        palabras.sortByDescending { it.second }
        val top = palabras.take(5).joinToString(", ") { it.first }
        return "Contexto del usuario: Habla de $top. Responde acorde."
    }
    fun obtenerNivel(): Int = prefs.getInt("nivel", 1)
}
