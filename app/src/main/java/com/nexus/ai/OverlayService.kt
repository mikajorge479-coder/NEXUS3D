package com.nexus.ai

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.*
import android.widget.ImageView
import android.widget.Toast

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private lateinit var esferaView: View
    private lateinit var imagenEsfera: ImageView
    private lateinit var cerebro: CerebroAprendizaje

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        esferaView = LayoutInflater.from(this).inflate(R.layout.esfera_flotante, null)
        imagenEsfera = esferaView.findViewById(R.id.imgEsfera)
        
        cerebro = CerebroAprendizaje(this)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.END
            x = 50
            y = 200
        }

        windowManager.addView(esferaView, params)
        configurarInteraccion(esferaView, params)
    }

    private fun configurarInteraccion(view: View, params: WindowManager.LayoutParams) {
        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f
        var isDragging = false

        view.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x; initialY = params.y
                    initialTouchX = event.rawX; initialTouchY = event.rawY
                    isDragging = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    if (Math.abs(event.rawX - initialTouchX) > 15 || Math.abs(event.rawY - initialTouchY) > 15) {
                        isDragging = true
                        params.x = initialX + (event.rawX - initialTouchX).toInt()
                        params.y = initialY + (event.rawY - initialTouchY).toInt()
                        windowManager.updateViewLayout(view, params)
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!isDragging) {
                        val nivel = cerebro.obtenerNivelAprendizaje()
                        Toast.makeText(this, "Nexus Nivel $nivel. ¡Aprendiendo!", Toast.LENGTH_SHORT).show()
                        
                        // Abrir el Chat al tocar
                        val intent = Intent(this, ChatActivity::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        startActivity(intent)
                    }
                    true
                }
                else -> false
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::esferaView.isInitialized) windowManager.removeView(esferaView)
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
