package com.example.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.MainActivity
import com.example.R
import java.util.concurrent.TimeUnit

object BellisNotificationManager {
    const val CHANNEL_REMINDERS = "bellis_reminders"
    const val CHANNEL_DEALS = "bellis_deals"
    const val CHANNEL_ORDERS = "bellis_orders"

    private const val REMINDER_WORK_NAME = "bellis_periodic_meal_deal_reminders"
    private const val NOTIFICATION_ID_REMINDER = 1001
    private const val NOTIFICATION_ID_DEAL = 1002
    private const val NOTIFICATION_ID_ORDER_BASE = 2000

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_REMINDERS,
                    "Mealtime Order Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Gentle campus lunch, breakfast, and dinner reminders from Bellis Trips."
                },
                NotificationChannel(
                    CHANNEL_DEALS,
                    "Campus Deals & Promos",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Budget meal alerts and hot campus offers across Njoro hotels."
                },
                NotificationChannel(
                    CHANNEL_ORDERS,
                    "Order Delivery & Bellis Points",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Live delivery progress and Bellis Points reward updates."
                }
            )
            manager.createNotificationChannels(channels)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun schedulePeriodicReminders(context: Context) {
        ensureChannels(context)
        val request = PeriodicWorkRequestBuilder<BellisReminderWorker>(12, TimeUnit.HOURS)
            .setInitialDelay(4, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            REMINDER_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun cancelPeriodicReminders(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(REMINDER_WORK_NAME)
    }

    fun showMealReminder(context: Context, title: String, body: String): Boolean {
        return postNotification(
            context = context,
            channelId = CHANNEL_REMINDERS,
            notificationId = NOTIFICATION_ID_REMINDER,
            title = title,
            body = body
        )
    }

    fun showDealAlert(context: Context, title: String, body: String): Boolean {
        return postNotification(
            context = context,
            channelId = CHANNEL_DEALS,
            notificationId = NOTIFICATION_ID_DEAL,
            title = title,
            body = body
        )
    }

    fun showOrderStatusNotification(
        context: Context,
        orderId: Long,
        statusLabel: String,
        pointsAwarded: Int = 0
    ): Boolean {
        val ref = "BT-${orderId.toString().padStart(4, '0')}"
        val title = if (pointsAwarded > 0) {
            "$ref Delivered · +$pointsAwarded Bellis Points!"
        } else {
            "Order $ref · $statusLabel"
        }
        val body = if (pointsAwarded > 0) {
            "Your delivery is complete and +$pointsAwarded Bellis Points were added to your account."
        } else {
            "Status updated to $statusLabel. Tap to track your order in Bellis Trips."
        }
        return postNotification(
            context = context,
            channelId = CHANNEL_ORDERS,
            notificationId = NOTIFICATION_ID_ORDER_BASE + (orderId % 500).toInt(),
            title = title,
            body = body
        )
    }

    @SuppressLint("MissingPermission")
    private fun postNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String
    ): Boolean {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return false

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_bellis)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(
                if (channelId == CHANNEL_REMINDERS) NotificationCompat.PRIORITY_DEFAULT
                else NotificationCompat.PRIORITY_HIGH
            )
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
        return true
    }
}
