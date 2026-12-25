package com.example.accident_alert

import android.content.Intent
import android.os.Build
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {
    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, "accident")
            .setMethodCallHandler { call, result ->
                val prefs = getSharedPreferences("p", MODE_PRIVATE)
                val service = Intent(this, ShakeService::class.java)
                when (call.method) {
                    "load" -> result.success(prefs.getString("numbers", ""))
                    "cancel" -> { ShakeService.instance?.cancelAlert(); result.success(null) }
                    "stop" -> { stopService(service); result.success(null) }
                    "start" -> {
                        // Ask for any permission that is still missing
                        val needed = mutableListOf("android.permission.SEND_SMS",
                            "android.permission.ACCESS_FINE_LOCATION",
                            "android.permission.ACCESS_COARSE_LOCATION")
                        if (Build.VERSION.SDK_INT >= 33) needed.add("android.permission.POST_NOTIFICATIONS")
                        val missing = needed.filter { checkSelfPermission(it) != 0 }
                        if (missing.isNotEmpty()) {
                            requestPermissions(missing.toTypedArray(), 1)
                            result.error("x", "Allow permissions, then tap Save and start", null)
                        } else {
                            prefs.edit().putString("numbers", call.arguments as String).apply()
                            if (Build.VERSION.SDK_INT >= 26) startForegroundService(service)
                            else startService(service)
                            result.success(null)
                        }
                    }
                    else -> result.notImplemented()
                }
            }
    }
}
