package com.nexus.ai
import android.animation.ObjectAnimator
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
    private lateinit var cerebro: CerebroAprendizaje
    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        esferaView = LayoutInflater.from(this).inflate(R.layout.esfera_flotante, null)
        cerebro = CerebroAprendizaje(this)
        
        // Animación de giro continuo
        val imgEsfera = esferaView.findViewById<ImageView>(R.id.imgEsfera)
        val anim = ObjectAnimator.ofFloat(imgEsfera, "rotation", 0f, 360f).apply {
            duration = 4000; repeatCount = ObjectAnimator.INFINITE
        }
        anim.start()

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.BOTTOM or Gravity.END; x = 50; y = 200 }
        windowManager.addView(esferaView, params)
        
        var initX = 0; var initY = 0; var touchX = 0f; var touchY = 0f; var isDragging = false
        esferaView.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> { initX = params.x; initY = params.y; touchX = event.rawX; touchY = event.rawY; isDragging = false; true }
                MotionEvent.ACTION_MOVE -> {
                    if (Math.abs(event.rawX - touchX) > 15 || Math.abs(event.rawY - touchY) > 15) {
                        isDragging = true; params.x = initX + (event.rawX - touchX).toInt(); params.y = initY + (event.rawY - touchY).toInt(); windowManager.updateViewLayout(esferaView, params)
                    }; true
                }
                MotionEvent.ACTION_UP -> {
                    if (!isDragging) {
                        Toast.makeText(this, "Nexus Nivel ${cerebro.obtenerNivel()}", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this, ChatActivity::class.java); intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(intent)
                    }; true
                }
                else -> false
            }
        }
    }
    override fun onDestroy() { super.onDestroy(); if (::esferaView.isInitialized) windowManager.removeView(esferaView) }
    override fun onBind(intent: Intent?): IBinder? = null
}
