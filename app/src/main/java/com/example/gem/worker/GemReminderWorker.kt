package com.example.gem.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.*
import com.example.gem.MainActivity
import com.example.gem.R
import com.example.gem.data.db.GemDatabase
import java.util.Calendar
import java.util.concurrent.TimeUnit

class GemReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = GemDatabase.getInstance(applicationContext)
        val latest = db.analysisDao().getLatest()

        val title = "GEM — Miesięczna analiza"
        val body = if (latest != null) {
            "Ostatnia rekomendacja: ${latest.recommendation} (${latest.analysisMonth})"
        } else {
            "Czas uruchomić analizę GEM na nowy miesiąc!"
        }

        showNotification(title, body)
        scheduleMonthlyReminder(applicationContext)
        return Result.success()
    }

    private fun showNotification(title: String, body: String) {
        val channelId = CHANNEL_ID
        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(
                NotificationChannel(channelId, "Miesięczne przypomnienie GEM",
                    NotificationManager.IMPORTANCE_DEFAULT)
            )
        }

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pi = PendingIntent.getActivity(
            applicationContext, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()

        nm.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        const val CHANNEL_ID = "gem_monthly_reminder"
        const val NOTIFICATION_ID = 1001
        const val WORK_NAME = "gem_monthly_reminder"
    }
}

fun scheduleMonthlyReminder(context: Context) {
    val now = Calendar.getInstance()
    val next = Calendar.getInstance().apply {
        add(Calendar.MONTH, 1)
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 9)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val delayMs = next.timeInMillis - now.timeInMillis

    val request = OneTimeWorkRequestBuilder<GemReminderWorker>()
        .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
        .setConstraints(
            Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
        )
        .addTag(GemReminderWorker.WORK_NAME)
        .build()

    WorkManager.getInstance(context).enqueueUniqueWork(
        GemReminderWorker.WORK_NAME,
        ExistingWorkPolicy.KEEP,
        request
    )
}
