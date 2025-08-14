package com.example.alarmtest

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import java.text.SimpleDateFormat
import java.util.*

class MyReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        Log.d("MyReceiver", "Alarm triggered! Menjalankan fungsi...")
        executeTask(context)
    }

    @SuppressLint("ServiceCast")
    private fun executeTask(context: Context?) {
        if (context != null) {
            // Pembuatan notifikasi
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // Pastikan membuat channel di Android O dan lebih tinggi
            val channelId = "my_alarm_channel"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    channelId,
                    "Alarm Notifications",
                    NotificationManager.IMPORTANCE_DEFAULT
                )
                notificationManager.createNotificationChannel(channel)
            }

            // Membuat notifikasi
            val currentTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

            val notification = NotificationCompat.Builder(context, channelId)
                .setContentTitle("Alarm Triggered")
                .setContentText("Fungsi berjalan $currentTime")
                .setSmallIcon(R.drawable.ic_launcher_foreground) // Ganti dengan icon yang sesuai
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()

            // Menampilkan notifikasi
            notificationManager.notify(1, notification) // ID 1 untuk notifikasi
        }
    }
}
