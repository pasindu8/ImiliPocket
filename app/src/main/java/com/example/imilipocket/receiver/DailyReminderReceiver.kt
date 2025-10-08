package com.example.imilipocket.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.imilipocket.util.NotificationHelper

class DailyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Send notification to remind user about their habits
        NotificationHelper.sendHabitReminder(context)
    }
}
