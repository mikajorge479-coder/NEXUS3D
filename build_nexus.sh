#!/bin/bash
echo "🚀 Iniciando Regeneración y Mejora de NEXUS 3D..."

# 1. Limpiar archivos viejos y crear estructura
rm -f app/src/main/java/com/nexus/ai/ChatActivity.kt2
mkdir -p app/src/main/java/com/nexus/ai
mkdir -p app/src/main/res/layout
mkdir -p .github/workflows

# 2. Asegurar dependencias en build.gradle.kts
if ! grep -q "okhttp" app/build.gradle.kts; then
  sed -i '/dependencies {/a \    implementation("com.squareup.okhttp3:okhttp:4.12.0")' app/build.gradle.kts
fi

# 3. Generar Workflow de GitHub Actions
cat << 'YAML' > .github/workflows/build.yml
name: NEXUS Android APK
on: [push, workflow_dispatch]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
      - name: Dar permisos a Gradlew
        run: chmod +x ./gradlew
      - name: Build APK
        run: ./gradlew assembleDebug --stacktrace
      - name: Subir APK
        uses: actions/upload-artifact@v4
        with:
          name: NEXUS-3D-APK
          path: app/build/outputs/apk/debug/app-debug.apk
YAML

# 4. MainActivity (Mejorada)
cat << 'KOTLIN' > app/src/main/java/com/nexus/ai/MainActivity.kt
package com.nexus.ai
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val btnActivar = findViewById<Button>(R.id.btnActivar)
        btnActivar.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                startActivity(intent)
            } else {
                startService(Intent(this, OverlayService::class.java))
            }
        }
    }
}
KOTLIN

# 5. Cerebro de ML (Optimizado)
cat << 'KOTLIN' > app/src/main/java/com/nexus/ai/CerebroAprendizaje.kt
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
        return "Contexto del usuario: Habla de ${palabras.take(5).joinToString(", ") { it.first }}."
    }
    fun obtenerNivel(): Int = prefs.getInt("nivel", 1)
}
KOTLIN

# 6. OverlayService (Con animación de giro)
cat << 'KOTLIN' > app/src/main/java/com/nexus/ai/OverlayService.kt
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
KOTLIN

# 7. ChatActivity (Con manejo de errores)
cat << 'KOTLIN' > app/src/main/java/com/nexus/ai/ChatActivity.kt
package com.nexus.ai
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
KOTLIN

# 8. Layouts
cat << 'XML' > app/src/main/res/layout/activity_main.xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent" android:layout_height="match_parent"
    android:orientation="vertical" android:gravity="center" android:background="#0B132B">
    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content"
        android:text="NEXUS 3D" android:textColor="#00FFFF" android:textSize="32sp" android:textStyle="bold"/>
    <Button android:id="@+id/btnActivar" android:layout_width="wrap_content" android:layout_height="wrap_content"
        android:text="ACTIVAR NEXUS" android:layout_marginTop="24dp"/>
</LinearLayout>
XML

cat << 'XML' > app/src/main/res/layout/esfera_flotante.xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="wrap_content" android:layout_height="wrap_content">
    <ImageView android:id="@+id/imgEsfera" android:layout_width="80dp" android:layout_height="80dp" android:src="@drawable/ic_launcher_foreground" />
</FrameLayout>
XML

cat << 'XML' > app/src/main/res/layout/activity_chat.xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent" android:layout_height="match_parent" android:orientation="vertical" android:padding="16dp" android:background="#0B132B">
    <TextView android:id="@+id/txtRespuesta" android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1" android:text="Esperando..." android:textColor="#FFFFFF" android:textSize="16sp" />
    <EditText android:id="@+id/inputMensaje" android:layout_width="match_parent" android:layout_height="wrap_content" android:hint="Escribe a NEXUS..." android:textColor="#FFFFFF" android:textColorHint="#888888" />
    <Button android:id="@+id/btnEnviar" android:layout_width="match_parent" android:layout_height="wrap_content" android:text="ENVIAR" />
</LinearLayout>
XML

# 9. AndroidManifest.xml
cat << 'XML' > app/src/main/AndroidManifest.xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <uses-permission android:name="android.permission.SYSTEM_ALERT_WINDOW" />
    <uses-permission android:name="android.permission.INTERNET" />
    <application
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="NEXUS 3D"
        android:theme="@style/Theme.AppCompat.NoActionBar">
        <activity android:name=".MainActivity" android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
        <activity android:name=".ChatActivity" android:exported="false" />
        <service android:name=".OverlayService" android:exported="false" />
    </application>
</manifest>
XML

# 10. Arreglar Gradlew
chmod +x gradlew
git update-index --chmod=+x gradlew

echo "✅ Mejoras aplicadas con éxito."
