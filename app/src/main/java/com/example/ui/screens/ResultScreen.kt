package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.BadgeDefinition
import com.example.game.FinishReason
import com.example.game.JoustState
import com.example.game.RiderSlot
import com.example.game.RiderState
import com.example.game.ShareScrollGenerator
import com.example.game.TournamentOath
import com.example.ui.components.BadgeMedallion
import com.example.ui.components.DoubleBorderCard
import com.example.ui.components.HeraldicShieldCrest
import com.example.ui.components.HeraldicTagPill
import com.example.ui.components.ParchmentOrnamentDivider
import com.example.ui.components.TacticsBreakdownCard
import com.example.ui.components.VictoryPetalBurst
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.HeraldicGold

@Composable
fun ResultScreen(
    state: JoustState,
    newlyUnlockedBadges: List<BadgeDefinition> = emptyList(),
    onOpenBadges: () -> Unit = {},
    onRematch: () -> Unit,
    onReturnHome: () -> Unit,
    onReturnBracket: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler {
        if (state.isTournamentMatch) onReturnBracket() else onReturnHome()
    }

    val context = LocalContext.current
    val result = state.result
    val winnerRider = result?.winner?.let { state.rider(it) }
    val headline = when (result?.reason) {
        FinishReason.UNHORSED -> "UNHORSED!"
        FinishReason.DOUBLE_UNHORSED -> "DOUBLE UNHORSING!"
        FinishReason.DISQUALIFIED -> "DISQUALIFIED!"
        FinishReason.HONORABLE_DRAW -> "HONORABLE DRAW"
        FinishReason.TIE_BREAKER_BRUISES -> "VICTORY BY BRUISES"
        else -> "JOUST CONCLUDED"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DoubleBorderCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = MaterialTheme.colorScheme.secondary,
                innerTint = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = if (winnerRider != null) Icons.Default.EmojiEvents else Icons.Default.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(44.dp),
                    )
                    Spacer(Modifier.height(6.dp))
                    HeraldicTagPill(
                        text = headline,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(Modifier.height(12.dp))
                    if (winnerRider != null) {
                        HeraldicShieldCrest(
                            heraldry = winnerRider.profile.heraldry,
                            pattern = winnerRider.profile.pattern,
                            coatOfArms = winnerRider.profile.resolvedCoatOfArms,
                            size = 76.dp,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = winnerRider.profile.name,
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            textAlign = TextAlign.Center,
                        )
                        if (winnerRider.profile.motto.isNotBlank()) {
                            Text(
                                text = "“${winnerRider.profile.motto}”",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary,
                                textAlign = TextAlign.Center,
                            )
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            HeraldicShieldCrest(heraldry = state.riderA.profile.heraldry, pattern = state.riderA.profile.pattern, coatOfArms = state.riderA.profile.resolvedCoatOfArms, size = 60.dp)
                            HeraldicShieldCrest(heraldry = state.riderB.profile.heraldry, pattern = state.riderB.profile.pattern, coatOfArms = state.riderB.profile.resolvedCoatOfArms, size = 60.dp)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Honors Shared",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = result?.summaryText.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center,
                    )
                    if (state.lastFlorinsEarned > 0) {
                        Spacer(Modifier.height(10.dp))
                        HeraldicTagPill(
                            text = "+${state.lastFlorinsEarned} Tourney Florins",
                            containerColor = HeraldicGold.copy(alpha = 0.24f),
                            contentColor = MaterialTheme.colorScheme.secondary,
                            icon = Icons.Default.MonetizationOn,
                        )
                    }
                    if (state.activeOath != TournamentOath.NONE) {
                        val fulfilled = state.activeOath.isFulfilled(state)
                        Spacer(Modifier.height(6.dp))
                        HeraldicTagPill(
                            text = if (fulfilled) "✓ ${state.activeOath.title} (+${state.activeOath.bonusFlorins} F)"
                            else "${state.activeOath.title}: Unfulfilled",
                            containerColor = if (fulfilled) ForestEmerald.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (fulfilled) ForestEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            if (newlyUnlockedBadges.isNotEmpty()) {
                DoubleBorderCard(
                    modifier = Modifier.fillMaxWidth().testTag("result_new_badges_card"),
                    borderColor = HeraldicGold,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        HeraldicTagPill(
                            text = if (newlyUnlockedBadges.size == 1) "NEW BADGE EARNED!" else "${newlyUnlockedBadges.size} NEW BADGES EARNED!",
                            containerColor = HeraldicGold.copy(alpha = 0.22f),
                            contentColor = MaterialTheme.colorScheme.secondary,
                            icon = Icons.Default.EmojiEvents,
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                        ) {
                            newlyUnlockedBadges.forEach { badge ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.width(88.dp),
                                ) {
                                    BadgeMedallion(badge = badge, unlocked = true, size = 58.dp, showRibbons = true)
                                    Text(
                                        text = badge.title,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                    )
                                    Text(
                                        text = "+${badge.tier.points} HP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onOpenBadges,
                            modifier = Modifier.height(48.dp).testTag("result_view_badges_button"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("View All Badges", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            // Side-by-side Rider Score Sheets (matching PDF p.9)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                RiderSummarySheet(
                    rider = state.riderA,
                    isWinner = result?.winner == RiderSlot.A,
                    modifier = Modifier.weight(1f),
                )
                RiderSummarySheet(
                    rider = state.riderB,
                    isWinner = result?.winner == RiderSlot.B,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(14.dp))

            // Rival Breakdown & Tactics Coach
            TacticsBreakdownCard(state = state)

            Spacer(Modifier.height(14.dp))

            // Per-run Breakdown
            if (state.runHistory.isNotEmpty()) {
                DoubleBorderCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Chronicle of Runs",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        state.runHistory.forEachIndexed { idx, rec ->
                            if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Run ${rec.runNumber}" + if (rec.failureBy != null) " (Failure to Start)" else "",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                                if (rec.failureBy != null) {
                                    Text(
                                        text = "${state.rider(rec.failureBy).profile.name} stopped short of X. Opponent gained +1 pt.",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                } else {
                                    val sA = rec.strikeA
                                    val sB = rec.strikeB
                                    Text(
                                        text = "${state.riderA.profile.name} (${rec.tacticA?.displayName ?: "-"}): ${sA?.finalBlow?.label ?: "-"} (${sA?.pointsScored ?: 0} pts)" +
                                            if (sA?.lanceBroken == true) " + Broken" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    Text(
                                        text = "${state.riderB.profile.name} (${rec.tacticB?.displayName ?: "-"}): ${sB?.finalBlow?.label ?: "-"} (${sB?.pointsScored ?: 0} pts)" +
                                            if (sB?.lanceBroken == true) " + Broken" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            ParchmentOrnamentDivider()
            Spacer(Modifier.height(16.dp))

            if (state.isTournamentMatch) {
                Button(
                    onClick = onReturnBracket,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("result_bracket_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.action_advance_bracket), style = MaterialTheme.typography.labelLarge)
                }
            } else {
                Button(
                    onClick = onRematch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("result_rematch_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.action_rematch), style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = { ShareScrollGenerator.shareVictoryScroll(context, state) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("share_victory_scroll_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.secondary),
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Share Victory Scroll", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = onReturnHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("result_home_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
            ) {
                Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.action_return_lists), style = MaterialTheme.typography.labelLarge)
            }
        }
        if (result?.winner == RiderSlot.A || result?.reason == FinishReason.UNHORSED) {
            VictoryPetalBurst(trigger = "${state.currentRun}_${state.riderA.score}_${state.riderB.score}")
        }
    }
}

@Composable
private fun RiderSummarySheet(
    rider: RiderState,
    isWinner: Boolean,
    modifier: Modifier = Modifier,
) {
    DoubleBorderCard(
        modifier = modifier,
        borderColor = if (isWinner) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HeraldicShieldCrest(heraldry = rider.profile.heraldry, pattern = rider.profile.pattern, coatOfArms = rider.profile.resolvedCoatOfArms, size = 42.dp)
            Spacer(Modifier.height(6.dp))
            Text(
                text = rider.profile.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            Spacer(Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
            ) {
                Text(
                    text = "${rider.score}",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            StatLine("Broken Lances", "${rider.brokenLances}")
            StatLine("Bruises Taken", "${rider.bruises}")
            StatLine("Bruises Dealt", "${rider.bruisesInflicted}")
            if (rider.failuresToStart > 0) {
                StatLine("Fail to Start", "${rider.failuresToStart}")
            }
        }
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
    }
}
