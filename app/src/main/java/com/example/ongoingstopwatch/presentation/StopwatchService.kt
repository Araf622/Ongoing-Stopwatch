package com.example.stopwatch

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import androidx.wear.ongoing.OngoingActivity
import androidx.wear.ongoing.Status
import com.example.ongoingstopwatch.R
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class StopwatchService : LifecycleService() {

    var elapsedSeconds = 0L
        private set
    private var running = false
    private var stopwatchJob: Job? = null

    private lateinit var notificationManager: NotificationManager
    private var ongoingActivity: OngoingActivity? = null
    private val localBinder = LocalBinder()

    inner class LocalBinder : Binder() {
        val service: StopwatchService get() = this@StopwatchService
    }

    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channel = NotificationChannel(
            "stopwatch_channel",
            "Stopwatch",
            NotificationManager.IMPORTANCE_LOW
        )
        notificationManager.createNotificationChannel(channel)
    }

    override fun onBind(intent: Intent): IBinder {
        super.onBind(intent)
        stopForeground(STOP_FOREGROUND_REMOVE)
        return localBinder
    }

    fun startStopwatch() {
        if (running) return
        running = true
        stopwatchJob = lifecycleScope.launch {
            while (running) {
                delay(1000)
                elapsedSeconds++
                updateNotification()
            }
        }
        startForegroundService()
    }

    fun pauseStopwatch() {
        running = false
        stopwatchJob?.cancel()
        updateNotification()
    }

    fun stopStopwatch() {
        running = false
        stopwatchJob?.cancel()
        elapsedSeconds = 0
        stopForeground(true)
        ongoingActivity = null
    }

    private fun startForegroundService() {
        val notification = buildNotification()
        startForeground(1, notification)
    }

    private fun updateNotification() {
        notificationManager.notify(1, buildNotification())
    }

    private fun buildNotification(): Notification {
        val formattedTime = String.format(
            "%02d:%02d:%02d",
            elapsedSeconds / 3600,
            (elapsedSeconds % 3600) / 60,
            elapsedSeconds % 60
        )

        val builder = NotificationCompat.Builder(this, "stopwatch_channel")
            .setContentTitle("Stopwatch")
            .setContentText(formattedTime)
            .setSmallIcon(R.drawable.splash_icon)
            .setOngoing(true)

        // OngoingActivity for watch face
        val status = Status.Builder().addTemplate(formattedTime).build()
        ongoingActivity = OngoingActivity.Builder(applicationContext, 1, builder)
            .setStatus(status)
            .build()
        ongoingActivity?.apply(applicationContext)

        return builder.build()
    }
}
