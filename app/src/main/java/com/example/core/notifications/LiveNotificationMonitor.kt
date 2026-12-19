package com.example.core.notifications

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.util.Log
import com.example.data.model.CloudMainNotice
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.CloudContentRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Application-scoped monitor for `notifications/live_notification`.
 * Unlike ViewModel flows using WhileSubscribed(5000), this listener stays active while the app
 * sits in the background and guarantees audible alerts in foreground too.
 */
class LiveNotificationMonitor(
    private val app: Application,
    private val prefsRepo: UserPreferencesRepository,
    private val appScope: CoroutineScope
) {
    private val cloudRepo = CloudContentRepository(app)
    private var listenerJob: Job? = null
    private var startedActivityCount = 0
    private var hasEverBackgrounded = false
    private var started = false

    private val _inAppBanner = MutableStateFlow<CloudMainNotice?>(null)
    val inAppBanner: StateFlow<CloudMainNotice?> = _inAppBanner.asStateFlow()

    private val authListener = FirebaseAuth.AuthStateListener { auth ->
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            stopListening()
        } else {
            startListening()
        }
    }

    private val lifecycleCallbacks = object : Application.ActivityLifecycleCallbacks {
        override fun onActivityStarted(activity: Activity) {
            startedActivityCount += 1
        }

        override fun onActivityStopped(activity: Activity) {
            startedActivityCount = (startedActivityCount - 1).coerceAtLeast(0)
            if (startedActivityCount == 0 && !activity.isChangingConfigurations) {
                hasEverBackgrounded = true
            }
        }

        override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
        override fun onActivityResumed(activity: Activity) = Unit
        override fun onActivityPaused(activity: Activity) = Unit
        override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
        override fun onActivityDestroyed(activity: Activity) = Unit
    }

    val isAppInForeground: Boolean
        get() = startedActivityCount > 0 || !hasEverBackgrounded

    fun start() {
        if (started) return
        started = true
        app.registerActivityLifecycleCallbacks(lifecycleCallbacks)
        Firebase.auth.addAuthStateListener(authListener)
        if (Firebase.auth.currentUser != null) {
            startListening()
        }
    }

    fun clearBanner() {
        _inAppBanner.value = null
    }

    private fun startListening() {
        if (listenerJob?.isActive == true) return
        listenerJob = appScope.launch {
            cloudRepo.observeLiveNotification()
                .catch { err ->
                    Log.w(TAG, "Live notification listener error", err)
                }
                .collect { live ->
                    if (live == null || !live.enabled) return@collect
                    if (live.title.isBlank() && live.message.isBlank()) return@collect

                    val effectiveId = live.effectiveId()
                    val settings = prefsRepo.settingsFlow.first()
                    if (effectiveId == settings.lastLiveNotificationId) return@collect

                    prefsRepo.markLiveNotificationShown(effectiveId)

                    val resolvedTitle = live.title.ifBlank { "নতুন নোটিফিকেশন" }
                    val hasPerm = PrayerNotificationHelper.hasNotificationPermission(app)
                    val inForeground = isAppInForeground

                    // Only post a system-tray notification from the Firestore monitor when the app
                    // is genuinely in the background. When opening or inside the app, show the
                    // floating in-app banner + sound so system popups don't cover the splash screen.
                    if (!inForeground && hasPerm) {
                        PrayerNotificationHelper.showLiveNotification(
                            context = app,
                            notificationId = effectiveId,
                            title = resolvedTitle,
                            message = live.message,
                            targetUrl = live.safeTargetUrl(),
                            playSound = live.playSound,
                            priority = live.priority
                        )
                    }

                    if (live.playSound && (inForeground || !hasPerm)) {
                        PrayerNotificationHelper.playInAppNoticeSound(app)
                    }

                    if (inForeground || !hasPerm) {
                        _inAppBanner.value = CloudMainNotice(
                            id = effectiveId,
                            enabled = true,
                            title = resolvedTitle,
                            message = live.message,
                            type = if (live.priority.equals("high", ignoreCase = true)) "warning" else "info",
                            updatedAt = live.updatedAt
                        )
                    }
                }
        }
    }

    private fun stopListening() {
        listenerJob?.cancel()
        listenerJob = null
    }

    private companion object {
        const val TAG = "LiveNotifMonitor"
    }
}
