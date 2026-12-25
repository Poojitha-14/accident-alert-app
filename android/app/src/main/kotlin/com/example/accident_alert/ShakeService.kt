package com.example.accident_alert

import android.app.*
import android.content.Intent
import android.hardware.*
import android.location.*
import android.os.*
import android.telephony.SmsManager
import kotlin.math.abs
import kotlin.math.sqrt

// Runs in the background, even when the phone is locked
class ShakeService : Service(), SensorEventListener {
    companion object { var instance: ShakeService? = null }

    private val handler = Handler(Looper.getMainLooper())
    private var impactTime = 0L
    private var countdown = false
    private var location: Location? = null
    private var wakeLock: PowerManager.WakeLock? = null

    private val sendAlert = Runnable { sendSms() }
    private val noMovement = Runnable {
        countdown = true
        show("No movement. SMS in 10 seconds")
        (getSystemService(VIBRATOR_SERVICE) as Vibrator).vibrate(1500)
        handler.postDelayed(sendAlert, 10000)
    }
    private val gps = object : LocationListener {
        override fun onLocationChanged(l: Location) { location = l }
        override fun onStatusChanged(p: String?, s: Int, e: Bundle?) {}
        override fun onProviderEnabled(p: String) {}
        override fun onProviderDisabled(p: String) {}
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        instance = this
        if (Build.VERSION.SDK_INT >= 26) getSystemService(NotificationManager::class.java)
            .createNotificationChannel(NotificationChannel("a", "Alerts", NotificationManager.IMPORTANCE_HIGH))
        startForeground(1, note("Monitoring for accidents"))
        // Keep the phone awake enough to read the sensor
        wakeLock = (getSystemService(POWER_SERVICE) as PowerManager)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "accident:wake").apply { acquire() }
        val sensors = getSystemService(SENSOR_SERVICE) as SensorManager
        sensors.registerListener(this, sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
            SensorManager.SENSOR_DELAY_GAME)
        try {
            val manager = getSystemService(LOCATION_SERVICE) as LocationManager
            for (p in manager.getProviders(true)) {
                location = location ?: manager.getLastKnownLocation(p)
                manager.requestLocationUpdates(p, 10000L, 10f, gps)
            }
        } catch (e: SecurityException) { }
    }

    // Impact, then no movement, then countdown
    override fun onSensorChanged(event: SensorEvent) {
        if (countdown) return
        val (x, y, z) = event.values
        val force = sqrt(x * x + y * y + z * z) / 9.81f
        val now = SystemClock.elapsedRealtime()
        if (impactTime == 0L) {
            if (force >= 3f) {
                impactTime = now
                show("Impact detected. Checking movement")
                handler.postDelayed(noMovement, 12000)
            }
        } else if (now - impactTime > 2000 && abs(force - 1f) > 0.3f) {
            cancelAlert() // the person is moving
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    fun cancelAlert() {
        handler.removeCallbacks(noMovement)
        handler.removeCallbacks(sendAlert)
        impactTime = 0L
        countdown = false
        show("Monitoring for accidents")
    }

    private fun sendSms() {
        var text = "Possible accident. Please call me."
        location?.let { text += " https://maps.google.com/?q=${it.latitude},${it.longitude}" }
        val sms = if (Build.VERSION.SDK_INT >= 31) getSystemService(SmsManager::class.java)
            else SmsManager.getDefault()
        val numbers = getSharedPreferences("p", MODE_PRIVATE).getString("numbers", "")!!
        for (n in numbers.split(",").map { it.trim() }.filter { it.isNotEmpty() }) {
            try {
                sms.sendMultipartTextMessage(n, null, sms.divideMessage(text), null, null)
            } catch (e: Exception) { }
        }
        cancelAlert() // go back to monitoring
        show("Alert SMS requested")
    }

    // The notification, with an "I am safe" button during the countdown
    private fun note(text: String): Notification {
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, "a")
            else Notification.Builder(this)
        builder.setContentTitle("Accident Alert").setContentText(text)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
        if (countdown) {
            val safe = PendingIntent.getService(this, 0,
                Intent(this, javaClass).setAction("safe"), PendingIntent.FLAG_IMMUTABLE)
            builder.addAction(Notification.Action.Builder(null, "I am safe", safe).build())
        }
        return builder.build()
    }

    private fun show(text: String) =
        getSystemService(NotificationManager::class.java).notify(1, note(text))

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "safe") cancelAlert()
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        (getSystemService(SENSOR_SERVICE) as SensorManager).unregisterListener(this)
        (getSystemService(LOCATION_SERVICE) as LocationManager).removeUpdates(gps)
        wakeLock?.release()
        instance = null
        super.onDestroy()
    }
}
