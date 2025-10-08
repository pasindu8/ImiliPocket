package com.example.imilipocket.service

import android.app.Service
import android.content.Intent
import android.os.IBinder

class BudgetNotificationService : Service() {
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Check habit goals and send notifications if needed
        return START_STICKY
    }
}
