package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.BadgeProgress
import com.example.game.CloudUserProfile
import com.example.game.CoatOfArms
import com.example.game.KnightHeraldry
import com.example.game.LeaderboardEntry
import com.example.game.MatchRecord
import com.example.game.ShieldPattern
import com.example.game.TitleCatalog
import com.example.ui.components.DoubleBorderCard
import com.example.ui.components.HeraldicShieldCrest
import com.example.ui.components.HeraldicTagPill
import com.example.ui.components.ParchmentOrnamentDivider
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.HeraldicGold
import com.example.ui.theme.HeraldicGoldLight

@Composable
fun ChronicleScreen(
    profile: CloudUserProfile?,
    matches: List<MatchRecord>,
    leaderboard: List<LeaderboardEntry>,
    badgeProgress: List<BadgeProgress>,
    initialTab: Int = 0,
    currentUid: String,
    onBack: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    val earnedBadges = remember(badgeProgress) { badgeProgress.count { it.unlocked } }
    val safeProfile = profile ?: CloudUserProfile(userId = currentUid)
    val titles = remember(safeProfile) { TitleCatalog.evaluateTitles(safeProfile) }
    val favTactic = remember(safeProfile) {
        val pairs = listOf(
            "Lunge" to safeProfile.lungeCount,
            "Shield" to safeProfile.shieldCount,
            "Counter" to safeProfile.counterCount,
        )
        val top = pairs.maxByOrNull { it.second }
        if (top != null && top.second > 0) top.first else "—"
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 620.dp).fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("chronicle_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "Chronicle & Standings",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onSignOut, modifier = Modifier.testTag("sign_out_button")) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out")
                }
            }

            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Chronicle", maxLines = 1) },
                    modifier = Modifier.testTag("tab_chronicle"),
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Badges ($earnedBadges)", maxLines = 1) },
                    modifier = Modifier.testTag("tab_badges"),
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Leaders", maxLines = 1) },
                    modifier = Modifier.testTag("tab_leaderboard"),
                )
            }

            if (selectedTab == 1) {
                BadgesShowcaseTab(badgeProgress = badgeProgress)
            } else if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        DoubleBorderCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    HeraldicShieldCrest(
                                        heraldry = KnightHeraldry.fromId(safeProfile.heraldryId),
                                        pattern = ShieldPattern.fromId(safeProfile.shieldPattern),
                                        coatOfArms = CoatOfArms.decode(
                                            safeProfile.coatOfArms,
                                            KnightHeraldry.fromId(safeProfile.heraldryId),
                                            ShieldPattern.fromId(safeProfile.shieldPattern),
                                        ),
                                        size = 60.dp,
                                    )
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = safeProfile.knightName,
                                            style = MaterialTheme.typography.titleLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = safeProfile.activeTitle,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.secondary,
                                        )
                                        if (safeProfile.motto.isNotBlank()) {
                                            Text(
                                                text = "“${safeProfile.motto}”",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                    HeraldicTagPill(
                                        text = "${safeProfile.renown} Renown",
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        icon = Icons.Default.WorkspacePremium,
                                    )
                                }

                                Spacer(Modifier.height(14.dp))
                                ParchmentOrnamentDivider()
                                Spacer(Modifier.height(12.dp))

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    CareerStatCell("Record", "${safeProfile.wins}-${safeProfile.losses}-${safeProfile.draws}")
                                    CareerStatCell("Streak", "${safeProfile.currentStreak} (Best ${safeProfile.bestStreak})")
                                    CareerStatCell("Favorite", favTactic)
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    CareerStatCell("Unhorsings", "${safeProfile.unhorsings}")
                                    CareerStatCell("Lances", "${safeProfile.brokenLances}")
                                    CareerStatCell("Crowns", "${safeProfile.tournamentsWon}")
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Knightly Titles",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }

                    items(titles) { t ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = if (t.unlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = BorderStroke(
                                1.dp,
                                if (t.unlocked) HeraldicGold.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = if (t.unlocked) Icons.Default.MilitaryTech else Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = if (t.unlocked) HeraldicGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = t.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    )
                                    Text(
                                        text = t.requirement,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (t.unlocked) {
                                    HeraldicTagPill(
                                        text = "Earned",
                                        containerColor = ForestEmerald.copy(alpha = 0.14f),
                                        contentColor = ForestEmerald,
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Recent Bouts",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }

                    if (matches.isEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            ) {
                                Text(
                                    text = "No bouts recorded yet. Ride to the lists to carve your legend!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp),
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    } else {
                        items(matches, key = { it.id.ifBlank { "${it.opponentName}_${it.playerScore}_${it.createdAt?.seconds}" } }) { rec ->
                            MatchHistoryRow(rec)
                        }
                    }

                    item {
                        OutlinedButton(
                            onClick = onSignOut,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Sign Out of Google Account")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (leaderboard.isEmpty()) {
                        item {
                            DoubleBorderCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = HeraldicGold, modifier = Modifier.size(40.dp))
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = "No standings published yet. Complete a joust to claim the throne!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    } else {
                        itemsIndexed(leaderboard, key = { idx, item -> item.userId.ifBlank { "row_$idx" } }) { index, entry ->
                            val isMe = entry.userId == currentUid
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = if (isMe) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    if (isMe) 2.dp else 1.dp,
                                    if (index == 0) HeraldicGoldLight else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                ),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "#${index + 1}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (index < 3) HeraldicGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(34.dp),
                                    )
                                    HeraldicShieldCrest(
                                        heraldry = KnightHeraldry.fromId(entry.heraldryId),
                                        pattern = ShieldPattern.fromId(entry.shieldPattern),
                                        coatOfArms = CoatOfArms.decode(
                                            entry.coatOfArms,
                                            KnightHeraldry.fromId(entry.heraldryId),
                                            ShieldPattern.fromId(entry.shieldPattern),
                                        ),
                                        size = 40.dp,
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.knightName + if (isMe) " (You)" else "",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${entry.activeTitle} · ${entry.wins}W · ${entry.tournamentsWon} Crowns",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "${entry.renown}",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = "Renown",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CareerStatCell(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MatchHistoryRow(rec: MatchRecord) {
    val badgeBg = when (rec.outcome) {
        "WIN" -> ForestEmerald.copy(alpha = 0.14f)
        "LOSS" -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.secondaryContainer
    }
    val badgeFg = when (rec.outcome) {
        "WIN" -> ForestEmerald
        "LOSS" -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSecondaryContainer
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HeraldicShieldCrest(
                heraldry = KnightHeraldry.fromId(rec.opponentHeraldry),
                size = 34.dp,
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "vs ${rec.opponentName}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${rec.mode.replace('_', ' ')} · ${rec.reason}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = "${rec.playerScore}–${rec.opponentScore}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(end = 8.dp),
            )
            HeraldicTagPill(text = rec.outcome, containerColor = badgeBg, contentColor = badgeFg)
        }
    }
}
