package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.i18n.AppLanguage
import com.example.data.model.CloudStory
import com.example.data.model.CloudStoryPart
import com.example.data.preferences.UserSettings
import com.example.ui.components.NoorCard
import com.example.ui.components.NoorSubScreenHeader
import com.example.ui.theme.LocalNoorPalette
import com.example.ui.theme.StatusSuccess

@Composable
fun OnlineStoryDetailScreen(
    story: CloudStory?,
    parts: List<CloudStoryPart>,
    settings: UserSettings,
    isSignedIn: Boolean = false,
    onOpenSignIn: () -> Unit = {},
    onBack: () -> Unit
) {
    val palette = LocalNoorPalette.current
    val lang = settings.language
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var fontScaleSp by remember { mutableFloatStateOf(16f) }

    val shareText = remember(story, parts) {
        if (story == null) {
            ""
        } else {
            buildString {
                appendLine(story.title)
                if (story.summary.isNotBlank()) {
                    appendLine()
                    appendLine(story.summary)
                }
                if (story.content.isNotBlank()) {
                    appendLine()
                    appendLine(story.content)
                }
                parts.forEachIndexed { idx, part ->
                    appendLine()
                    val label = part.title.ifBlank { "পর্ব ${toBanglaDigits(if (part.partNumber > 0) part.partNumber else idx + 1)}" }
                    appendLine("— $label —")
                    appendLine(part.content)
                }
                if (story.reference.isNotBlank()) {
                    appendLine()
                    append("সূত্র: ${story.reference}")
                }
            }.trim()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .testTag("online_story_detail_screen")
    ) {
        NoorSubScreenHeader(
            title = story?.title?.ifBlank { "অনলাইন ঘটনা" } ?: "অনলাইন ঘটনা",
            subtitle = if (lang == AppLanguage.BENGALI) {
                "অনলাইন স্টোরি • ধারাবাহিক পাঠক"
            } else {
                "Online Story Reader"
            },
            onBack = onBack
        )

        if (!isSignedIn) {
            OnlineStoriesSignInGate(
                lang = lang,
                onOpenSignIn = onOpenSignIn
            )
            return
        }

        if (story == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                NoorCard {
                    Text(
                        text = if (lang == AppLanguage.BENGALI) {
                            "এই ঘটনাটি বর্তমানে পাওয়া যাচ্ছে না।"
                        } else {
                            "This story is currently unavailable."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            }
            return
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Metadata & Reader Controls Card
            item {
                NoorCard(
                    containerColor = palette.elevatedCard,
                    borderColor = palette.gold.copy(alpha = 0.45f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = StatusSuccess.copy(alpha = 0.16f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Public,
                                    contentDescription = null,
                                    tint = StatusSuccess,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (lang == AppLanguage.BENGALI) "অনলাইন" else "Online",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StatusSuccess,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (story.categoryLabel.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = palette.goldContainer
                            ) {
                                Text(
                                    text = story.categoryLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.goldBright,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (story.reference.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = palette.surface,
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Text(
                                    text = story.reference,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.gold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = story.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    if (story.summary.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = story.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary,
                            lineHeight = 22.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { fontScaleSp = (fontScaleSp - 1.5f).coerceAtLeast(13f) },
                                modifier = Modifier.testTag("online_story_font_minus")
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease font", tint = palette.gold)
                            }
                            Text(
                                text = "A",
                                color = palette.textPrimary,
                                fontSize = fontScaleSp.sp,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = { fontScaleSp = (fontScaleSp + 1.5f).coerceAtMost(24f) },
                                modifier = Modifier.testTag("online_story_font_plus")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase font", tint = palette.gold)
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(shareText))
                                },
                                modifier = Modifier.testTag("online_story_copy_button")
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = palette.gold)
                            }
                            IconButton(
                                onClick = {
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, story.title))
                                },
                                modifier = Modifier.testTag("online_story_share_button")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Share", tint = palette.gold)
                            }
                        }
                    }
                }
            }

            // Optional direct story body on the parent document
            if (story.content.isNotBlank()) {
                item {
                    NoorCard(borderColor = palette.border) {
                        Text(
                            text = if (lang == AppLanguage.BENGALI) "মূল ঘটনা" else "Main Story",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.gold,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = story.content,
                            fontSize = fontScaleSp.sp,
                            lineHeight = (fontScaleSp * 1.65f).sp,
                            color = palette.textPrimary
                        )
                    }
                }
            }

            // Gradual episodes / parts from cloud_stories/{id}/parts
            if (parts.isNotEmpty()) {
                itemsIndexed(
                    items = parts,
                    key = { _, part -> part.id }
                ) { index, part ->
                    val displayNumber = if (part.partNumber > 0) part.partNumber else index + 1
                    val partBadgeText = if (lang == AppLanguage.BENGALI) {
                        "পর্ব ${toBanglaDigits(displayNumber).padStart(2, '০')}"
                    } else {
                        "Part ${displayNumber.toString().padStart(2, '0')}"
                    }

                    NoorCard(
                        borderColor = palette.gold.copy(alpha = 0.35f),
                        modifier = Modifier.testTag("online_story_part_${part.id}")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = palette.goldContainer,
                                border = BorderStroke(1.dp, palette.gold.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = partBadgeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.goldBright,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            if (part.title.isNotBlank()) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = part.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        if (part.content.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = part.content,
                                fontSize = fontScaleSp.sp,
                                lineHeight = (fontScaleSp * 1.65f).sp,
                                color = palette.textPrimary
                            )
                        }
                    }
                }
            }

            // Friendly placeholder if only title/summary is published so far
            if (story.content.isBlank() && parts.isEmpty()) {
                item {
                    NoorCard(modifier = Modifier.testTag("online_story_coming_soon")) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = palette.gold,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (lang == AppLanguage.BENGALI) {
                                    "মূল ঘটনার পর্বগুলো শীঘ্রই যুক্ত করা হবে..."
                                } else {
                                    "Story episodes will be added soon..."
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
