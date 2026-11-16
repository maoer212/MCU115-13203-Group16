package com.example.myapplication

import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import android.widget.Toast
import kotlinx.coroutines.*

class TimerService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var countdownJob: Job? = null
    private var remainingSeconds = 1500 // 25 minutes = 1500 seconds

    private val systemReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_ON -> {
                    val mins = remainingSeconds / 60
                    Toast.makeText(
                        applicationContext,
                        "Focus Reminder: $mins mins remaining!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                Intent.ACTION_HEADSET_PLUG -> {
                    val state = intent.getIntExtra("state", -1)
                    val message = if (state == 1) "Headset plugged in: Focus ambient sound resumed" else "Headset unplugged: Focus paused"
                    Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_HEADSET_PLUG)
        }
        registerReceiver(systemReceiver, filter)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (countdownJob == null || !countdownJob!!.isActive) {
            startCountdown()
        }
        return START_NOT_STICKY
    }

    private fun startCountdown() {
        countdownJob = serviceScope.launch {
            // Send initial update immediately
            val initialIntent = Intent("com.example.myapplication.TIMER_UPDATE").apply {
                setPackage(packageName)
                putExtra("remaining_seconds", remainingSeconds)
            }
            sendBroadcast(initialIntent)

            while (remainingSeconds > 0) {
                delay(1000L)
                remainingSeconds--

                val broadcastIntent = Intent("com.example.myapplication.TIMER_UPDATE").apply {
                    setPackage(packageName)
                    putExtra("remaining_seconds", remainingSeconds)
                }
                sendBroadcast(broadcastIntent)

                if (remainingSeconds <= 0) {
                    // Timer finished, launch FinishActivity
                    val finishIntent = Intent(applicationContext, FinishActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    }
                    startActivity(finishIntent)
                    stopSelf()
                    break
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        try {
            unregisterReceiver(systemReceiver)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
