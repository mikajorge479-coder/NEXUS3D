package com.nexus.ai

import android.content.Context
import android.util.Log
import okhttp3.*
import okio.ByteString
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class NexusSocket(private val context: Context) {
    private val client = OkHttpClient.Builder()
        .readTimeout(0, TimeUnit.MILLISECONDS) // Sin timeout para WebSockets
        .build()
    
    private var webSocket: WebSocket? = null
    private val URL = "ws://127.0.0.1:8000/ws" // Servidor en Termux

    fun conectar(onMensajeRecibido: (String) -> Unit) {
        val request = Request.Builder().url(URL).build()
        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d("NEXUS", "Conectado al cerebro en tiempo real")
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    val json = JSONObject(text)
                    val tipo = json.optString("tipo")
                    val mensaje = json.optString("mensaje")

                    if (tipo == "hablar") {
                        // La criatura responde
                        onMensajeRecibido(mensaje)
                        Mascota.sumar(context, 5, 10, 0, 2) // Alimentar al hablar
                    } else if (tipo == "aprendizaje") {
                        // ¡Aprendió algo nuevo mientras no mirabas!
                        Notificador.nuevoConocimiento(context, mensaje)
                        Mascota.sumar(context, 0, 15, -10, 20)
                    }
                } catch (e: Exception) {
                    Log.e("NEXUS", "Error parseando mensaje", e)
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e("NEXUS", "Desconectado del cerebro", t)
            }
        })
    }

    fun enviarTexto(texto: String) {
        val json = JSONObject().apply {
            put("accion", "hablar")
            put("texto", texto)
        }
        webSocket?.send(json.toString())
    }

    fun desconectar() {
        webSocket?.close(1000, "Cerrando")
        webSocket = null
    }
}
