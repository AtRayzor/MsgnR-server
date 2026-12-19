package dev.timray.messager.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import dev.timray.messager.R
import dev.timray.messager.services.remote.network.notification.NotificationHandlerExecutor
import dev.timray.messager.services.remote.network.notification.NotificationListener
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.android.ServiceKey

enum class NotificationIntent {
    NONE,
    START,
    STOP,
    ;

    companion object {
        fun parse(input: String?) =
            when (input) {
                START.toString() -> START
                STOP.toString() -> STOP
                else -> NONE
            }
    }
}

@ServiceKey
@ContributesIntoMap(AppScope::class, binding = binding<Service>())
@SingleIn(AppScope::class)
class NotificationService(
    private val notificationHandlerExecutor: NotificationHandlerExecutor,
    private val notificationListener: NotificationListener,
) : Service() {
    override fun onCreate() {
        super.onCreate()
        val mainNotification =
            NotificationCompat
                .Builder(this, getString(R.string.notification_channel_id))
                .setContentTitle("Running")
                .build()

        startForeground(1, mainNotification)
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int,
    ): Int {
        when (NotificationIntent.parse(intent?.action)) {
            NotificationIntent.NONE -> { }

            NotificationIntent.START -> {
                notificationHandlerExecutor.start()
                notificationListener.start()
            }

            NotificationIntent.STOP -> {
                notificationListener.stop()
            }
        }

        return START_STICKY
    }

    override fun onBind(p0: Intent?): IBinder? = null

    companion object {
        context(ctx: Context)
        fun createNotificationChannel() {
            val channel =
                NotificationChannel(
                    ctx.getString(R.string.notification_channel_id),
                    "NotificationChannel",
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = "Used for background service notifications"
                }
            val manager = ctx.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        notificationHandlerExecutor.stop()
        notificationListener.stop()
        super.onDestroy()
    }
}
