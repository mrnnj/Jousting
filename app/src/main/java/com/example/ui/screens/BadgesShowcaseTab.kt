package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.AchievementCatalog
import com.example.game.BadgeCategory
import com.example.game.BadgeProgress
import com.example.game.BadgeTier
import com.example.ui.components.BadgeMedallion
import com.example.ui.components.DoubleBorderCard
import com.example.ui.components.HeraldicTagPill
import com.example.ui.components.ParchmentOrnamentDivider
import com.example.ui.components.rimColors
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.HeraldicGold

@Composable
fun BadgesShowcaseTab(
    badgeProgress: List<BadgeProgress>,
    modifier: Modifier = Modifier,
) {
    var selectedCategory by remember { mutableStateOf<BadgeCategory?>(null) }
    var unlockedOnly by remember { mutableStateOf(false) }
    var inspected by remember { mutableStateOf<BadgeProgress?>(null) }

    val unlockedCount = remember(badgeProgress) { badgeProgress.count { it.unlocked } }
    val totalCount = badgeProgress.size
    val honorPoints = remember(badgeProgress) { AchievementCatalog.honorPoints(badgeProgress) }
    val honorRank = remember(honorPoints) { AchievementCatalog.honorRank(honorPoints) }
    val completion = if (totalCount == 0) 0f else unlockedCount.toFloat() / totalCount.toFloat()

    val filtered = remember(badgeProgress, selectedCategory, unlockedOnly) {
        badgeProgress.filter { item ->
            val catOk = selectedCategory == null || item.badge.category == selectedCategory
            val lockOk = !unlockedOnly || item.unlocked
            catOk && lockOk
        }.sortedWith(
            compareByDescending<BadgeProgress> { it.unlocked }
                .thenByDescending { it.fraction }
                .thenBy { it.badge.tier.order }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Summary Hero Card
        item {
            DoubleBorderCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = HeraldicGold.copy(alpha = 0.85f),
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(50.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(11.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "HONOR RANK",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            Text(
                                text = honorRank,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "$unlockedCount of $totalCount Badges Earned",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        HeraldicTagPill(
                            text = "$honorPoints HP",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            icon = Icons.Default.EmojiEvents,
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { completion },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = HeraldicGold,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    ParchmentOrnamentDivider()
                    Spacer(Modifier.height(10.dp))

                    // Tier Tallies
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        BadgeTier.entries.forEach { tier ->
                            val earned = badgeProgress.count { it.unlocked && it.badge.tier == tier }
                            val total = badgeProgress.count { it.badge.tier == tier }
                            val (_, midColor, _) = tier.rimColors()
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$earned/$total",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (earned > 0) midColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = tier.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Category Filters
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("All (${badgeProgress.size})", maxLines = 1) },
                    modifier = Modifier.height(48.dp).testTag("badge_filter_all"),
                )
                BadgeCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat.label, maxLines = 1) },
                        modifier = Modifier.height(48.dp).testTag("badge_filter_${cat.name.lowercase()}"),
                    )
                }
                FilterChip(
                    selected = unlockedOnly,
                    onClick = { unlockedOnly = !unlockedOnly },
                    label = { Text("Earned", maxLines = 1) },
                    modifier = Modifier.height(48.dp).testTag("badge_filter_earned"),
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                ) {
                    Text(
                        text = "No earned badges match this filter yet. Ride out and claim your first honor!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            }
        } else {
            items(filtered, key = { it.badge.id }) { item ->
                BadgeRowCard(
                    item = item,
                    onClick = { inspected = item },
                )
            }
        }
    }

    inspected?.let { detail ->
        BadgeDetailDialog(
            item = detail,
            onDismiss = { inspected = null },
        )
    }
}

@Composable
private fun BadgeRowCard(
    item: BadgeProgress,
    onClick: () -> Unit,
) {
    val badge = item.badge
    val (_, rimMid, _) = badge.tier.rimColors()
    val borderColor = if (item.unlocked) rimMid.copy(alpha = 0.85f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    val bgColor = if (item.unlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("badge_card_${badge.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(if (item.unlocked) 1.6.dp else 1.dp, borderColor),
        shadowElevation = if (item.unlocked) 3.dp else 0.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BadgeMedallion(
                badge = badge,
                unlocked = item.unlocked,
                size = 56.dp,
                showRibbons = true,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = badge.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (item.unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (item.unlocked) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Earned",
                            tint = ForestEmerald,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Text(
                    text = badge.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LinearProgressIndicator(
                        progress = { item.fraction },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = if (item.unlocked) ForestEmerald else rimMid,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                    Text(
                        text = "${item.current}/${badge.target}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                HeraldicTagPill(
                    text = badge.tier.label,
                    containerColor = if (item.unlocked) rimMid.copy(alpha = 0.22f) else Color.Gray.copy(alpha = 0.16f),
                    contentColor = if (item.unlocked) rimMid else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "+${badge.tier.points} HP",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun BadgeDetailDialog(
    item: BadgeProgress,
    onDismiss: () -> Unit,
) {
    val badge = item.badge
    val (_, rimMid, _) = badge.tier.rimColors()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BadgeMedallion(badge = badge, unlocked = item.unlocked, size = 104.dp, showRibbons = true)
                Spacer(Modifier.height(6.dp))
                HeraldicTagPill(
                    text = "${badge.tier.label} · ${badge.category.label}",
                    containerColor = rimMid.copy(alpha = 0.20f),
                    contentColor = rimMid,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = badge.title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = badge.description,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "“${badge.flavor}”",
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(2.dp))
                LinearProgressIndicator(
                    progress = { item.fraction },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                    color = if (item.unlocked) ForestEmerald else rimMid,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
                Text(
                    text = if (item.unlocked) "EARNED · +${badge.tier.points} Honor Points"
                    else "Progress: ${item.current} / ${badge.target} · Worth ${badge.tier.points} HP",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (item.unlocked) ForestEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Close") }
        },
    )
}
