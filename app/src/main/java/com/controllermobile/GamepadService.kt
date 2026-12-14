package com.controllermobile

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.controllermobile.bluetooth.HidStatus
import com.controllermobile.bluetooth.label
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Foreground service yang menjaga gamepad Bluetooth tetap terdaftar dan
 * terhubung walaupun aplikasi di background atau Activity ditutup.
 */
class GamepadService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var statusJob: Job? = null
    private val manager get() = (application as ControllerApp).gamepad

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        val channel = NotificationChannel(CHANNEL_ID, "Status gamepad", NotificationManager.IMPORTANCE_LOW)
            .apply { setShowBadge(false) }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        try {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                buildNotification(manager.status.value),
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE
                } else {
                    0
                },
            )
        } catch (e: Exception) {
            // Mis. dipanggil saat app di background. Gamepad tetap jalan,
            // hanya saja bisa dihentikan sistem saat app tidak terlihat.
            Log.w(TAG, "Gagal menjalankan foreground service", e)
        }

        manager.start()
        if (statusJob == null) {
            statusJob = scope.launch {
                manager.status.collect { status ->
                    getSystemService(NotificationManager::class.java)
                        .notify(NOTIFICATION_ID, buildNotification(status))
                }
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        manager.stop()
        super.onDestroy()
    }

    private fun buildNotification(status: HidStatus) =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_gamepad)
            .setContentTitle("Controller Mobile aktif")
            .setContentText(status.label())
            .setOngoing(true)
            .setSilent(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setContentIntent(
                PendingIntent.getActivity(
                    this, 0,
                    Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                    PendingIntent.FLAG_IMMUTABLE,
                )
            )
            .addAction(
                0, "Matikan",
                PendingIntent.getService(
                    this, 1,
                    Intent(this, GamepadService::class.java).setAction(ACTION_STOP),
                    PendingIntent.FLAG_IMMUTABLE,
                )
            )
            .build()

    companion object {
        private const val TAG = "GamepadService"
        private const val CHANNEL_ID = "gamepad_status"
        private const val NOTIFICATION_ID = 1
        private const val ACTION_STOP = "com.controllermobile.action.STOP"

        fun start(context: Context) {
            ContextCompat.startForegroundService(context, Intent(context, GamepadService::class.java))
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, GamepadService::class.java))
        }
    }
}
