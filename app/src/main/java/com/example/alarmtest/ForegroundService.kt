package com.example.alarmtest

import android.annotation.SuppressLint
import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import java.util.*

class ForegroundService : Service() {

    override fun onCreate() {
        super.onCreate()
        startForeground(1, createNotification())
        scheduleTask()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    @SuppressLint("ScheduleExactAlarm")
    private fun scheduleTask() {

        /*
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 10) // Set waktu eksekusi (14:30)
            set(Calendar.MINUTE, 26)
            set(Calendar.SECOND, 0)

            // Jika waktu yang ditetapkan sudah lewat, jadwalkan untuk hari berikutnya
            if (timeInMillis < System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        */

        val calendar = Calendar.getInstance().apply {
            // add(Calendar.MINUTE, 1) // 1 menit
            add(Calendar.SECOND, 30) // Tambahkan 30 detik dari waktu sekarang
        }

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, MyReceiver::class.java)

        // FIX: Tambahkan FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getBroadcast(
            this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // FIX: Gunakan setExactAndAllowWhileIdle() untuk Android 23+ agar bisa tetap berjalan saat Doze Mode
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
        }
    }

    private fun createNotification(): Notification {
        val channelId = "foreground_service_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Foreground Service",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Foreground Service Running")
            .setContentText("Menunggu waktu eksekusi...")
            .setSmallIcon(R.drawable.ic_launcher_background)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}
