package com.example.myapplication

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            Toast.makeText(
                context,
                "Smart Pomodoro: Device rebooted. Ready for your daily focus session!",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
