package com.example.saferoute

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.widget.Toast
import androidx.core.app.NotificationCompat

class SOSService : Service() {

    private lateinit var prefs: SharedPreferences

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        createNotification()

        prefs = getSharedPreferences("contacts", MODE_PRIVATE)
        val locationHelper = LocationHelper(this)
        val location = locationHelper.getLocation()
        val smsHelper = SMSHelper(this)

        if (location != null) {
            val yourName = prefs.getString("yourName", "Someone")
            val message = "🚨 SOS Alert! $yourName needs help. My location: https://maps.google.com/?q=${location.latitude},${location.longitude}"

            val contacts = listOf(
                prefs.getString("c1_phone", ""),
                prefs.getString("c2_phone", ""),
                prefs.getString("c3_phone", "")
            ).filter { it?.isNotEmpty() == true }

            var sentCount = 0
            for (contact in contacts) {
                if (smsHelper.sendSMS(contact!!, message)) {
                    sentCount++
                }
            }

            val confirmationMessage = "SOS sent to $sentCount of ${contacts.size} contacts."
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(this, confirmationMessage, Toast.LENGTH_LONG).show()
            }
        }

        return START_NOT_STICKY
    }

    private fun createNotification() {
        val channelId = "safety_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "SafeRoute", NotificationManager.IMPORTANCE_LOW)
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("SafeRoute Active")
            .setContentText("Your safety mode is ON")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .build()

        startForeground(1, notification)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}