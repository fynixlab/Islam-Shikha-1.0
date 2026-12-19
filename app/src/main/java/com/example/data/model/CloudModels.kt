package com.example.data.model

import androidx.annotation.Keep
import com.example.core.i18n.AppLanguage
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val appLanguage: String = "bn",
    @ServerTimestamp val lastActiveAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudHadith(
    @DocumentId val id: String = "",
    val categoryKey: String = HadithCategory.CHARACTER.key,
    val arabic: String = "",
    val translationBn: String = "",
    val translationEn: String = "",
    val narratorBn: String = "",
    val narratorEn: String = "",
    val reference: String = "",
    val verificationCode: String = "verified",
    val active: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toHadithItem(): HadithItem {
        val cat = HadithCategory.entries.firstOrNull { it.key == categoryKey } ?: HadithCategory.CHARACTER
        return HadithItem(
            id = "cloud_$id",
            category = cat,
            arabic = arabic,
            translationBn = translationBn,
            translationEn = translationEn,
            narratorEn = narratorEn,
            narratorBn = narratorBn,
            reference = reference
        )
    }
}

@Keep
@IgnoreExtraProperties
data class CloudStatus(
    @DocumentId val id: String = "",
    val titleBn: String = "",
    val titleEn: String = "",
    val bodyBn: String = "",
    val bodyEn: String = "",
    val arabicText: String = "",
    val category: String = "daily",
    val reference: String = "",
    val active: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun title(lang: AppLanguage): String =
        if (lang == AppLanguage.BENGALI) titleBn else titleEn.ifBlank { titleBn }

    fun body(lang: AppLanguage): String =
        if (lang == AppLanguage.BENGALI) bodyBn else bodyEn.ifBlank { bodyBn }
}

@Keep
@IgnoreExtraProperties
data class CloudSponsor(
    @DocumentId val id: String = "",
    val sponsorName: String = "",
    val titleBn: String = "",
    val titleEn: String = "",
    val descriptionBn: String = "",
    val descriptionEn: String = "",
    val ctaLabelBn: String = "",
    val ctaLabelEn: String = "",
    val targetUrl: String = "",
    val placement: String = "home",
    val active: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun title(lang: AppLanguage): String =
        if (lang == AppLanguage.BENGALI) titleBn else titleEn.ifBlank { titleBn }

    fun description(lang: AppLanguage): String =
        if (lang == AppLanguage.BENGALI) descriptionBn else descriptionEn.ifBlank { descriptionBn }

    fun ctaLabel(lang: AppLanguage): String =
        if (lang == AppLanguage.BENGALI) ctaLabelBn.ifBlank { "দেখুন" }
        else ctaLabelEn.ifBlank { ctaLabelBn.ifBlank { "Learn More" } }

    fun safeHttpsUrl(): String? = targetUrl.trim().takeIf { it.startsWith("https://") }
}

@Keep
@IgnoreExtraProperties
data class CloudNotification(
    @DocumentId val id: String = "",
    val titleBn: String = "",
    val titleEn: String = "",
    val bodyBn: String = "",
    val bodyEn: String = "",
    val category: String = "general",
    val active: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun title(lang: AppLanguage): String =
        if (lang == AppLanguage.BENGALI) titleBn else titleEn.ifBlank { titleBn }

    fun body(lang: AppLanguage): String =
        if (lang == AppLanguage.BENGALI) bodyBn else bodyEn.ifBlank { bodyBn }
}

@Keep
@IgnoreExtraProperties
data class CloudAppConfig(
    @DocumentId val id: String = "",
    val announcementBn: String = "",
    val announcementEn: String = "",
    val announcementEnabled: Boolean = false,
    val sponsorBannerEnabled: Boolean = true,
    val featuredStatusBn: String = "",
    val featuredStatusEn: String = "",
    val supportEmail: String = "",
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun announcement(lang: AppLanguage): String =
        if (lang == AppLanguage.BENGALI) announcementBn else announcementEn.ifBlank { announcementBn }

    fun featuredStatus(lang: AppLanguage): String =
        if (lang == AppLanguage.BENGALI) featuredStatusBn else featuredStatusEn.ifBlank { featuredStatusBn }
}

private fun safeHttpsWebUrl(raw: String): String? {
    val trimmed = raw.trim()
    if (trimmed.isBlank()) return null
    val lower = trimmed.lowercase()
    return when {
        lower.startsWith("https://") -> "https://" + trimmed.substring(8)
        lower.startsWith("http://") ||
            lower.startsWith("javascript:") ||
            lower.startsWith("file:") ||
            lower.startsWith("intent:") ||
            lower.startsWith("content:") ||
            lower.startsWith("data:") ||
            lower.startsWith("tel:") ||
            lower.startsWith("mailto:") -> null
        trimmed.contains('.') && !trimmed.contains(' ') -> "https://$trimmed"
        else -> null
    }
}

@Keep
@IgnoreExtraProperties
data class CloudSplashAd(
    @DocumentId val id: String = "",
    val enabled: Boolean = false,
    val durationSeconds: Int = 5,
    val title: String = "",
    val message: String = "",
    val imageUrl: String = "",
    val videoUrl: String = "",
    val targetUrl: String = "",
    val buttonText: String = "",
    val showOnce: Boolean = true,
    val adVersion: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun safeImageUrl(): String? = safeHttpsWebUrl(imageUrl)
    fun safeVideoUrl(): String? = safeHttpsWebUrl(videoUrl)
    fun safeTargetUrl(): String? = safeHttpsWebUrl(targetUrl)

    fun isYouTubeVideo(): Boolean {
        val url = safeVideoUrl()?.lowercase() ?: return false
        return url.contains("youtube.com/") || url.contains("youtu.be/")
    }

    fun adViewKey(): String {
        val raw = "${adVersion.trim()}|${updatedAt?.seconds ?: 0}|${title.trim()}|${message.trim()}|${imageUrl.trim()}|${videoUrl.trim()}|${targetUrl.trim()}"
        return "ad_${raw.hashCode().toUInt().toString(16)}"
    }
}

@Keep
@IgnoreExtraProperties
data class CloudMainNotice(
    @DocumentId val id: String = "",
    val enabled: Boolean = false,
    val title: String = "",
    val message: String = "",
    val type: String = "info",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun signature(): String {
        val raw = "${updatedAt?.seconds ?: 0}|${type.trim().lowercase()}|${title.trim()}|${message.trim()}"
        return "notice_${raw.hashCode().toUInt().toString(16)}"
    }
}

@Keep
@IgnoreExtraProperties
data class CloudBannerAd(
    @DocumentId val id: String = "",
    val enabled: Boolean = false,
    val appName: String = "",
    val subtitle: String = "",
    val iconUrl: String = "",
    val targetUrl: String = "",
    val buttonText: String = "",
    val showGooglePlayBadge: Boolean = true,
    val badgeType: String = "",
    val badgeIconUrl: String = "",
    val dismissible: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun safeIconUrl(): String? = safeHttpsWebUrl(iconUrl)
    fun safeTargetUrl(): String? = safeHttpsWebUrl(targetUrl)
    fun safeBadgeIconUrl(): String? = safeHttpsWebUrl(badgeIconUrl)

    fun resolvedBadgeType(): String {
        val normalized = badgeType.trim().lowercase()
        return when (normalized) {
            "play_store", "telegram", "website", "custom", "none" -> normalized
            else -> if (showGooglePlayBadge) "play_store" else "none"
        }
    }

    fun signature(): String {
        val raw = "${updatedAt?.seconds ?: 0}|${appName.trim()}|${subtitle.trim()}|${iconUrl.trim()}|${targetUrl.trim()}|${buttonText.trim()}|${badgeType.trim()}|${badgeIconUrl.trim()}"
        return "banner_${raw.hashCode().toUInt().toString(16)}"
    }

    fun hasContent(): Boolean =
        appName.isNotBlank() || subtitle.isNotBlank() || safeIconUrl() != null || safeTargetUrl() != null
}

@Keep
@IgnoreExtraProperties
data class CloudLiveNotification(
    @DocumentId val id: String = "",
    val enabled: Boolean = false,
    val title: String = "",
    val message: String = "",
    val targetUrl: String = "",
    val playSound: Boolean = true,
    val priority: String = "high",
    val notificationId: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun safeTargetUrl(): String? = safeHttpsWebUrl(targetUrl)

    fun effectiveId(): String {
        val explicit = notificationId.trim()
        if (explicit.isNotBlank()) return explicit
        val raw = "${updatedAt?.seconds ?: 0}|${title.trim()}|${message.trim()}|${targetUrl.trim()}"
        return "live_${raw.hashCode().toUInt().toString(16)}"
    }
}

@Keep
@IgnoreExtraProperties
data class CloudUpdateConfig(
    @DocumentId val id: String = "",
    val enabled: Boolean = false,
    val forceUpdate: Boolean = false,
    val latestVersion: String = "",
    val message: String = "",
    val downloadUrl: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun safeDownloadUrl(): String? = safeHttpsWebUrl(downloadUrl)

    fun isUpdateRequired(currentVersionName: String, currentVersionCode: Int): Boolean {
        if (!enabled) return false
        val target = latestVersion.trim()
        if (target.isBlank()) {
            return message.isNotBlank() || safeDownloadUrl() != null
        }
        val numericCode = target.toIntOrNull()
        if (numericCode != null && !target.contains('.')) {
            return numericCode > currentVersionCode
        }
        val numberRegex = Regex("\\d+")
        val targetParts = numberRegex.findAll(target).map { it.value.toIntOrNull() ?: 0 }.toList()
        val currentParts = numberRegex.findAll(currentVersionName).map { it.value.toIntOrNull() ?: 0 }.toList()
        if (targetParts.isEmpty()) return false
        val maxLen = maxOf(targetParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val t = targetParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (t != c) return t > c
        }
        return false
    }
}

@Keep
@IgnoreExtraProperties
data class CloudStory(
    @DocumentId val id: String = "",
    val title: String = "",
    val summary: String = "",
    val content: String = "",
    val reference: String = "",
    val categoryLabel: String = "",
    val orderIndex: Int = 0,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudStoryPart(
    @DocumentId val id: String = "",
    val partNumber: Int = 1,
    val title: String = "",
    val content: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
data class UserAccountStatus(
    val isBlocked: Boolean = false,
    val isOnline: Boolean = false
)
