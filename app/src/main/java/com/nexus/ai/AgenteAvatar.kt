package com.nexus.ai

import android.os.Handler
import android.os.Looper
import kotlin.random.Random

// Estados de ánimo de NEXUS
enum class EstadoAnimo {
    FELIZ, ABURRIDO, PENSANDO, DURMIENDO, ALERTA
}

class AgenteAvatar(private val onEstadoCambiado: (EstadoAnimo) -> Unit) {
    
    var estadoActual = EstadoAnimo.FELIZ
        private set
        
    var energia = 100
        private set
        
    private val handler = Handler(Looper.getMainLooper())
    private var interacciones = 0

    // El "latido" del Tamagotchi (se ejecuta cada 30 segundos)
    private val latidoRunnable = object : Runnable {
        override fun run() {
            // La energía baja con el tiempo
            if (energia > 0) energia -= 2
            
            // Toma decisiones autónomas
            when {
                energia <= 20 -> cambiarEstado(EstadoAnimo.DURMIENDO)
                interacciones == 0 -> cambiarEstado(EstadoAnimo.ABURRIDO)
                energia > 50 -> cambiarEstado(EstadoAnimo.FELIZ)
            }
            handler.postDelayed(this, 30000) // 30 segundos
        }
    }

    fun iniciarCicloDeVida() {
        handler.post(latidoRunnable)
    }

    fun detenerCicloDeVida() {
        handler.removeCallbacks(latidoRunnable)
    }

    // Cuando el usuario lo toca o le habla
    fun interactuar() {
        interacciones++
        energia = (energia + 10).coerceAtMost(100)
        cambiarEstado(EstadoAnimo.FELIZ)
        
        // Después de 10 segundos sin interacción, se vuelve a aburrir
        handler.postDelayed({
            interacciones--
            if (interacciones <= 0) cambiarEstado(EstadoAnimo.ABURRIDO)
        }, 10000)
    }

    // Cuando la IA está procesando algo
    fun pensar() {
        cambiarEstado(EstadoAnimo.PENSANDO)
    }

    private fun cambiarEstado(nuevoEstado: EstadoAnimo) {
        if (estadoActual != nuevoEstado) {
            estadoActual = nuevoEstado
            onEstadoCambiado(nuevoEstado)
        }
    }
}
