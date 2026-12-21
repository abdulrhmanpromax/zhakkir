package com.example.worker

import android.Manifest
import android.app.Notification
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
import com.example.MainActivity
import com.example.R
import com.example.domain.model.BuiltInTone

object NotificationManagerHelper {

    const val ACTION_SALAWAT_PLUS_ONE = "com.example.action.SALAWAT_PLUS_ONE"
    const val ACTION_PRAYER_DONE = "com.example.action.PRAYER_DONE"
    const val ACTION_STOP_AUDIO = "com.example.action.STOP_AUDIO"

    const val EXTRA_NOTIFICATION_ID = "extra_notif_id"
    const val EXTRA_PRAYER_BIT = "extra_prayer_bit"
    const val EXTRA_TARGET_TAB = "extra_target_tab"

    const val AUDIO_SERVICE_CHANNEL_ID = "dhikr_audio_service_channel"
    const val SILENT_CHANNEL_ID = "dhikr_silent_banner_channel"
    const val AUDIO_SERVICE_NOTIF_ID = 9001

    fun prayerChannelId(version: Int): String = "dhikr_prayer_channel_v$version"
    fun salawatChannelId(version: Int): String = "dhikr_salawat_channel_v$version"

    fun ensureChannels(context: Context, version: Int, prayerToneKey: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        for (old in 1 until version) {
            nm.deleteNotificationChannel(prayerChannelId(old))
            nm.deleteNotificationChannel(salawatChannelId(old))
        }

        // Notification channels use silent sound because real Adhan & spoken Takbir/Dhikr
        // are played cleanly via DhikrAudioService (OfflineRealAudioManager), ensuring zero musical chimes.
        val prayerChannel = NotificationChannel(
            prayerChannelId(version),
            context.getString(R.string.channel_prayer_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_prayer_desc)
            setSound(null, null)
        }

        val salawatChannel = NotificationChannel(
            salawatChannelId(version),
            context.getString(R.string.channel_salawat_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_salawat_desc)
            setSound(null, null)
        }

        val silentChannel = NotificationChannel(
            SILENT_CHANNEL_ID,
            context.getString(R.string.channel_silent_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.channel_silent_desc)
            setSound(null, null)
            enableVibration(false)
        }

        val serviceChannel = NotificationChannel(
            AUDIO_SERVICE_CHANNEL_ID,
            context.getString(R.string.channel_audio_service_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = context.getString(R.string.channel_audio_service_desc)
            setSound(null, null)
        }

        nm.createNotificationChannels(listOf(prayerChannel, salawatChannel, silentChannel, serviceChannel))
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showReminderNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
        isPrayer: Boolean,
        prayerBit: Int,
        silentBannerOnly: Boolean,
        channelVersion: Int,
        toneKey: String
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context, channelVersion, toneKey)

        val channelId = when {
            silentBannerOnly -> SILENT_CHANNEL_ID
            isPrayer -> prayerChannelId(channelVersion)
            else -> salawatChannelId(channelVersion)
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_TAB, if (isPrayer) "prayer_tools" else "today")
        }
        val openPending = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_dhikr)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(openPending)
            .setAutoCancel(true)
            .setSilent(true)
            .setPriority(if (silentBannerOnly) NotificationCompat.PRIORITY_DEFAULT else NotificationCompat.PRIORITY_HIGH)

        if (isPrayer && prayerBit in 0..4) {
            val doneIntent = Intent(context, NotificationActionReceiver::class.java).apply {
                action = ACTION_PRAYER_DONE
                putExtra(EXTRA_NOTIFICATION_ID, notificationId)
                putExtra(EXTRA_PRAYER_BIT, prayerBit)
            }
            val donePending = PendingIntent.getBroadcast(
                context,
                notificationId + 100,
                doneIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, context.getString(R.string.notif_action_prayer_done), donePending)
        } else {
            val salawatIntent = Intent(context, NotificationActionReceiver::class.java).apply {
                action = ACTION_SALAWAT_PLUS_ONE
                putExtra(EXTRA_NOTIFICATION_ID, notificationId)
            }
            val salawatPending = PendingIntent.getBroadcast(
                context,
                notificationId + 200,
                salawatIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, context.getString(R.string.notif_action_salawat_plus), salawatPending)
        }

        val stopIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_STOP_AUDIO
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
        }
        val stopPending = PendingIntent.getBroadcast(
            context,
            notificationId + 300,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        builder.addAction(0, context.getString(R.string.notif_action_stop), stopPending)

        try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        } catch (_: SecurityException) {
        }
    }

    fun buildAudioServiceNotification(context: Context, title: String, subtitle: String): Notification {
        ensureChannels(context, 1, BuiltInTone.MADINAH_CHIME.key)
        val stopIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_STOP_AUDIO
        }
        val stopPending = PendingIntent.getBroadcast(
            context,
            9099,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(context, AUDIO_SERVICE_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_dhikr)
            .setContentTitle(title)
            .setContentText(subtitle)
            .setOngoing(true)
            .setSilent(true)
            .addAction(0, context.getString(R.string.notif_action_stop), stopPending)
            .build()
    }
}
