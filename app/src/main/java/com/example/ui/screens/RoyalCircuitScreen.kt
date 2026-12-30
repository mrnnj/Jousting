package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.CircuitBoss
import com.example.game.RoyalCircuitCatalog
import com.example.ui.components.DoubleBorderCard
import com.example.ui.components.HeraldicShieldCrest
import com.example.ui.components.HeraldicTagPill
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.HeraldicGold
import com.example.ui.theme.HeraldicGoldLight

@Composable
fun RoyalCircuitScreen(
    defeatedBossIds: Set<String>,
    onBack: () -> Unit,
    onChallengeBoss: (CircuitBoss) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val bosses = RoyalCircuitCatalog.bosses
    val defeatedCount = bosses.count { it.id in defeatedBossIds }
    val progress = defeatedCount / bosses.size.toFloat()

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 620.dp).fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("circuit_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("The Royal Circuit", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Defeat all 6 champions to claim the Imperial Pavilion",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                HeraldicTagPill(
                    text = "$defeatedCount / ${bosses.size}",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    icon = Icons.Default.EmojiEvents,
                )
            }

            // Progress bar banner
            DoubleBorderCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
                borderColor = HeraldicGold,
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (defeatedCount == bosses.size) "Grand Champion of the Realm!" else "Circuit Progress",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        )
                        Text(
                            text = if (defeatedCount == bosses.size) "Imperial Arena Unlocked" else "Beat #4 FrostFX · #5 FlameFX · #6 Arena",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                        color = HeraldicGold,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(bosses, key = { it.id }) { boss ->
                    val defeated = boss.id in defeatedBossIds
                    // Boss 1 is always unlocked; each subsequent boss unlocks when the previous is defeated
                    val unlocked = boss.order == 1 || bosses.firstOrNull { it.order == boss.order - 1 }?.id in defeatedBossIds
                    BossLadderCard(
                        boss = boss,
                        defeated = defeated,
                        unlocked = unlocked,
                        onChallenge = { onChallengeBoss(boss) },
                    )
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun BossLadderCard(
    boss: CircuitBoss,
    defeated: Boolean,
    unlocked: Boolean,
    onChallenge: () -> Unit,
) {
    val accent = when {
        defeated -> ForestEmerald
        unlocked -> boss.arenaTheme.frameAccent
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    }

    DoubleBorderCard(
        modifier = Modifier.fillMaxWidth().testTag("boss_card_${boss.id}"),
        borderColor = accent,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Step badge + 3D Heraldic Crest
                Box(contentAlignment = Alignment.BottomEnd) {
                    HeraldicShieldCrest(
                        heraldry = boss.coatOfArms.primary.toBaseHeraldry(),
                        pattern = boss.coatOfArms.division.toBasePattern(),
                        coatOfArms = boss.coatOfArms,
                        size = 56.dp,
                    )
                    Surface(
                        modifier = Modifier.size(22.dp),
                        shape = CircleShape,
                        color = when {
                            defeated -> ForestEmerald
                            unlocked -> HeraldicGold
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            when {
                                defeated -> Icon(Icons.Default.Check, contentDescription = "Defeated", tint = Color.White, modifier = Modifier.size(13.dp))
                                unlocked -> Text("${boss.order}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), color = Color(0xFF1F140A))
                                else -> Icon(Icons.Default.Lock, contentDescription = "Locked", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = boss.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                        if (defeated) {
                            HeraldicTagPill(
                                text = "Vanquished",
                                containerColor = ForestEmerald.copy(alpha = 0.16f),
                                contentColor = ForestEmerald,
                            )
                        }
                    }
                    Text(
                        text = boss.epithet,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "\"${boss.introLine}\"",
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Arena / Style / Reward chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HeraldicTagPill(
                    text = boss.arenaTheme.label,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    icon = Icons.Default.Place,
                )
                HeraldicTagPill(
                    text = "${boss.difficulty.label} · ${boss.signatureStyle}",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Reward: ${boss.rewardLabel}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (defeated) ForestEmerald else HeraldicGold,
                )
                Button(
                    onClick = onChallenge,
                    enabled = unlocked,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp).testTag("challenge_boss_${boss.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (defeated) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    ),
                ) {
                    Icon(
                        imageVector = if (unlocked) Icons.Default.PlayArrow else Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (defeated) "Rematch" else if (unlocked) "Challenge" else "Locked")
                }
            }
        }
    }
}
