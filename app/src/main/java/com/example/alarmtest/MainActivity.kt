package com.example.alarmtest

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import android.os.Build
import android.app.AlarmManager
import android.content.Context
import android.provider.Settings
import android.net.Uri
import android.content.SharedPreferences

class MainActivity : ComponentActivity() {

    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Cek izin saat aplikasi pertama kali dijalankan
        checkExactAlarmPermission()

        sharedPreferences = getSharedPreferences("ServicePrefs", Context.MODE_PRIVATE)

        setContent {
            ForegroundServiceApp()
        }
    }

    @Composable
    fun ForegroundServiceApp() {

        // Ambil status layanan dari SharedPreferences
        val isServiceRunning = remember {
            mutableStateOf(isServiceRunning(sharedPreferences))
        }

        MaterialTheme {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                if (isServiceRunning.value) {
                    Button(onClick = {
                        stopForegroundService()
                        isServiceRunning.value = false
                    }) {
                        Text("Stop Service")
                    }
                } else {
                    Button(onClick = {
                        startForegroundService()
                        isServiceRunning.value = true
                    }) {
                        Text("Start Service")
                    }
                }

            }
        }
    }

    private fun startForegroundService() {
        val serviceIntent = Intent(this, ForegroundService::class.java)
        startService(serviceIntent)

        // Simpan status layanan ke SharedPreferences
        sharedPreferences.edit().putBoolean("isServiceRunning", true).apply()
    }

    private fun stopForegroundService() {
        val serviceIntent = Intent(this, ForegroundService::class.java)
        stopService(serviceIntent)

        // Simpan status layanan ke SharedPreferences
        sharedPreferences.edit().putBoolean("isServiceRunning", false).apply()
    }

    private fun checkExactAlarmPermission() {

        // Cek untuk izin POST_NOTIFICATIONS di Android 13+
        /*
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                // Jika izin belum diberikan, arahkan pengguna untuk memberikan izin
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:$packageName")
                }
                startActivity(intent) // Arahkan pengguna ke Pengaturan aplikasi untuk mengaktifkan izin POST_NOTIFICATIONS
            }
        }
        */

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(AlarmManager::class.java)

            // Mengecek izin untuk Alarm yang tepat
            if (!alarmManager.canScheduleExactAlarms()) {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                    data = Uri.parse("package:$packageName")
                }
                startActivity(intent) // Mengarahkan pengguna ke pengaturan untuk mengaktifkan izin Alarm
            }
        }
    }

    private fun isServiceRunning(sharedPreferences: SharedPreferences): Boolean {
        return sharedPreferences.getBoolean("isServiceRunning", false)
    }
}