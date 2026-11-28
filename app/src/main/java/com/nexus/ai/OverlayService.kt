package com.nexus.ai

import android.app.*
import android.content.*
import android.graphics.PixelFormat
import android.os.*
import android.view.*
import android.widget.*
import android.provider.Settings
import android.content.pm.ServiceInfo

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var orb: NexusOrb? = null

    override fun onCreate() {
        super.onCreate()

        val channel = NotificationChannel(
            "nexus_core",
            "NEXUS AI",
            NotificationManager.IMPORTANCE_LOW
        )

        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)

        val notification = Notification.Builder(this, "nexus_core")
            .setContentTitle("NEXUS 3D activo")
            .setContentText("Asistente flotante funcionando")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()

        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(
                10,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(10, notification)
        }

        if (Settings.canDrawOverlays(this)) {
            showOrb()
        }
    }

    private fun showOrb() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val view = NexusOrb(this)
        orb = view

        val params = WindowManager.LayoutParams(
            180,
            180,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.TOP or Gravity.START
        params.x = 40
        params.y = 250

        var downX = 0f
        var downY = 0f
        var moved = false
        view.setOnTouchListener(object : View.OnTouchListener {
            private var lastX = 0f
            private var lastY = 0f
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        lastX = event.rawX - params.x
                        lastY = event.rawY - params.y
                        downX = event.rawX
                        downY = event.rawY
                        moved = false
                    }
                    MotionEvent.ACTION_MOVE -> {
                        if (Math.abs(event.rawX - downX) > 12 || Math.abs(event.rawY - downY) > 12) moved = true
                        params.x = (event.rawX - lastX).toInt()
                        params.y = (event.rawY - lastY).toInt()
                        windowManager.updateViewLayout(view, params)
                    }
                    MotionEvent.ACTION_UP -> {
                        if (!moved) {
                            val i = Intent(this@OverlayService, ChatActivity::class.java)
                            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            startActivity(i)
                        }
                    }
                }
                return true
            }
        })

        windowManager.addView(view, params)
    }

    override fun onDestroy() {
        orb?.let {
            if (::windowManager.isInitialized) {
                windowManager.removeView(it)
            }
        }
        orb = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
