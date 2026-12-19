package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppLanguage
import com.example.data.model.CloudStory
import com.example.data.preferences.UserSettings
import com.example.ui.CloudUiState
import com.example.ui.components.NoorCard
import com.example.ui.components.NoorSubScreenHeader
import com.example.ui.theme.LocalNoorPalette
import com.example.ui.theme.StatusSuccess

@Composable
fun OnlineStoriesScreen(
    storiesState: CloudUiState<List<CloudStory>>,
    settings: UserSettings,
    isSignedIn: Boolean = false,
    onOpenSignIn: () -> Unit = {},
    onBack: () -> Unit,
    onOpenStory: (String) -> Unit
) {
    val palette = LocalNoorPalette.current
    val lang = settings.language
    var searchQuery by remember { mutableStateOf("") }

    val allStories = (storiesState as? CloudUiState.Success)?.data ?: emptyList()
    val filteredStories = remember(allStories, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            allStories
        } else {
            allStories.filter { story ->
                story.title.contains(q, ignoreCase = true) ||
                    story.summary.contains(q, ignoreCase = true) ||
                    story.reference.contains(q, ignoreCase = true) ||
                    story.categoryLabel.contains(q, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .testTag("online_stories_screen")
    ) {
        NoorSubScreenHeader(
            title = when (lang) {
                AppLanguage.BENGALI -> "অনলাইন ঘটনা ও গল্প"
                AppLanguage.ARABIC -> "القصص والأحداث عبر الإنترنت"
                else -> "Online Stories & Events"
            },
            subtitle = when (lang) {
                AppLanguage.BENGALI -> "Online Stories • সরাসরি আপডেট হয়"
                AppLanguage.ARABIC -> "تحديث مباشر من الإدارة"
                else -> "Live updates from Admin Panel"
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

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Overview Card matching StoryCategoryScreen
            item {
                NoorCard(
                    containerColor = palette.elevatedCard,
                    borderColor = palette.gold.copy(alpha = 0.4f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Public,
                            contentDescription = null,
                            tint = palette.gold,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = when (lang) {
                                AppLanguage.BENGALI -> "অ্যাডমিন প্যানেল থেকে যুক্ত কাস্টম ঘটনা ও ধারাবাহিক পর্ব"
                                AppLanguage.ARABIC -> "قصص وأجزاء متجددة مضافة مباشرة"
                                else -> "Custom stories and episodes updated live"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StatusSuccess.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudDone,
                                contentDescription = null,
                                tint = StatusSuccess,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (lang) {
                                    AppLanguage.BENGALI -> "মোট ${toBanglaDigits(allStories.size)}টি অনলাইন ঘটনা — নতুন পর্ব যোগ হলে সাথে সাথে দেখা যাবে।"
                                    AppLanguage.ARABIC -> "إجمالي ${allStories.size} قصة متاحة الآن."
                                    else -> "Total ${allStories.size} online stories — new parts appear automatically."
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = StatusSuccess,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Search Input
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("online_story_search_input"),
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = when (lang) {
                                AppLanguage.BENGALI -> "অনলাইন ঘটনা খুঁজুন..."
                                AppLanguage.ARABIC -> "ابحث في القصص..."
                                else -> "Search online stories..."
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = palette.gold) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search", tint = palette.textSecondary)
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.gold,
                        unfocusedBorderColor = palette.border,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary,
                        focusedContainerColor = palette.card,
                        unfocusedContainerColor = palette.card
                    )
                )
            }

            when (storiesState) {
                is CloudUiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = palette.gold)
                        }
                    }
                }
                is CloudUiState.Error -> {
                    item {
                        NoorCard(modifier = Modifier.testTag("online_stories_error")) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BENGALI -> "অনলাইন ঘটনা লোড করা যায়নি। ইন্টারনেট সংযোগ চেক করে আবার চেষ্টা করুন।"
                                    else -> "Could not load online stories. Please check your connection."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
                is CloudUiState.Success -> {
                    if (filteredStories.isEmpty()) {
                        item {
                            NoorCard(modifier = Modifier.testTag("online_stories_empty")) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Public,
                                        contentDescription = null,
                                        tint = palette.gold,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BENGALI -> if (searchQuery.isBlank()) {
                                                "এখনো কোনো অনলাইন ঘটনা যুক্ত করা হয়নি।"
                                            } else {
                                                "আপনার খোঁজা নামের কোনো ঘটনা পাওয়া যায়নি।"
                                            }
                                            else -> if (searchQuery.isBlank()) {
                                                "No online stories have been published yet."
                                            } else {
                                                "No matching online stories found."
                                            }
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (searchQuery.isBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.BENGALI -> "অ্যাডমিন প্যানেল থেকে নতুন ঘটনা যোগ করলেই এখানে সাথে সাথে দেখা যাবে।"
                                                else -> "New stories published from the Admin Panel will appear here instantly."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = filteredStories,
                            key = { _, story -> story.id }
                        ) { index, story ->
                            OnlineStoryListCard(
                                indexNumber = index + 1,
                                story = story,
                                lang = lang,
                                onClick = { onOpenStory(story.id) }
                            )
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun OnlineStoryListCard(
    indexNumber: Int,
    story: CloudStory,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    val palette = LocalNoorPalette.current
    NoorCard(
        onClick = onClick,
        borderColor = palette.gold.copy(alpha = 0.38f),
        modifier = Modifier.testTag("online_story_card_${story.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.goldContainer),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = palette.gold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (lang == AppLanguage.BENGALI) {
                            toBanglaDigits(indexNumber).padStart(2, '০')
                        } else {
                            indexNumber.toString().padStart(2, '0')
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.goldBright,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = story.title.ifBlank { if (lang == AppLanguage.BENGALI) "নতুন ঘটনা" else "New Story" },
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                if (story.summary.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = story.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = StatusSuccess.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = if (lang == AppLanguage.BENGALI) "অনলাইন" else "Online",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusSuccess,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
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
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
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
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Read story",
                tint = palette.gold,
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .size(20.dp)
            )
        }
    }
}

@Composable
internal fun OnlineStoriesSignInGate(
    lang: AppLanguage,
    onOpenSignIn: () -> Unit
) {
    val palette = LocalNoorPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        NoorCard(
            containerColor = palette.elevatedCard,
            borderColor = palette.gold.copy(alpha = 0.5f),
            modifier = Modifier.testTag("online_stories_signin_gate")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp, horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.goldContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = palette.gold,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = when (lang) {
                        AppLanguage.BENGALI -> "সাইন ইন প্রয়োজন"
                        AppLanguage.ARABIC -> "تسجيل الدخول مطلوب"
                        else -> "Sign In Required"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = when (lang) {
                        AppLanguage.BENGALI -> "অনলাইন ঘটনা ও ধারাবাহিক গল্পগুলো শুধুমাত্র সাইন-ইন করা ইউজাররা দেখতে পারবেন। লগইন না করে থাকলে নিচের বাটনে চাপ দিয়ে সাইন ইন করুন।"
                        AppLanguage.ARABIC -> "القصص والأحداث عبر الإنترنت متاحة فقط للمستخدمين المسجلين."
                        else -> "Online stories and episodes are available exclusively to signed-in users. Please sign in to continue."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onOpenSignIn,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.gold,
                        contentColor = Color(0xFF0A211C)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("online_stories_signin_button")
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BENGALI -> "সাইন ইন করুন"
                            AppLanguage.ARABIC -> "تسجيل الدخول"
                            else -> "Sign In"
                        },
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}
