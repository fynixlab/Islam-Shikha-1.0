package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.CloudAppConfig
import com.example.data.model.CloudBannerAd
import com.example.data.model.CloudHadith
import com.example.data.model.CloudLiveNotification
import com.example.data.model.CloudMainNotice
import com.example.data.model.CloudNotification
import com.example.data.model.CloudSplashAd
import com.example.data.model.CloudSponsor
import com.example.data.model.CloudStatus
import com.example.data.model.CloudUpdateConfig
import com.example.data.model.UserAccountStatus
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Clean User-App Firestore repository.
 * Only upserts the current signed-in user's own profile (for Admin user analytics)
 * and observes active public content published from the separate Admin Panel APK.
 */
class CloudContentRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    suspend fun upsertCurrentUserProfile(appLanguageCode: String): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() } ?: return Result.failure(
            IllegalStateException("User must be signed in with Google.")
        )
        val path = "users/$uid"
        return try {
            val user = auth.currentUser ?: error("Missing authenticated user")
            val safeName = (user.displayName?.trim().takeUnless { it.isNullOrBlank() }
                ?: user.email?.substringBefore("@")?.takeUnless { it.isBlank() }
                ?: "Islam Shikkha User").take(100)
            val safeEmail = user.email?.trim()?.take(200)?.takeIf { it.isNotBlank() }
            val safeLang = appLanguageCode.trim().ifBlank { "bn" }.take(20)
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val blocked = existing.getBoolean("isBlocked") == true || existing.getBoolean("blocked") == true
                val updatePayload = buildMap<String, Any> {
                    put("displayName", safeName)
                    if (safeEmail != null) put("email", safeEmail)
                    put("appLanguage", safeLang)
                    put("isOnline", !blocked)
                    put("lastSeen", FieldValue.serverTimestamp())
                    put("lastActiveAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(updatePayload).await()
            } else {
                val createPayload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", safeName)
                    if (safeEmail != null) put("email", safeEmail)
                    put("appLanguage", safeLang)
                    put("isOnline", true)
                    put("lastSeen", FieldValue.serverTimestamp())
                    put("lastActiveAt", FieldValue.serverTimestamp())
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun setOnlineStatus(online: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() } ?: return Result.success(Unit)
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                return Result.success(Unit)
            }
            val blocked = existing.getBoolean("isBlocked") == true || existing.getBoolean("blocked") == true
            val updatePayload = buildMap<String, Any> {
                put("isOnline", online && !blocked)
                put("lastSeen", FieldValue.serverTimestamp())
                if (online && !blocked) {
                    put("lastActiveAt", FieldValue.serverTimestamp())
                }
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.update(updatePayload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeUserStatus(uid: String): Flow<UserAccountStatus> {
        val safeUid = uid.trim()
        if (safeUid.isBlank()) return flowOf(UserAccountStatus())
        return db.collection("users").document(safeUid)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) {
                    UserAccountStatus()
                } else {
                    val blocked = snapshot.safeBoolean("isBlocked", "blocked")
                    val online = snapshot.safeBoolean("isOnline")
                    UserAccountStatus(isBlocked = blocked, isOnline = online)
                }
            }
    }

    fun observeActiveCloudHadiths(): Flow<List<CloudHadith>> =
        db.collection("cloud_hadiths")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CloudHadith::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeActiveCloudStatuses(): Flow<List<CloudStatus>> =
        db.collection("cloud_statuses")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CloudStatus::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeActiveCloudSponsors(): Flow<List<CloudSponsor>> =
        db.collection("cloud_sponsors")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CloudSponsor::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeActiveCloudNotifications(): Flow<List<CloudNotification>> =
        db.collection("cloud_notifications")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CloudNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeActiveCloudStories(): Flow<List<com.example.data.model.CloudStory>> =
        db.collection("cloud_stories")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.map { doc ->
                    com.example.data.model.CloudStory(
                        id = doc.id,
                        title = doc.safeString("title", "titleBn", "titleEn", "name"),
                        summary = doc.safeString("summary", "subtitle", "description", "descriptionBn"),
                        content = doc.safeString("content", "body", "story", "text"),
                        reference = doc.safeString("reference", "source", "ref"),
                        categoryLabel = doc.safeString("categoryLabel", "category", "tag"),
                        orderIndex = (doc.getLong("orderIndex") ?: doc.getLong("order") ?: 0L).toInt(),
                        active = if (doc.contains("active")) doc.safeBoolean("active") else true,
                        createdAt = doc.safeTimestamp("createdAt"),
                        updatedAt = doc.safeTimestamp("updatedAt")
                    )
                }.sortedWith(
                    compareBy<com.example.data.model.CloudStory> { if (it.orderIndex > 0) 0 else 1 }
                        .thenBy { it.orderIndex }
                        .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                )
            }

    fun observeActiveStoryParts(storyId: String): Flow<List<com.example.data.model.CloudStoryPart>> {
        val safeId = storyId.trim()
        if (safeId.isBlank()) return kotlinx.coroutines.flow.flowOf(emptyList())
        return db.collection("cloud_stories")
            .document(safeId)
            .collection("parts")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.map { doc ->
                    com.example.data.model.CloudStoryPart(
                        id = doc.id,
                        partNumber = (doc.getLong("partNumber") ?: doc.getLong("orderIndex") ?: doc.getLong("part") ?: 0L).toInt(),
                        title = doc.safeString("title", "titleBn", "heading"),
                        content = doc.safeString("content", "body", "text", "story"),
                        active = if (doc.contains("active")) doc.safeBoolean("active") else true,
                        createdAt = doc.safeTimestamp("createdAt"),
                        updatedAt = doc.safeTimestamp("updatedAt")
                    )
                }.sortedWith(
                    compareBy<com.example.data.model.CloudStoryPart> { if (it.partNumber > 0) 0 else 1 }
                        .thenBy { it.partNumber }
                        .thenBy { it.createdAt ?: Timestamp(0, 0) }
                )
            }
    }

    fun observeAppConfig(): Flow<CloudAppConfig?> =
        db.collection("app_config").document("main")
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(CloudAppConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else {
                    null
                }
            }

    fun observeMainNotice(): Flow<CloudMainNotice?> =
        db.collection("notices").document("main_notice")
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) {
                    null
                } else {
                    CloudMainNotice(
                        id = snapshot.id,
                        enabled = snapshot.safeBoolean("enabled", "active"),
                        title = snapshot.safeString("title", "titleBn", "titleEn"),
                        message = snapshot.safeString("message", "body", "messageBn", "description"),
                        type = snapshot.safeString("type").ifBlank { "info" },
                        updatedAt = snapshot.safeTimestamp("updatedAt")
                    )
                }
            }

    fun observeSplashAd(): Flow<CloudSplashAd?> =
        db.collection("ads").document("splash_ad")
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) {
                    null
                } else {
                    val rawDuration = snapshot.safeInt(5, "durationSeconds", "duration")
                    val repeatMode = snapshot.safeString("frequency", "repeatMode", "showMode").lowercase()
                    val repeatFlag = snapshot.safeBoolean("alwaysShow", "repeatOnLaunch", "repeatEveryTime")
                    val showOnce = when {
                        repeatFlag -> false
                        repeatMode in listOf("always", "every_launch", "repeat") -> false
                        snapshot.contains("showOnce") -> snapshot.safeBoolean("showOnce")
                        snapshot.contains("oncePerUser") -> snapshot.safeBoolean("oncePerUser")
                        snapshot.contains("viewOnce") -> snapshot.safeBoolean("viewOnce")
                        snapshot.contains("onlyOnce") -> snapshot.safeBoolean("onlyOnce")
                        else -> true
                    }
                    CloudSplashAd(
                        id = snapshot.id,
                        enabled = snapshot.safeBoolean("enabled", "active"),
                        durationSeconds = rawDuration.coerceIn(1, 120),
                        title = snapshot.safeString("title", "titleBn", "adTitle"),
                        message = snapshot.safeString("message", "description", "body"),
                        imageUrl = snapshot.safeString("imageUrl", "image", "bannerUrl"),
                        videoUrl = snapshot.safeString("videoUrl", "video", "adVideoUrl", "mediaUrl"),
                        targetUrl = snapshot.safeString("targetUrl", "linkUrl", "url", "actionUrl"),
                        buttonText = snapshot.safeString("buttonText", "ctaText", "ctaLabel"),
                        showOnce = showOnce,
                        adVersion = snapshot.safeString("adVersion", "version", "campaignId"),
                        updatedAt = snapshot.safeTimestamp("updatedAt")
                    )
                }
            }

    fun observeBannerAd(): Flow<CloudBannerAd?> =
        db.collection("ads").document("banner_ad")
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) {
                    null
                } else {
                    val subtitle = snapshot.safeString("subtitle", "platform", "description", "message")
                    val targetUrl = snapshot.safeString("targetUrl", "downloadUrl", "playStoreUrl", "linkUrl", "url", "actionUrl")
                    val rawBadgeType = snapshot.safeString("badgeType").trim().lowercase()
                    val badgeIconUrl = snapshot.safeString("badgeIconUrl")
                    val showPlayBadge = when {
                        snapshot.contains("showGooglePlayBadge") -> snapshot.safeBoolean("showGooglePlayBadge")
                        snapshot.contains("googlePlayBadge") -> snapshot.safeBoolean("googlePlayBadge")
                        rawBadgeType == "play_store" -> true
                        rawBadgeType in listOf("telegram", "website", "custom", "none") -> false
                        subtitle.contains("google play", ignoreCase = true) -> true
                        targetUrl.contains("play.google.com", ignoreCase = true) -> true
                        subtitle.isBlank() -> true
                        else -> false
                    }
                    val resolvedBadge = when (rawBadgeType) {
                        "play_store", "telegram", "website", "custom", "none" -> rawBadgeType
                        else -> if (showPlayBadge) "play_store" else "none"
                    }
                    val finalSubtitle = subtitle.ifBlank {
                        when (resolvedBadge) {
                            "play_store" -> "Google Play"
                            "telegram" -> "Telegram"
                            "website" -> "Website"
                            else -> ""
                        }
                    }
                    CloudBannerAd(
                        id = snapshot.id,
                        enabled = snapshot.safeBoolean("enabled", "active"),
                        appName = snapshot.safeString("appName", "title", "name", "adTitle"),
                        subtitle = finalSubtitle,
                        iconUrl = snapshot.safeString("iconUrl", "logoUrl", "imageUrl", "icon", "image"),
                        targetUrl = targetUrl,
                        buttonText = snapshot.safeString("buttonText", "ctaText", "ctaLabel"),
                        showGooglePlayBadge = showPlayBadge,
                        badgeType = rawBadgeType,
                        badgeIconUrl = badgeIconUrl,
                        dismissible = snapshot.safeBoolean("dismissible", "closable"),
                        updatedAt = snapshot.safeTimestamp("updatedAt")
                    )
                }
            }

    fun observeLiveNotification(): Flow<CloudLiveNotification?> =
        db.collection("notifications").document("live_notification")
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) {
                    null
                } else {
                    CloudLiveNotification(
                        id = snapshot.id,
                        enabled = snapshot.safeBoolean("enabled", "active"),
                        title = snapshot.safeString("title", "titleBn", "titleEn"),
                        message = snapshot.safeString("message", "body", "messageBn", "description"),
                        targetUrl = snapshot.safeString("targetUrl", "linkUrl", "url", "actionUrl"),
                        playSound = if (snapshot.contains("playSound")) snapshot.safeBoolean("playSound") else true,
                        priority = snapshot.safeString("priority").ifBlank { "high" },
                        notificationId = snapshot.safeString("notificationId", "notifId", "id"),
                        updatedAt = snapshot.safeTimestamp("updatedAt")
                    )
                }
            }

    fun observeUpdateConfig(): Flow<CloudUpdateConfig?> =
        db.collection("app_config").document("update_config")
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) {
                    null
                } else {
                    CloudUpdateConfig(
                        id = snapshot.id,
                        enabled = snapshot.safeBoolean("enabled", "active", "isEnabled", "updateEnabled"),
                        forceUpdate = snapshot.safeBoolean("forceUpdate", "force", "isForceUpdate", "mandatory"),
                        latestVersion = snapshot.safeString("latestVersion", "version", "versionName", "newVersion", "versionCode"),
                        message = snapshot.safeString("message", "description", "changelog", "updateMessage", "note", "body"),
                        downloadUrl = snapshot.safeString("downloadUrl", "updateUrl", "apkUrl", "url", "downloadLink", "apkLink", "link", "playStoreUrl"),
                        updatedAt = snapshot.safeTimestamp("updatedAt")
                    )
                }
            }

    private fun DocumentSnapshot.safeBoolean(vararg keys: String): Boolean {
        for (key in keys) {
            when (val raw = get(key)) {
                is Boolean -> return raw
                is Number -> return raw.toDouble() != 0.0
                is String -> {
                    val trimmed = raw.trim()
                    if (trimmed.equals("true", ignoreCase = true) || trimmed == "1") return true
                    if (trimmed.equals("false", ignoreCase = true) || trimmed == "0") return false
                }
            }
        }
        return false
    }

    private fun DocumentSnapshot.safeString(vararg keys: String): String {
        for (key in keys) {
            when (val raw = get(key)) {
                is String -> if (raw.isNotBlank()) return raw
                is Number -> return raw.toString()
            }
        }
        return ""
    }

    private fun DocumentSnapshot.safeInt(defaultValue: Int, vararg keys: String): Int {
        for (key in keys) {
            when (val raw = get(key)) {
                is Number -> return raw.toInt()
                is String -> raw.trim().toIntOrNull()?.let { return it }
            }
        }
        return defaultValue
    }

    private fun DocumentSnapshot.safeTimestamp(key: String): Timestamp? =
        runCatching {
            getTimestamp(key, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }.getOrNull()
}
