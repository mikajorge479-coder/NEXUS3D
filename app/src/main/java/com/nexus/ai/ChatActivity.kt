package com.nexus.ai

import android.app.Activity
import android.os.Bundle
import android.text.InputType
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class ChatActivity : Activity() {

    private lateinit var salida: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("nexus", MODE_PRIVATE)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(32, 80, 32, 32)
        root.setBackgroundColor(0xFF0A0F1C.toInt())

        val claveBox = EditText(this)
        claveBox.hint = "API key (solo se guarda en este telefono)"
        claveBox.setText(prefs.getString("key", ""))
        claveBox.setTextColor(0xFFFFFFFF.toInt())
        claveBox.setHintTextColor(0xFF888888.toInt())
        claveBox.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD

        val entrada = EditText(this)
        entrada.hint = "Escribe a NEXUS..."
        entrada.setTextColor(0xFFFFFFFF.toInt())
        entrada.setHintTextColor(0xFF888888.toInt())

        val enviar = Button(this)
        enviar.text = "Enviar"

        salida = TextView(this)
        salida.setTextColor(0xFF7DF9FF.toInt())
        salida.textSize = 16f

        val scroll = ScrollView(this)
        scroll.addView(salida)

        root.addView(claveBox)
        root.addView(entrada)
        root.addView(enviar)
        root.addView(scroll)
        setContentView(root)

        enviar.setOnClickListener {
            val clave = claveBox.text.toString().trim()
            val pregunta = entrada.text.toString().trim()
            if (clave.isEmpty() || pregunta.isEmpty()) {
                salida.text = "Falta la API key o tu mensaje."
                return@setOnClickListener
            }
            prefs.edit().putString("key", clave).apply()
            salida.text = "Pensando..."
            thread {
                val r = preguntar(clave, pregunta)
                runOnUiThread { salida.text = r }
            }
        }
    }

    private fun preguntar(clave: String, pregunta: String): String {
        return try {
            val conn = URL("https://api.anthropic.com/v1/messages").openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.connectTimeout = 15000
            conn.readTimeout = 60000
            conn.setRequestProperty("content-type", "application/json")
            conn.setRequestProperty("x-api-key", clave)
            conn.setRequestProperty("anthropic-version", "2023-06-01")
            conn.doOutput = true

            val msg = JSONObject().put("role", "user").put("content", pregunta)
            val body = JSONObject()
                .put("model", "claude-sonnet-5-5")
                .put("max_tokens", 1000)
                .put("messages", JSONArray().put(msg))
            conn.outputStream.use { it.write(body.toString().toByteArray()) }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val texto = stream.bufferedReader().readText()
            if (code !in 200..299) return "Error $code: $texto"

            val arr = JSONObject(texto).getJSONArray("content")
            val sb = StringBuilder()
            for (i in 0 until arr.length()) {
                val b = arr.getJSONObject(i)
                if (b.optString("type") == "text") sb.append(b.getString("text"))
            }
            sb.toString()
        } catch (e: Exception) {
            "Error: " + e.message
        }
    }
}
