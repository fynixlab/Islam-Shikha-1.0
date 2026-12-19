package com.example

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.core.location.AutoLocationHelper
import com.example.core.notifications.IslamShikkhaMessagingService
import kotlinx.coroutines.launch
import com.example.core.notifications.PrayerNotificationHelper
import com.example.ui.NoorViewModel
import com.example.ui.navigation.NoorAppRoot
import com.example.ui.theme.NoorRamadanTheme
import com.google.firebase.Firebase
import com.google.firebase.messaging.messaging

class MainActivity : ComponentActivity() {
    private val viewModel: NoorViewModel by viewModels()

    private val startupPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val notifGranted = results[Manifest.permission.POST_NOTIFICATIONS]
            ?: PrayerNotificationHelper.hasNotificationPermission(this)
        val locationGranted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        Log.d(TAG, "Startup permissions: notif=$notifGranted location=$locationGranted")
        if (notifGranted) {
            viewModel.rescheduleNotificationsNow()
        }
        if (locationGranted) {
            viewModel.detectAndApplyGpsLocation(forceEnableAutoGps = true)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        PrayerNotificationHelper.ensureChannel(this)
        subscribeToAllUsersTopic()
        requestStartupPermissionsIfNeeded()
        handleNotificationTargetIntent(intent)

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            NoorRamadanTheme(
                themeMode = settings.themeMode,
                language = settings.language
            ) {
                NoorAppRoot(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (!IslamShikkhaMessagingService.isAllUsersSubscribed) {
            subscribeToAllUsersTopic()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleNotificationTargetIntent(intent)
    }

    private fun subscribeToAllUsersTopic() {
        IslamShikkhaMessagingService.subscribeToAllUsersTopic()
    }

    private fun requestStartupPermissionsIfNeeded() {
        val prefs = getSharedPreferences("startup_prefs", MODE_PRIVATE)
        if (prefs.getBoolean("asked_startup_permissions_v1", false)) return

        val missing = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !PrayerNotificationHelper.hasNotificationPermission(this)
        ) {
            missing.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (!AutoLocationHelper.hasLocationPermission(this)) {
            missing.addAll(AutoLocationHelper.REQUIRED_PERMISSIONS)
        }
        if (missing.isNotEmpty()) {
            prefs.edit().putBoolean("asked_startup_permissions_v1", true).apply()
            startupPermissionsLauncher.launch(missing.distinct().toTypedArray())
        }
    }

    private fun handleNotificationTargetIntent(intent: Intent?) {
        val nonNullIntent = intent ?: return

        val tappedNotifId = nonNullIntent.getStringExtra("notificationId")?.trim()
        if (!tappedNotifId.isNullOrBlank()) {
            nonNullIntent.removeExtra("notificationId")
            val prefsRepo = (application as? NoorRamadanApp)?.container?.preferencesRepository
            if (prefsRepo != null) {
                lifecycleScope.launch {
                    runCatching { prefsRepo.markLiveNotificationShown(tappedNotifId) }
                }
            }
        }

        val rawUrl = nonNullIntent.getStringExtra("targetUrl")
            ?: nonNullIntent.getStringExtra("url")
            ?: nonNullIntent.getStringExtra("link")
            ?: return
        val safeUrl = rawUrl.trim().takeIf { it.startsWith("https://", ignoreCase = true) } ?: return
        nonNullIntent.removeExtra("targetUrl")
        nonNullIntent.removeExtra("url")
        nonNullIntent.removeExtra("link")
        runCatching {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)))
        }
    }

    private companion object {
        const val TAG = "MainActivity"
    }
}

