package com.nexus.ai

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var socket: NexusSocket
    private var tts: TextToSpeech? = null
    private lateinit var orb: NexusOrb

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 1. Inicializar Voz (TTS)
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.getDefault()
            }
        }

        // 2. Crear la interfaz visual básica (Esfera + Botón + Texto)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        orb = NexusOrb(this)
        layout.addView(orb, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 600
        ))

        val inputTexto = EditText(this).apply {
            hint = "Escríbele a NEXUS..."
        }
        layout.addView(inputTexto)

        val botonEnviar = Button(this).apply {
            text = "Hablar con NEXUS"
        }
        layout.addView(botonEnviar)

        setContentView(layout)

        // 3. Conectar el Socket en Tiempo Real
        socket = NexusSocket(this)
        socket.conectar { respuesta ->
            // Esto se ejecuta cuando Termux (Python) responde
            runOnUiThread {
                // Hacer que la esfera hable (podrías animarla aquí)
                tts?.speak(respuesta, TextToSpeech.QUEUE_FLUSH, null, "nexus")
            }
        }

        // 4. Acción del Botón
        botonEnviar.setOnClickListener {
            val texto = inputTexto.text.toString()
            if (texto.isNotEmpty()) {
                enviarMensajeAlBebe(texto)
                inputTexto.text.clear()
            }
        }
    }

    // La función que te daba error, ahora está dentro del archivo correcto
    fun enviarMensajeAlBebe(texto: String) {
        socket.enviarTexto(texto)
    }

    override fun onDestroy() {
        super.onDestroy()
        socket.desconectar()
        tts?.stop()
        tts?.shutdown()
    }
}
