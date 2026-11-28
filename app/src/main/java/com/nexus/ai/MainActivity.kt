package com.nexus.ai

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 80, 40, 40)
            setBackgroundColor(Color.rgb(7, 13, 30))
        }

        val title = TextView(this).apply {
            text = "NEXUS 3D"
            textSize = 32f
            setTextColor(Color.CYAN)
        }

        val description = TextView(this).apply {
            text = "Tu compañero inteligente Android"
            textSize = 16f
            setTextColor(Color.WHITE)
        }

        val start = Button(this).apply {
            text = "ACTIVAR NEXUS"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                } else {
                    if (Build.VERSION.SDK_INT >= 33 &&
                        checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED
                    ) {
                        requestPermissions(
                            arrayOf(Manifest.permission.POST_NOTIFICATIONS), 20
                        )
                    }

                    val service = Intent(
                        this@MainActivity,
                        OverlayService::class.java
                    )
                    startForegroundService(service)
                }
            }
        }

        layout.addView(title)
        layout.addView(description)
        layout.addView(start)

        setContentView(layout)
    }
}
