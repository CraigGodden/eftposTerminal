package com.linkly.idlescreen.phone.PayApp

import android.R
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.Service.START_STICKY
import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

object PayAppNotifications {
    const val CHANNEL_ID = "payapp_foreground"
    const val NOTIF_ID = 1001

    @SuppressLint("ServiceCast")
    fun ensureChannel(ctx: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "PayApp",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "PayApp background processing"
                setShowBadge(false)
            }
            mgr.createNotificationChannel(channel)
        }
    }

    fun buildForegroundNotification(ctx: Context, text: String): Notification {
        val launchIntent = ctx.packageManager.getLaunchIntentForPackage(ctx.packageName)
        val pending = PendingIntent.getActivity(
            ctx,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(R.drawable.stat_sys_upload) // replace with your icon
            .setContentTitle("PayApp running")
            .setContentText(text)
            .setContentIntent(pending)
            .setOngoing(true)
            .build()
    }
}
class PayAppService : Service() {

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.Default + serviceJob)

    // single long-lived controller
    val controller = PayAppController(
        serviceScope
    )

    inner class LocalBinder : Binder() {
        fun getService(): PayAppService = this@PayAppService
    }
    private val binder = LocalBinder()

    override fun onBind(intent: Intent): IBinder = binder

    override fun onCreate() {
        Log.d("PayAppService", "Service created")
        super.onCreate()
        PayAppNotifications.ensureChannel(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // MUST call startForeground quickly after service starts
        startForeground(
            PayAppNotifications.NOTIF_ID,
            PayAppNotifications.buildForegroundNotification(this, "Idle")
        )

        // Optional: react to explicit actions
//        when (intent?.action) {
//            ACTION_POWER_UP -> controller.startPowerUp(TransRec())
//            // ACTION_START_SALE -> ...
//        }

        // sticky = if killed, system may recreate later
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceJob.cancel()
    }

    companion object {
     //   const val ACTION_POWER_UP = "PayAppService.ACTION_POWER_UP"

        fun start(ctx: Context) {
            val i = Intent(ctx, PayAppService::class.java)
            ContextCompat.startForegroundService(ctx, i)
        }

        fun stop(ctx: Context) {
            ctx.stopService(Intent(ctx, PayAppService::class.java))
        }
    }
}