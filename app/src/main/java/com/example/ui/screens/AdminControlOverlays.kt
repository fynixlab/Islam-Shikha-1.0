package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.core.i18n.AppLanguage
import com.example.data.model.CloudBannerAd
import com.example.data.model.CloudMainNotice
import com.example.data.model.CloudSplashAd
import com.example.data.model.CloudUpdateConfig
import com.example.ui.components.NoorCard
import com.example.ui.theme.LocalNoorPalette
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import kotlinx.coroutines.delay

@Composable
fun BlockedUserScreen(
    language: AppLanguage,
    onSignOut: () -> Unit
) {
    val palette = LocalNoorPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        NoorCard(
            containerColor = palette.elevatedCard,
            borderColor = StatusError.copy(alpha = 0.7f),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("blocked_user_screen")
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(StatusError.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Block,
                        contentDescription = null,
                        tint = StatusError,
                        modifier = Modifier.size(38.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (language == AppLanguage.BENGALI)
                        "অ্যাকাউন্ট সাময়িকভাবে স্থগিত"
                    else "Account Restricted",
                    style = MaterialTheme.typography.headlineSmall,
                    color = StatusError,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (language == AppLanguage.BENGALI)
                        "অ্যাডমিন প্যানেল থেকে আপনার অ্যাকাউন্টটি ব্লক করা হয়েছে। এই মুহূর্তে অ্যাপের সেবা ব্যবহার করা সম্ভব নয়। বিস্তারিত জানতে অ্যাডমিনের সাথে যোগাযোগ করুন অথবা অন্য অ্যাকাউন্ট দিয়ে সাইন ইন করুন।"
                    else "Your account has been restricted by the administrator. Access to app features is currently disabled. Please contact support or sign out.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 50.dp)
                        .testTag("blocked_sign_out_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StatusError,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (language == AppLanguage.BENGALI) "সাইন আউট করুন" else "Sign Out",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun SplashAdOverlay(
    language: AppLanguage,
    splashAd: CloudSplashAd,
    onDismiss: () -> Unit
) {
    val palette = LocalNoorPalette.current
    val context = LocalContext.current
    val adKey = remember(splashAd) { splashAd.adViewKey() }
    val totalSeconds = splashAd.durationSeconds.coerceIn(1, 120)
    var remainingSeconds by remember(adKey, totalSeconds) { mutableIntStateOf(totalSeconds) }

    LaunchedEffect(adKey, totalSeconds) {
        remainingSeconds = totalSeconds
        while (remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
        }
    }

    val canClose = remainingSeconds <= 0

    // Prevent dismissing via Back button until the full countdown finishes
    BackHandler(enabled = true) {
        if (canClose) {
            onDismiss()
        }
    }

    val safeImageUrl = splashAd.safeImageUrl()
    val safeVideoUrl = splashAd.safeVideoUrl()
    val isYouTube = splashAd.isYouTubeVideo()
    val safeTargetUrl = splashAd.safeTargetUrl()
    val hasTextOrButton = splashAd.title.isNotBlank() || splashAd.message.isNotBlank() || safeTargetUrl != null

    // Translucent dimmed overlay over the visible in-app screen with a floating centered card
    // and circular X close button positioned underneath.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(enabled = false) {}
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .testTag("splash_ad_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .shadow(16.dp, RoundedCornerShape(22.dp))
                    .clip(RoundedCornerShape(22.dp))
                    .then(
                        if (safeTargetUrl != null && !hasTextOrButton) {
                            Modifier.clickable {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeTargetUrl)))
                                }
                            }
                        } else {
                            Modifier
                        }
                    ),
                shape = RoundedCornerShape(22.dp),
                color = palette.elevatedCard,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (safeVideoUrl != null && !isYouTube) {
                            SplashAdVideoPlayer(
                                videoUrl = safeVideoUrl,
                                language = language,
                                onVideoEnded = {}
                            )
                        } else if (safeVideoUrl != null && isYouTube) {
                            if (safeImageUrl != null) {
                                AsyncImage(
                                    model = safeImageUrl,
                                    contentDescription = splashAd.title.ifBlank { "Video Ad" },
                                    contentScale = ContentScale.FillWidth,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 180.dp, max = 380.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeVideoUrl)))
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("splash_ad_youtube_btn"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, palette.gold.copy(alpha = 0.7f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayCircleFilled,
                                    contentDescription = null,
                                    tint = palette.goldBright
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (language == AppLanguage.BENGALI) "ভিডিও দেখুন" else "Watch Video",
                                    color = palette.goldBright,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (!hasTextOrButton) {
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        } else if (safeImageUrl != null) {
                            AsyncImage(
                                model = safeImageUrl,
                                contentDescription = splashAd.title.ifBlank { "Advertisement" },
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 200.dp, max = 420.dp)
                            )
                        }

                        if (hasTextOrButton) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (splashAd.title.isNotBlank()) {
                                    Text(
                                        text = splashAd.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = palette.goldBright,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                    if (splashAd.message.isNotBlank() || safeTargetUrl != null) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }
                                }
                                if (splashAd.message.isNotBlank()) {
                                    Text(
                                        text = splashAd.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                    if (safeTargetUrl != null) {
                                        Spacer(modifier = Modifier.height(14.dp))
                                    }
                                }
                                if (safeTargetUrl != null) {
                                    Button(
                                        onClick = {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeTargetUrl)))
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("splash_ad_cta_btn"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.gold,
                                            contentColor = Color(0xFF0A211C)
                                        )
                                    ) {
                                        Text(
                                            text = splashAd.buttonText.ifBlank {
                                                if (language == AppLanguage.BENGALI) "বিস্তারিত দেখুন" else "Learn More"
                                            },
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Default.OpenInNew,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        LinearProgressIndicator(
                            progress = {
                                if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds.toFloat() else 0f
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp),
                            color = palette.goldBright,
                            trackColor = palette.surface.copy(alpha = 0.55f)
                        )
                    }

                    // Subtle translucent Ad / countdown pill in the top-left corner of the card
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Black.copy(alpha = 0.56f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        val badgePrefix = if (language == AppLanguage.BENGALI) {
                            if (safeVideoUrl != null) "ভিডিও বিজ্ঞাপন" else "বিজ্ঞাপন"
                        } else {
                            if (safeVideoUrl != null) "Video Ad" else "Ad"
                        }
                        Text(
                            text = if (remainingSeconds > 0) "$badgePrefix • ${remainingSeconds}s" else badgePrefix,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Before countdown reaches 0: show a non-clickable countdown circle (no X button).
            // Once countdown reaches 0: keep the ad open and reveal the clickable circular X button.
            if (canClose) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.4f))
                        .border(1.8.dp, Color.White.copy(alpha = 0.95f), CircleShape)
                        .clickable(onClick = onDismiss)
                        .testTag("splash_ad_skip_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = if (language == AppLanguage.BENGALI) "বিজ্ঞাপন বন্ধ করুন" else "Close ad",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.4f))
                        .border(1.4.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                        .testTag("splash_ad_countdown_lock"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (language == AppLanguage.BENGALI) {
                            toBanglaDigits(remainingSeconds)
                        } else {
                            remainingSeconds.toString()
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun SplashAdVideoPlayer(
    videoUrl: String,
    language: AppLanguage,
    onVideoEnded: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalNoorPalette.current
    var isMuted by remember { mutableStateOf(false) }

    val exoPlayer = remember(videoUrl) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(videoUrl))
            repeatMode = Player.REPEAT_MODE_OFF
            playWhenReady = true
            prepare()
        }
    }

    LaunchedEffect(isMuted, exoPlayer) {
        exoPlayer.volume = if (isMuted) 0f else 1f
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    onVideoEnded()
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black)
            .testTag("splash_ad_video_player")
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = true
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            update = { view ->
                if (view.player !== exoPlayer) {
                    view.player = exoPlayer
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        Surface(
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.55f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
        ) {
            IconButton(
                onClick = { isMuted = !isMuted },
                modifier = Modifier.testTag("splash_ad_mute_btn")
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (isMuted) {
                        if (language == AppLanguage.BENGALI) "সাউন্ড চালু করুন" else "Unmute"
                    } else {
                        if (language == AppLanguage.BENGALI) "মিউট করুন" else "Mute"
                    },
                    tint = palette.goldBright,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun AppUpdateDialog(
    language: AppLanguage,
    updateConfig: CloudUpdateConfig,
    onDismiss: () -> Unit
) {
    val palette = LocalNoorPalette.current
    val context = LocalContext.current
    val safeDownloadUrl = updateConfig.safeDownloadUrl()
    val versionSuffix = updateConfig.latestVersion.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""

    AlertDialog(
        onDismissRequest = {
            if (!updateConfig.forceUpdate) onDismiss()
        },
        properties = DialogProperties(
            dismissOnBackPress = !updateConfig.forceUpdate,
            dismissOnClickOutside = !updateConfig.forceUpdate
        ),
        containerColor = palette.elevatedCard,
        icon = {
            Icon(
                imageVector = Icons.Default.SystemUpdate,
                contentDescription = null,
                tint = palette.goldBright,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = if (language == AppLanguage.BENGALI)
                    "নতুন আপডেট উপলব্ধ$versionSuffix"
                else "App Update Available$versionSuffix",
                color = palette.goldBright,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Text(
                text = updateConfig.message.ifBlank {
                    if (language == AppLanguage.BENGALI)
                        "আরও উন্নত সেবা ও নতুন ফিচার পেতে অনুগ্রহ করে অ্যাপটি আপডেট করুন।"
                    else "Please update the app to the latest version for new features and improvements."
                },
                color = palette.textPrimary,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            if (safeDownloadUrl != null) {
                Button(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeDownloadUrl)))
                        }
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("update_dialog_confirm_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.gold,
                        contentColor = Color(0xFF0A211C)
                    )
                ) {
                    Text(
                        text = if (language == AppLanguage.BENGALI) "এখনই আপডেট করুন" else "Update Now",
                        fontWeight = FontWeight.Bold
                    )
                }
            } else if (!updateConfig.forceUpdate) {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("update_dialog_confirm_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.gold,
                        contentColor = Color(0xFF0A211C)
                    )
                ) {
                    Text(
                        text = if (language == AppLanguage.BENGALI) "ঠিক আছে" else "OK",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = if (!updateConfig.forceUpdate) {
            {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("update_dialog_later_btn")
                ) {
                    Text(
                        text = if (language == AppLanguage.BENGALI) "পরে" else "Later",
                        color = palette.textSecondary
                    )
                }
            }
        } else null
    )
}

@Composable
fun HomeUpdateBannerCard(
    language: AppLanguage,
    updateConfig: CloudUpdateConfig,
    onOpenDialog: () -> Unit
) {
    val palette = LocalNoorPalette.current
    val context = LocalContext.current
    val safeUrl = updateConfig.safeDownloadUrl()

    NoorCard(
        containerColor = palette.goldContainer,
        borderColor = palette.goldBright.copy(alpha = 0.8f),
        modifier = Modifier.testTag("home_update_banner_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.SystemUpdate,
                    contentDescription = null,
                    tint = palette.goldBright,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (language == AppLanguage.BENGALI)
                            "নতুন আপডেট পাওয়া গেছে ${updateConfig.latestVersion}".trim()
                        else "Update Available ${updateConfig.latestVersion}".trim(),
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.goldBright,
                        fontWeight = FontWeight.Bold
                    )
                    if (updateConfig.message.isNotBlank()) {
                        Text(
                            text = updateConfig.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textPrimary,
                            maxLines = 2
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    if (safeUrl != null) {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)))
                        }
                    } else {
                        onOpenDialog()
                    }
                },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("home_update_now_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.gold,
                    contentColor = Color(0xFF0A211C)
                )
            ) {
                Text(
                    text = if (language == AppLanguage.BENGALI) "আপডেট" else "Update",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun MainNoticeBanner(
    language: AppLanguage,
    notice: CloudMainNotice,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNoorPalette.current
    val typeNormalized = notice.type.trim().lowercase()
    val (accentColor, containerColor, icon) = when (typeNormalized) {
        "warning", "alert", "urgent" -> Triple(
            StatusWarning,
            StatusWarning.copy(alpha = 0.16f),
            Icons.Default.WarningAmber
        )
        "error", "danger" -> Triple(
            StatusError,
            StatusError.copy(alpha = 0.16f),
            Icons.Default.ErrorOutline
        )
        "success" -> Triple(
            StatusSuccess,
            StatusSuccess.copy(alpha = 0.16f),
            Icons.Default.CheckCircle
        )
        else -> Triple(
            palette.goldBright,
            palette.goldContainer,
            Icons.Default.Campaign
        )
    }

    NoorCard(
        containerColor = containerColor,
        borderColor = accentColor.copy(alpha = 0.85f),
        modifier = modifier.testTag("home_main_notice_banner")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                if (notice.title.isNotBlank()) {
                    Text(
                        text = notice.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                    if (notice.message.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                    }
                }
                if (notice.message.isNotBlank()) {
                    Text(
                        text = notice.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textPrimary
                    )
                }
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("home_main_notice_dismiss")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = if (language == AppLanguage.BENGALI) "নোটিশ বন্ধ করুন" else "Dismiss notice",
                    tint = palette.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun NoticeAreaAppBannerAd(
    language: AppLanguage,
    bannerAd: CloudBannerAd,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val safeIconUrl = bannerAd.safeIconUrl()
    val safeTargetUrl = bannerAd.safeTargetUrl()
    val installAction: () -> Unit = {
        if (safeTargetUrl != null) {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeTargetUrl)))
            }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .then(
                if (safeTargetUrl != null) Modifier.clickable(onClick = installAction) else Modifier
            )
            .testTag("home_notice_app_banner_ad"),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFFFFFFF),
        border = BorderStroke(1.dp, Color(0xFFE5E7EB))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle top-left Ad/Info marker matching compact app install banners
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 12.dp,
                        end = if (bannerAd.dismissible) 4.dp else 12.dp,
                        top = 10.dp,
                        bottom = 10.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF00A859)),
                    contentAlignment = Alignment.Center
                ) {
                    if (safeIconUrl != null) {
                        AsyncImage(
                            model = safeIconUrl,
                            contentDescription = bannerAd.appName.ifBlank { "App Ad" },
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Apps,
                            contentDescription = bannerAd.appName.ifBlank { "App Ad" },
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bannerAd.appName.ifBlank {
                            if (language == AppLanguage.BENGALI) "স্পন্সরড অ্যাপ" else "Sponsored App"
                        },
                        fontSize = 16.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1F2937),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val resolvedBadge = bannerAd.resolvedBadgeType()
                    val safeBadgeIconUrl = bannerAd.safeBadgeIconUrl()
                    val hasBadgeIcon = when (resolvedBadge) {
                        "play_store", "telegram", "website" -> true
                        "custom" -> safeBadgeIconUrl != null
                        else -> false
                    }
                    if (bannerAd.subtitle.isNotBlank() || hasBadgeIcon) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            when (resolvedBadge) {
                                "play_store" -> {
                                    GooglePlayMiniIcon(modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                }
                                "telegram" -> {
                                    TelegramMiniIcon(modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                }
                                "website" -> {
                                    Icon(
                                        imageVector = Icons.Default.Language,
                                        contentDescription = "Website",
                                        tint = Color(0xFF0B57D0),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                }
                                "custom" -> {
                                    if (safeBadgeIconUrl != null) {
                                        AsyncImage(
                                            model = safeBadgeIconUrl,
                                            contentDescription = bannerAd.subtitle.ifBlank { "Badge" },
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                    }
                                }
                                else -> Unit
                            }
                            if (bannerAd.subtitle.isNotBlank()) {
                                Text(
                                    text = bannerAd.subtitle,
                                    fontSize = 12.5.sp,
                                    lineHeight = 16.sp,
                                    color = Color(0xFF5F6368),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Button(
                    onClick = installAction,
                    enabled = safeTargetUrl != null,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0B57D0),
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFF93C5FD),
                        disabledContentColor = Color.White
                    ),
                    modifier = Modifier
                        .defaultMinSize(minWidth = 96.dp, minHeight = 48.dp)
                        .testTag("home_notice_app_banner_install_btn")
                ) {
                    Text(
                        text = bannerAd.buttonText.ifBlank { "INSTALL" },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        maxLines = 1
                    )
                }

                if (bannerAd.dismissible) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("home_notice_app_banner_dismiss")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = if (language == AppLanguage.BENGALI) "বিজ্ঞাপন বন্ধ করুন" else "Dismiss ad",
                            tint = Color(0xFF6B7280),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = if (language == AppLanguage.BENGALI) "বিজ্ঞাপন" else "Sponsored Ad",
                tint = Color(0xFF0EA5E9),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 3.dp, bottom = 3.dp)
                    .size(13.dp)
            )
        }
    }
}

@Composable
private fun GooglePlayMiniIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Blue left triangle
        drawPath(
            path = Path().apply {
                moveTo(0f, 0f)
                lineTo(w * 0.56f, h * 0.5f)
                lineTo(0f, h)
                close()
            },
            color = Color(0xFF4285F4)
        )
        // Green top triangle
        drawPath(
            path = Path().apply {
                moveTo(0f, 0f)
                lineTo(w * 0.72f, h * 0.34f)
                lineTo(w * 0.56f, h * 0.5f)
                close()
            },
            color = Color(0xFF34A853)
        )
        // Red bottom triangle
        drawPath(
            path = Path().apply {
                moveTo(0f, h)
                lineTo(w * 0.56f, h * 0.5f)
                lineTo(w * 0.72f, h * 0.66f)
                close()
            },
            color = Color(0xFFEA4335)
        )
        // Yellow right tip
        drawPath(
            path = Path().apply {
                moveTo(w * 0.56f, h * 0.5f)
                lineTo(w * 0.72f, h * 0.34f)
                lineTo(w, h * 0.5f)
                lineTo(w * 0.72f, h * 0.66f)
                close()
            },
            color = Color(0xFFFBBC05)
        )
    }
}

@Composable
private fun TelegramMiniIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val radius = minOf(w, h) / 2f
        drawCircle(
            color = Color(0xFF229ED9),
            radius = radius,
            center = Offset(w / 2f, h / 2f)
        )
        // White paper-plane mark
        drawPath(
            path = Path().apply {
                moveTo(w * 0.77f, h * 0.28f)
                lineTo(w * 0.20f, h * 0.50f)
                lineTo(w * 0.39f, h * 0.57f)
                lineTo(w * 0.68f, h * 0.37f)
                lineTo(w * 0.46f, h * 0.60f)
                lineTo(w * 0.66f, h * 0.74f)
                close()
            },
            color = Color.White
        )
        drawPath(
            path = Path().apply {
                moveTo(w * 0.45f, h * 0.60f)
                lineTo(w * 0.43f, h * 0.76f)
                lineTo(w * 0.53f, h * 0.66f)
                close()
            },
            color = Color(0xFFD2EBFB)
        )
    }
}
