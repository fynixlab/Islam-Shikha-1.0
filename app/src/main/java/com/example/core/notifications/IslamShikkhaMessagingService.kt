package com.example.core.notifications

import android.util.Log
import com.example.NoorRamadanApp
import com.google.firebase.Firebase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.google.firebase.messaging.messaging
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class IslamShikkhaMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "FCM registration token updated (len=${token.length})")
        subscribeToAllUsersTopic()
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        PrayerNotificationHelper.ensureChannel(applicationContext)

        val data = remoteMessage.data
        val title = data["title"]?.takeIf { it.isNotBlank() }
            ?: remoteMessage.notification?.title?.takeIf { it.isNotBlank() }
            ?: "ইসলাম শিক্ষা"
        val message = data["message"]?.takeIf { it.isNotBlank() }
            ?: data["body"]?.takeIf { it.isNotBlank() }
            ?: remoteMessage.notification?.body.orEmpty()

        if (title.isBlank() && message.isBlank()) return

        val rawTargetUrl = data["targetUrl"]?.takeIf { it.isNotBlank() }
            ?: data["url"]?.takeIf { it.isNotBlank() }
            ?: data["link"]?.takeIf { it.isNotBlank() }
        val safeTargetUrl = rawTargetUrl?.trim()?.takeIf { it.startsWith("https://", ignoreCase = true) }

        val playSoundRaw = data["playSound"]?.trim()
        val playSound = when {
            playSoundRaw.equals("false", ignoreCase = true) || playSoundRaw == "0" -> false
            else -> true
        }
        val priority = data["priority"]?.takeIf { it.isNotBlank() } ?: "high"
        val notificationId = data["notificationId"]?.takeIf { it.isNotBlank() }
            ?: remoteMessage.messageId?.takeIf { it.isNotBlank() }
            ?: "fcm_${System.currentTimeMillis()}"

        val app = applicationContext as? NoorRamadanApp
        val prefsRepo = app?.container?.preferencesRepository
        if (prefsRepo != null) {
            val alreadyShown = runCatching {
                runBlocking {
                    val lastId = prefsRepo.settingsFlow.first().lastLiveNotificationId
                    if (lastId == notificationId) {
                        true
                    } else {
                        prefsRepo.markLiveNotificationShown(notificationId)
                        false
                    }
                }
            }.getOrDefault(false)
            if (alreadyShown) {
                Log.d(TAG, "Skipping duplicate FCM notification id=$notificationId")
                return
            }
        }

        val hasPerm = PrayerNotificationHelper.hasNotificationPermission(applicationContext)
        if (hasPerm) {
            PrayerNotificationHelper.showLiveNotification(
                context = applicationContext,
                notificationId = notificationId,
                title = title,
                message = message,
                targetUrl = safeTargetUrl,
                playSound = playSound,
                priority = priority
            )
        }

        val isForeground = app?.container?.liveNotificationMonitor?.isAppInForeground == true
        if (playSound && (isForeground || !hasPerm)) {
            PrayerNotificationHelper.playInAppNoticeSound(applicationContext)
        }
    }

    companion object {
        private const val TAG = "IslamShikkhaFCM"
        const val TOPIC_ALL_USERS = "all_users"

        @Volatile
        var isAllUsersSubscribed: Boolean = false
            private set

        fun subscribeToAllUsersTopic(onResult: ((Boolean) -> Unit)? = null) {
            runCatching {
                Firebase.messaging.subscribeToTopic(TOPIC_ALL_USERS)
                    .addOnCompleteListener { task ->
                        val ok = task.isSuccessful
                        isAllUsersSubscribed = ok
                        if (ok) {
                            Log.d(TAG, "Subscribed to FCM topic: $TOPIC_ALL_USERS")
                        } else {
                            Log.w(TAG, "FCM topic subscription failed", task.exception)
                        }
                        onResult?.invoke(ok)
                    }
            }.onFailure { err ->
                isAllUsersSubscribed = false
                Log.w(TAG, "FCM subscribeToTopic error", err)
                onResult?.invoke(false)
            }
        }
    }
}
