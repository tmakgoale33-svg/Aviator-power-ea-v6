package com.aviatorpower.eav6

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : Activity() {
    // Replace with your HTTPS backend endpoint when it is deployed.
    private val apiUrl = "https://YOUR-BACKEND-DOMAIN.example/signals/latest"
    private lateinit var status: TextView
    private lateinit var signal: TextView
    private lateinit var details: TextView
    private lateinit var refresh: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(17,24,39)
        window.navigationBarColor = Color.rgb(17,24,39)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 24)
            setBackgroundColor(Color.rgb(17,24,39))
        }
        fun text(value: String, size: Float, color: Int, bold: Boolean = false) =
            TextView(this).apply {
                text = value; textSize = size; setTextColor(color)
                if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(0, 10, 0, 10)
            }

        layout.addView(text("✈  AVIATOR POWER EA V6", 24f, Color.WHITE, true))
        layout.addView(text("AI + Statistics  •  Balanced risk  •  Signals only", 14f, 0xFFB8C4D6.toInt()))
        status = text("STATUS: Waiting for online data", 15f, 0xFFFFD166.toInt(), true)
        layout.addView(status)
        signal = text("NO SIGNAL", 34f, Color.WHITE, true)
        signal.gravity = Gravity.CENTER
        layout.addView(signal)
        details = text("Connect a deployed HTTPS signal service to receive updates. Historical results cannot establish the next crash multiplier.", 16f, 0xFFB8C4D6.toInt())
        layout.addView(details)
        refresh = Button(this).apply {
            text = "CHECK FOR UPDATES"
            setOnClickListener { fetchSignal() }
        }
        layout.addView(refresh)
        layout.addView(text("Responsible use: Aviator outcomes are random. No signal can guarantee a win or reliably predict the next crash.", 13f, 0xFFFFD166.toInt()))
        setContentView(ScrollView(this).apply { addView(layout) })
    }

    private fun fetchSignal() {
        status.text = "STATUS: Checking online service…"
        refresh.isEnabled = false
        thread {
            var message = "Online signal service is not configured yet."
            var label = "NO SIGNAL"
            try {
                val connection = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"; connectTimeout = 8000; readTimeout = 8000
                }
                val code = connection.responseCode
                if (code in 200..299) {
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(body)
                    // Expected JSON: {"status":"observation","message":"..."}
                    label = json.optString("status", "OBSERVATION").uppercase()
                    message = json.optString("message", "No additional details.")
                } else message = "Signal service returned HTTP $code."
                connection.disconnect()
            } catch (e: Exception) {
                message = "Could not reach the signal service. Check the backend URL and internet connection."
            }
            runOnUiThread {
                signal.text = label
                details.text = message
                status.text = "STATUS: Update check finished"
                refresh.isEnabled = true
            }
        }
    }
}
