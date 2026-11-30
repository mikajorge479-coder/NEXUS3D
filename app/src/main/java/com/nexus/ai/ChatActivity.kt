package com.nexus.ai
import okhttp3.RequestBody.Companion.toRequestBody
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
class ChatActivity : AppCompatActivity() {
    private lateinit var cerebro: CerebroAprendizaje
    private val client = OkHttpClient()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)
        cerebro = CerebroAprendizaje(this)
        val input = findViewById<EditText>(R.id.inputMensaje)
        val btn = findViewById<Button>(R.id.btnEnviar)
        val txtRespuesta = findViewById<TextView>(R.id.txtRespuesta)
        btn.setOnClickListener {
            val msg = input.text.toString()
            if (msg.isNotEmpty()) {
                cerebro.aprenderDeInteraccion(msg); input.text.clear(); txtRespuesta.text = "Nexus pensando..."
                val JSON = "application/json; charset=utf-8".toMediaType()
                val apiKey = "TU_API_KEY_AQUI" // <-- PON TU API KEY REAL AQUÍ
                val body = JSONObject().apply {
                    put("model", "gpt-4o-mini")
                    put("messages", JSONArray().apply {
                        put(JSONObject().apply { put("role", "system"); put("content", cerebro.obtenerContexto()) })
                        put(JSONObject().apply { put("role", "user"); put("content", msg) })
                    })
                }
                val req = Request.Builder().url("https://api.openai.com/v1/chat/completions").addHeader("Authorization", "Bearer $apiKey").post(body.toString().toRequestBody(JSON)).build()
                client.newCall(req).enqueue(object : Callback {
                    override fun onFailure(call: Call, e: IOException) { runOnUiThread { txtRespuesta.text = "Error de red: Revisa tu conexión." } }
                    override fun onResponse(call: Call, response: Response) {
                        val resp = response.body?.string()
                        runOnUiThread {
                            try { txtRespuesta.text = JSONObject(resp ?: "").getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content") } 
                            catch (e: Exception) { txtRespuesta.text = "Error: API Key inválida o sin saldo." }
                        }
                    }
                })
            }
        }
    }
}
