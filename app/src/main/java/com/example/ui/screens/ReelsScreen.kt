package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.DateFilter
import com.example.core.Formatters
import com.example.data.local.ReelMetricEntity
import com.example.ui.components.AmbientGlowBackground
import com.example.ui.components.DataSourceType
import com.example.ui.components.DateFilterBar
import com.example.ui.components.DemoModeBanner
import com.example.ui.components.HeroCircularRingGauge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedProgressBar
import com.example.ui.components.SourceBadge
import com.example.ui.components.StyledCardContainer
import com.example.ui.state.MainUiState
import com.example.ui.theme.CreatorTheme

/**
 * Reels Analytics matching Reference Screenshot 3:
 * Centered glowing circular Views ring gauge, Accounts Reached readout, Reels vs Posts ratio bar,
 * and ranked Top Performing Reels list with reach, likes, comments, shares, and engagement rate.
 */
@Composable
fun ReelsScreen(
    state: MainUiState,
    onSelectFilter: (DateFilter) -> Unit,
    onToggleDemoMode: (Boolean) -> Unit,
    onAddManualReel: (title: String, date: String, views: Long, reach: Long, likes: Long, comments: Long, shares: Long, duration: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = CreatorTheme.colors
    var showAddReelDialog by remember { mutableStateOf(false) }

    val sortedReels = remember(state.reels) {
        state.reels.sortedByDescending { it.views }
    }
    val totalReelViews = sortedReels.sumOf { it.views }.takeIf { it > 0 } ?: state.summary.totalReelsViews
    val totalPageViews = state.summary.totalViews.coerceAtLeast(totalReelViews)
    val reelsShare = if (totalPageViews > 0) (totalReelViews.toFloat() / totalPageViews.toFloat()).coerceIn(0f, 1f) else 0f
    val postsShare = (1f - reelsShare).coerceIn(0f, 1f)
    val accountsReached = sortedReels.sumOf { it.reach }.takeIf { it > 0 } ?: state.summary.totalReach

    AmbientGlowBackground(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("reels_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Reels Performance",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = Formatters.displayDateRange(
                                state.prefs.dateFilter,
                                state.prefs.customStartDate,
                                state.prefs.customEndDate
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    SourceBadge(
                        source = when {
                            state.prefs.demoModeEnabled -> DataSourceType.DEMO
                            sortedReels.any { it.source == "META_API" } -> DataSourceType.META_API
                            sortedReels.any { it.source == "MANUAL" } -> DataSourceType.MANUAL
                            else -> DataSourceType.NONE
                        }
                    )
                }
            }

            item {
                DemoModeBanner(
                    visible = state.prefs.demoModeEnabled,
                    onExitDemo = { onToggleDemoMode(false) }
                )
            }

            item {
                DateFilterBar(
                    selectedFilter = state.prefs.dateFilter,
                    onSelectFilter = onSelectFilter
                )
            }

            // Hero Circular Ring Gauge mirroring Reference Screenshot 3
            item {
                StyledCardContainer(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.height(6.dp))
                        HeroCircularRingGauge(
                            topLabel = "Views",
                            primaryValue = Formatters.compactNumber(totalReelViews),
                            bottomLabel = "Reels (${state.prefs.dateFilter.shortLabel})",
                            progressFraction = if (totalReelViews > 0) reelsShare.coerceAtLeast(0.18f) else 0.05f,
                            primaryColor = ext.accentViolet,
                            secondaryColor = ext.accentBlue,
                            size = 220.dp,
                            strokeWidth = 14.dp
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Groups,
                                contentDescription = "Accounts reached",
                                tint = ext.accentBlue,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = Formatters.exactNumber(accountsReached),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Accounts Reached",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        // Reels vs Posts distribution bars
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Reels", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text("${(reelsShare * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = ext.accentViolet)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        SegmentedProgressBar(
                            fraction = reelsShare,
                            fillColor = ext.accentViolet,
                            height = 10.dp,
                            striped = false
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Other Posts", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${(postsShare * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = ext.accentBlue)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        SegmentedProgressBar(
                            fraction = postsShare,
                            fillColor = ext.accentBlue,
                            height = 8.dp,
                            striped = false
                        )
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Top Performing Reels",
                    subtitle = "${sortedReels.size} video(s) ranked by views",
                    trailing = {
                        OutlinedButton(
                            onClick = { showAddReelDialog = true },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("add_manual_reel_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Reel")
                        }
                    }
                )
            }

            if (sortedReels.isEmpty()) {
                item {
                    StyledCardContainer(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No Reels loaded yet. Connect your Facebook Page with pages_read_engagement permission, add a Reel manually, or switch on Demo Mode.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                itemsIndexed(sortedReels, key = { _, reel -> reel.reelId }) { index, reel ->
                    ReelPerformanceCard(
                        rank = index + 1,
                        reel = reel,
                        useAltThumb = index % 2 == 1
                    )
                }
            }
        }
    }

    if (showAddReelDialog) {
        AddManualReelDialog(
            onDismiss = { showAddReelDialog = false },
            onSave = { title, views, reach, likes, comments, shares, duration ->
                onAddManualReel(
                    title,
                    Formatters.dateKeyDaysAgo(0),
                    views,
                    reach,
                    likes,
                    comments,
                    shares,
                    duration
                )
                showAddReelDialog = false
            }
        )
    }
}

@Composable
private fun ReelPerformanceCard(
    rank: Int,
    reel: ReelMetricEntity,
    useAltThumb: Boolean
) {
    val ext = CreatorTheme.colors
    val engRate = Formatters.calculateEngagementRate(reel.likes, reel.comments, reel.shares, reel.reach.coerceAtLeast(reel.views))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, if (rank == 1) ext.accentViolet.copy(alpha = 0.55f) else ext.cardBorder, RoundedCornerShape(20.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(66.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                if (!reel.thumbnailUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = reel.thumbnailUrl,
                        contentDescription = reel.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(
                            id = if (useAltThumb) R.drawable.img_reel_thumb_growth else R.drawable.img_reel_thumb_tech
                        ),
                        contentDescription = reel.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${reel.durationSec}s",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
                if (rank == 1) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(ext.accentViolet)
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = "Top reel",
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "#$rank",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (rank == 1) ext.accentViolet else ext.textMuted
                    )
                    Text(
                        text = reel.publishedDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textMuted
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = reel.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Views",
                            tint = ext.positive,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = Formatters.compactNumber(reel.views),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ext.positiveContainer
                    ) {
                        Text(
                            text = "${Formatters.formatPercent(engRate, includeSign = false)} ER",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.positive,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MiniReelStat("Reach", Formatters.compactNumber(reel.reach))
            MiniReelStatWithIcon(Icons.Rounded.ThumbUp, Formatters.compactNumber(reel.likes), "Likes")
            MiniReelStatWithIcon(Icons.Rounded.ChatBubbleOutline, Formatters.compactNumber(reel.comments), "Comments")
            MiniReelStatWithIcon(Icons.Rounded.Share, Formatters.compactNumber(reel.shares), "Shares")
        }
    }
}

@Composable
private fun MiniReelStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = CreatorTheme.colors.textMuted)
    }
}

@Composable
private fun MiniReelStatWithIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    contentDescription: String
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = contentDescription, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
        Text(text = value, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun AddManualReelDialog(
    onDismiss: () -> Unit,
    onSave: (String, Long, Long, Long, Long, Long, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var views by remember { mutableStateOf("") }
    var reach by remember { mutableStateOf("") }
    var likes by remember { mutableStateOf("") }
    var comments by remember { mutableStateOf("") }
    var shares by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("45") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Manual Reel Entry", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Reel Title") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = views,
                        onValueChange = { views = it.filter(Char::isDigit) },
                        label = { Text("Views") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = reach,
                        onValueChange = { reach = it.filter(Char::isDigit) },
                        label = { Text("Reach") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = likes,
                        onValueChange = { likes = it.filter(Char::isDigit) },
                        label = { Text("Likes") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = comments,
                        onValueChange = { comments = it.filter(Char::isDigit) },
                        label = { Text("Comments") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = shares,
                        onValueChange = { shares = it.filter(Char::isDigit) },
                        label = { Text("Shares") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = duration,
                        onValueChange = { duration = it.filter(Char::isDigit) },
                        label = { Text("Sec") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val v = views.toLongOrNull() ?: 0L
                    onSave(
                        title.ifBlank { "Untitled Reel" },
                        v,
                        reach.toLongOrNull() ?: v,
                        likes.toLongOrNull() ?: 0L,
                        comments.toLongOrNull() ?: 0L,
                        shares.toLongOrNull() ?: 0L,
                        duration.toIntOrNull() ?: 30
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
