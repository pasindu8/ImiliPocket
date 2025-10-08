package com.example.imilipocket.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.imilipocket.ui.MainActivity
import com.example.imilipocket.R
import java.text.NumberFormat
import java.util.Locale

class NotificationHelper(private val context: Context) {
    companion object {
        const val CHANNEL_ID = "habit_alerts"
        const val NOTIFICATION_ID = 1
        
        fun sendHabitReminder(context: Context) {
            val helper = NotificationHelper(context)
            helper.showHabitReminder()
        }
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val name = "Habit Reminders"
                val descriptionText = "Notifications for habit reminders"
                val importance = NotificationManager.IMPORTANCE_DEFAULT
                val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                    description = descriptionText
                }
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.createNotificationChannel(channel)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    fun showHabitReminder() {
        try {
            val title = "Don't forget your habits!"
            val message = "Track your daily habits to build consistency"

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify(NOTIFICATION_ID, notification)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun showGoalNotification(monthlyGoal: Int) {
        try {
            val title = "Goal Updated"
            val message = "Your monthly goal has been set to $monthlyGoal days"

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify(NOTIFICATION_ID, notification)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun showStreakAlert(habitName: String, streak: Int) {
        try {
            val title = when {
                streak >= 30 -> "Amazing! 🎉"
                streak >= 7 -> "Great Job! 🔥"
                streak >= 3 -> "Keep Going! 💪"
                else -> "Habit Reminder"
            }

            val message = when {
                streak >= 30 -> "$habitName: You've maintained a ${streak}-day streak!"
                streak >= 7 -> "$habitName: ${streak} days in a row! You're doing great!"
                streak >= 3 -> "$habitName: ${streak} days streak! Keep it up!"
                else -> "Don't forget to track your habit: $habitName"
            }

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify(NOTIFICATION_ID, notification)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun formatCurrency(amount: Double): String {
        return try {
            NumberFormat.getCurrencyInstance(Locale.getDefault()).format(amount)
        } catch (e: Exception) {
            e.printStackTrace()
            "$0.00"
        }
    }
    
    // Legacy method for compatibility
    fun showBudgetNotification(monthlyBudget: Double) {
        showGoalNotification(monthlyBudget.toInt())
    }
    
    fun showBudgetAlert(monthlyBudget: Double, monthlyExpenses: Double) {
        // Convert to habit tracking context
        val progress = if (monthlyBudget > 0) {
            (monthlyExpenses / monthlyBudget * 100).toInt()
        } else {
            0
        }
        showStreakAlert("Your Habits", progress)
    }
} 