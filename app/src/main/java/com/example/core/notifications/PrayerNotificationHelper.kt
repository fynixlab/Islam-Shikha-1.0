package com.example.core.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object PrayerNotificationHelper {
    const val CHANNEL_ID = "noor_prayer_alerts"
    const val CHANNEL_QURAN = "noor_quran_reminders"
    const val CHANNEL_DHIKR = "noor_dhikr_reminders"
    const val CHANNEL_JUMMAH = "noor_jummah_reminders"
    const val CHANNEL_ISLAMIC_DATE = "noor_islamic_dates"
    const val CHANNEL_CUSTOM = "noor_custom_reminders"
    const val CHANNEL_BROADCAST = "noor_admin_broadcasts"
    const val CHANNEL_LIVE_SOUND = "noor_live_alerts_sound_v2"
    const val CHANNEL_LIVE_SILENT = "noor_live_alerts_silent"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_ID,
                    "Prayer, Sunrise/Sunset & Sehri Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Automatic alerts for Fajr, Dhuhr, Asr, Maghrib/Iftar, Isha, Sehri, Sunrise & Sunset."
                },
                NotificationChannel(
                    CHANNEL_QURAN,
                    "Quran Reading Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Daily scheduled Quran reading and recitation reminders."
                },
                NotificationChannel(
                    CHANNEL_DHIKR,
                    "Dhikr & Dua Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Morning, evening, or scheduled Dhikr reminders."
                },
                NotificationChannel(
                    CHANNEL_JUMMAH,
                    "Jummah (Friday) Reminders",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Friday Jummah preparation, Surah Al-Kahf, and Durood reminders."
                },
                NotificationChannel(
                    CHANNEL_ISLAMIC_DATE,
                    "Islamic Hijri Date Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Astronomical Hijri date and notable Islamic day informational reminders."
                },
                NotificationChannel(
                    CHANNEL_CUSTOM,
                    "Custom Worship Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "User-defined daily worship and study reminders."
                },
                NotificationChannel(
                    CHANNEL_BROADCAST,
                    "Community & Ramadan Announcements",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Important Islamic calendar, Ramadan, Eid, and app announcements."
                },
                NotificationChannel(
                    CHANNEL_LIVE_SOUND,
                    "Live Admin Alerts (Sound)",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Instant live updates and alerts from Islam Shikkha with sound and vibration."
                    val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                    val audioAttrs = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                    setSound(soundUri, audioAttrs)
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0L, 250L, 150L, 250L)
                    enableLights(true)
                    setShowBadge(true)
                    lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                },
                NotificationChannel(
                    CHANNEL_LIVE_SILENT,
                    "Live Admin Alerts (Silent)",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Instant live updates and alerts from Islam Shikkha without sound."
                    setSound(null, null)
                    enableVibration(false)
                }
            )
            channels.forEach { manager.createNotificationChannel(it) }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showPrayerNotification(
        context: Context,
        title: String,
        message: String,
        id: Int = 1001,
        channelId: String = CHANNEL_ID
    ) {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val priority = if (channelId == CHANNEL_ID || channelId == CHANNEL_JUMMAH) {
            NotificationCompat.PRIORITY_HIGH
        } else {
            NotificationCompat.PRIORITY_DEFAULT
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_noor)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(priority)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(id, notification)
        } catch (_: SecurityException) {
            // Permission revoked mid-flight
        }
    }

    fun showBroadcastNotification(
        context: Context,
        notifId: String,
        title: String,
        body: String
    ) {
        val stableIntId = 80000 + (notifId.hashCode() and 0x7FFF)
        showPrayerNotification(
            context = context,
            title = title,
            message = body,
            id = stableIntId,
            channelId = CHANNEL_BROADCAST
        )
    }

    fun showLiveNotification(
        context: Context,
        notificationId: String,
        title: String,
        message: String,
        targetUrl: String?,
        playSound: Boolean,
        priority: String
    ) {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return

        val stableIntId = 90000 + (notificationId.hashCode() and 0x7FFF)
        val safeUrl = targetUrl?.trim()?.takeIf { it.startsWith("https://") }
        val launchIntent = if (safeUrl != null) {
            Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        } else {
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            stableIntId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = if (playSound) CHANNEL_LIVE_SOUND else CHANNEL_LIVE_SILENT
        val compatPriority = when (priority.trim().lowercase()) {
            "high", "urgent", "max" -> NotificationCompat.PRIORITY_HIGH
            "low", "min" -> NotificationCompat.PRIORITY_LOW
            else -> NotificationCompat.PRIORITY_DEFAULT
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_noor)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(compatPriority)
            .setOnlyAlertOnce(false)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        if (playSound) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                if (soundUri != null) {
                    builder.setSound(soundUri)
                }
                builder.setVibrate(longArrayOf(0L, 250L, 150L, 250L))
                builder.setDefaults(NotificationCompat.DEFAULT_SOUND or NotificationCompat.DEFAULT_VIBRATE)
            }
        } else {
            builder.setSilent(true)
        }

        try {
            NotificationManagerCompat.from(context).notify(stableIntId, builder.build())
        } catch (_: SecurityException) {
            // Permission revoked mid-flight
        }
    }

    fun playInAppNoticeSound(context: Context) {
        val appCtx = context.applicationContext
        val audioManager = appCtx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val ringerMode = audioManager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL

        if (ringerMode == AudioManager.RINGER_MODE_VIBRATE) {
            vibrateBriefly(appCtx)
            return
        }
        if (ringerMode == AudioManager.RINGER_MODE_SILENT) {
            return
        }

        val playedRingtone = runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            if (uri != null) {
                val ringtone = RingtoneManager.getRingtone(appCtx, uri)
                if (ringtone != null) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        ringtone.audioAttributes = AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    }
                    ringtone.play()
                    true
                } else {
                    false
                }
            } else {
                false
            }
        }.getOrDefault(false)

        if (!playedRingtone) {
            runCatching {
                val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100)
                tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 350)
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(
                    { runCatching { tg.release() } },
                    600L
                )
            }
        }
        vibrateBriefly(appCtx)
    }

    @Suppress("DEPRECATION")
    private fun vibrateBriefly(context: Context) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? android.os.VibratorManager
                vm?.defaultVibrator?.vibrate(
                    android.os.VibrationEffect.createWaveform(longArrayOf(0L, 180L, 100L, 180L), -1)
                )
            } else {
                val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? android.os.Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v?.vibrate(
                        android.os.VibrationEffect.createWaveform(longArrayOf(0L, 180L, 100L, 180L), -1)
                    )
                } else {
                    v?.vibrate(longArrayOf(0L, 180L, 100L, 180L), -1)
                }
            }
        }
    }
}
