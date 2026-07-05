package com.focusfence.app

import android.app.Activity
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

        val btnUsage = findViewById<Button>(R.id.btn_usage)
        val btnOverlay = findViewById<Button>(R.id.btn_overlay)
        val btnStart = findViewById<Button>(R.id.btn_start)
        val btnStop = findViewById<Button>(R.id.btn_stop)

        btnUsage.setOnClickListener {
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }

        btnOverlay.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                startActivity(intent)
            }
        }

        btnStart.setOnClickListener {
            val intent = Intent(this, MonitorService::class.java)
            intent.action = MonitorService.ACTION_START
            startService(intent)
        }

        btnStop.setOnClickListener {
            val intent = Intent(this, MonitorService::class.java)
            intent.action = MonitorService.ACTION_STOP
            startService(intent)
        }
    }
}
