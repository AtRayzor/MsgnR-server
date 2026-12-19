package dev.timray.messager.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import dagger.hilt.android.AndroidEntryPoint
import dev.timray.messager.R
import javax.inject.Inject

@AndroidEntryPoint
class StateUpdateService : Service() {
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        val mainNotification =
            NotificationCompat
                .Builder(this, getString(R.string.state_update_channel_id))
                .setContentTitle("Running")
                .build()

        startForeground(1, mainNotification)
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int,
    ): Int {
        super.onStartCommand(intent, flags, startId)

        return START_STICKY
    }

    override fun onBind(p0: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        val channel =
            NotificationChannel(
                getString(R.string.state_update_channel_id),
                "StateUpdateServiceChannel",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "Used for background service notifications"
            }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    private companion object {
    }
}
