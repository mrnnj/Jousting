package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.HeartBroken
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.ArenaTheme
import com.example.game.ChargePace
import com.example.game.ClashEffect
import com.example.game.HelmPlume
import com.example.game.HorseCoat
import com.example.game.JoustPhase
import com.example.game.JoustState
import com.example.game.LanceStyle
import com.example.game.RiderSlot
import com.example.game.RiderState
import com.example.game.TacticCard
import com.example.game.TournamentOath
import com.example.ui.components.HeraldicShieldCrest
import com.example.ui.components.HeraldicTagPill
import com.example.ui.components.JoustCeremonyCard
import com.example.ui.components.JoustFieldCanvas
import com.example.ui.components.ShakeToRollEffect
import com.example.ui.components.bannerColor
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.HeraldicGold
import com.example.ui.theme.HeraldicGoldLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JoustScreen(
    state: JoustState,
    isDark: Boolean,
    hapticsEnabled: Boolean,
    verticalFieldMode: Boolean,
    chargePace: ChargePace,
    arenaTheme: ArenaTheme,
    clashEffect: ClashEffect = ClashEffect.CLASSIC_WOOD,
    horseCoatA: HorseCoat = HorseCoat.BAY,
    lanceStyleA: LanceStyle = LanceStyle.ASH,
    helmPlumeA: HelmPlume = HelmPlume.TRIM,
    ambientEnabled: Boolean = false,
    onBack: () -> Unit,
    onOpenRules: () -> Unit,
    onToggleVerticalField: () -> Unit,
    onCycleChargePace: () -> Unit,
    onCycleArenaTheme: () -> Unit,
    onToggleAmbient: () -> Unit = {},
    onClaimRoyalFavor: () -> Unit = {},
    onSelectOath: (TournamentOath) -> Unit = {},
    onDismissCeremony: () -> Unit = {},
    onSelectTactic: (RiderSlot, TacticCard) -> Unit,
    onConfirmHandoff: () -> Unit,
    onRollKick: () -> Unit,
    onRollCharge: () -> Unit,
    onRestartAfterFailure: () -> Unit,
    onRevealTactics: () -> Unit,
    onRollTasteOfTheLance: () -> Unit,
    onRollInjury: () -> Unit,
    onAdvanceRunSummary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val haptics = LocalHapticFeedback.current
    var showLogSheet by remember { mutableStateOf(false) }

    val showCeremony = !state.ceremonyDone && state.currentRun == 1 && state.phase == JoustPhase.SELECT_TACTIC_A
    val canShakeRoll = !showCeremony && state.phase in setOf(
        JoustPhase.THE_KICK,
        JoustPhase.THE_CHARGE,
        JoustPhase.TASTE_OF_THE_LANCE,
    )
    ShakeToRollEffect(enabled = canShakeRoll) {
        when (state.phase) {
            JoustPhase.THE_KICK -> onRollKick()
            JoustPhase.THE_CHARGE -> onRollCharge()
            JoustPhase.TASTE_OF_THE_LANCE -> {
                val needsInjury = state.riderA.lastStrike?.pendingInjuryRoll == true ||
                    state.riderB.lastStrike?.pendingInjuryRoll == true
                if (needsInjury) onRollInjury() else onRollTasteOfTheLance()
            }
            else -> Unit
        }
    }

    LaunchedEffect(state.impactFlashToken) {
        if (hapticsEnabled && state.impactFlashToken > 0) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }
    LaunchedEffect(state.diceRollToken) {
        if (hapticsEnabled && state.diceRollToken > 0) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    Box(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top Match Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("joust_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                    Column {
                        Text(
                            text = if (state.suddenDeathActive) "SUDDEN DEATH · RUN ${state.currentRun}"
                            else state.tournamentMatchLabel ?: "RUN ${state.currentRun} OF ${state.maxRuns}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (state.suddenDeathActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (state.tournamentMatchLabel != null) "Run ${state.currentRun} of ${state.maxRuns}"
                            else when (state.phase) {
                                JoustPhase.SELECT_TACTIC_A, JoustPhase.SELECT_TACTIC_B, JoustPhase.HANDOFF_TO_B -> "Choose Tactics"
                                JoustPhase.THE_KICK -> "The Kick"
                                JoustPhase.THE_CHARGE -> "The Charge"
                                JoustPhase.FAILURE_TO_START -> "Failure to Start"
                                JoustPhase.REVEAL_TACTICS -> "Point of Contact"
                                JoustPhase.TASTE_OF_THE_LANCE -> "Taste of the Lance"
                                JoustPhase.RUN_SUMMARY -> "Run Complete"
                                JoustPhase.JOUST_OVER -> "Joust Over"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(36.dp)
                            .clickable(onClick = onCycleChargePace)
                            .testTag("charge_pace_chip"),
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.Speed, contentDescription = "Charge pace", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
                            Spacer(Modifier.width(4.dp))
                            Text(chargePace.label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                    IconButton(onClick = onToggleAmbient, modifier = Modifier.testTag("joust_ambient_toggle")) {
                        Icon(
                            imageVector = if (ambientEnabled) Icons.Default.MusicNote else Icons.Default.MusicOff,
                            contentDescription = "Toggle ambient crowd sound",
                            tint = if (ambientEnabled) HeraldicGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        )
                    }
                    IconButton(onClick = onCycleArenaTheme, modifier = Modifier.testTag("cycle_arena_theme_button")) {
                        Icon(
                            imageVector = Icons.Default.Landscape,
                            contentDescription = "Change arena theme: ${arenaTheme.label}",
                            tint = arenaTheme.frameAccent,
                        )
                    }
                    IconButton(onClick = onToggleVerticalField, modifier = Modifier.testTag("toggle_field_orientation")) {
                        Icon(
                            imageVector = if (verticalFieldMode) Icons.Default.SwapHoriz else Icons.Default.SwapVert,
                            contentDescription = "Toggle horizontal or vertical field",
                        )
                    }
                    IconButton(onClick = { showLogSheet = true }, modifier = Modifier.testTag("open_log_button")) {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = stringResource(R.string.action_chronicle))
                    }
                    IconButton(onClick = onOpenRules, modifier = Modifier.testTag("joust_rules_button")) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = stringResource(R.string.action_rules), tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Dynamic Herald Callout Ticker
            if (state.heraldCallout.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, HeraldicGold.copy(alpha = 0.55f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = state.heraldCallout,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Side-by-side Rider Scoreboard Shields
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RiderScoreShieldCard(
                    rider = state.riderA,
                    isActive = (state.phase == JoustPhase.THE_CHARGE && state.activeChargeRider == RiderSlot.A) ||
                        state.phase == JoustPhase.SELECT_TACTIC_A,
                    traitsEnabled = state.houseRules.heroicTraitsEnabled,
                    modifier = Modifier.weight(1f),
                )
                RiderScoreShieldCard(
                    rider = state.riderB,
                    isActive = (state.phase == JoustPhase.THE_CHARGE && state.activeChargeRider == RiderSlot.B) ||
                        state.phase == JoustPhase.SELECT_TACTIC_B,
                    traitsEnabled = state.houseRules.heroicTraitsEnabled,
                    modifier = Modifier.weight(1f),
                )
            }

            // Active Oath tracker chip
            if (state.activeOath != TournamentOath.NONE && !showCeremony) {
                val fulfilled = state.activeOath.isFulfilled(state)
                Spacer(Modifier.height(4.dp))
                HeraldicTagPill(
                    text = if (fulfilled) "✓ ${state.activeOath.title} (+${state.activeOath.bonusFlorins} F)"
                    else "Oath: ${state.activeOath.goal} (+${state.activeOath.bonusFlorins} F)",
                    containerColor = if (fulfilled) ForestEmerald.copy(alpha = 0.18f) else HeraldicGold.copy(alpha = 0.16f),
                    contentColor = if (fulfilled) ForestEmerald else MaterialTheme.colorScheme.secondary,
                )
            }

            Spacer(Modifier.height(8.dp))

            // Living 24-Space Themed Miniature Lists Diorama
            JoustFieldCanvas(
                state = state,
                arenaTheme = arenaTheme,
                clashEffect = clashEffect,
                horseCoatA = horseCoatA,
                lanceStyleA = lanceStyleA,
                helmPlumeA = helmPlumeA,
                isDark = isDark,
                verticalMode = verticalFieldMode,
            )

            Spacer(Modifier.height(8.dp))

            // Live Crowd Momentum Bar & Claim Royal Favor (+1 Strike)
            val favorReady = state.crowdHeat >= 60 && !state.royalFavorUsedA && state.phase != JoustPhase.JOUST_OVER
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                border = BorderStroke(
                    1.dp,
                    if (favorReady || state.royalFavorActiveA) HeraldicGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                ),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Whatshot,
                        contentDescription = "Crowd Heat",
                        tint = if (state.crowdHeat >= 60) HeraldicGold else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                state.royalFavorActiveA -> "Royal Favor ACTIVE (+1 Strike next clash!)"
                                canShakeRoll -> "Crowd Heat ${state.crowdHeat}% · Shake phone or tap to roll"
                                else -> "Crowd Heat ${state.crowdHeat}%" + if (state.royalFavorUsedA) " · Favor spent" else " · 60% unlocks Favor"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (state.royalFavorActiveA || favorReady) HeraldicGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (state.crowdHeat / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                            color = if (state.crowdHeat >= 60) HeraldicGold else MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surface,
                        )
                    }
                    if (favorReady) {
                        Button(
                            onClick = onClaimRoyalFavor,
                            colors = ButtonDefaults.buttonColors(containerColor = HeraldicGold, contentColor = androidx.compose.ui.graphics.Color(0xFF1F140A)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp).testTag("claim_royal_favor_button"),
                        ) {
                            Text("Favor +1", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black))
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Opening Lists Ceremony OR Phase Action Deck
            if (showCeremony) {
                JoustCeremonyCard(
                    state = state,
                    arenaTheme = arenaTheme,
                    onSelectOath = onSelectOath,
                    onStartJoust = onDismissCeremony,
                )
            } else AnimatedContent(
                targetState = state.phase,
                transitionSpec = {
                    (fadeIn() + slideInVertically { it / 10 })
                        .togetherWith(fadeOut() + slideOutVertically { -it / 10 })
                },
                label = "phase_panel",
            ) { phase ->
                when (phase) {
                    JoustPhase.SELECT_TACTIC_A -> SelectTacticPanel(
                        state = state,
                        slot = RiderSlot.A,
                        onConfirmTactic = { onSelectTactic(RiderSlot.A, it) },
                    )
                    JoustPhase.HANDOFF_TO_B -> HandoffCurtainPanel(
                        nextKnightName = state.riderB.profile.name,
                        nextHeraldry = state.riderB.profile.heraldry,
                        nextPattern = state.riderB.profile.pattern,
                        nextCoatOfArms = state.riderB.profile.resolvedCoatOfArms,
                        onReady = onConfirmHandoff,
                    )
                    JoustPhase.SELECT_TACTIC_B -> SelectTacticPanel(
                        state = state,
                        slot = RiderSlot.B,
                        onConfirmTactic = { onSelectTactic(RiderSlot.B, it) },
                    )
                    JoustPhase.THE_KICK -> KickPhasePanel(
                        state = state,
                        isBusy = false,
                        onRollKick = onRollKick,
                    )
                    JoustPhase.THE_CHARGE -> ChargePhasePanel(
                        state = state,
                        isBusy = false,
                        onRollCharge = onRollCharge,
                    )
                    JoustPhase.FAILURE_TO_START -> FailureToStartPanel(
                        state = state,
                        onRestart = onRestartAfterFailure,
                    )
                    JoustPhase.REVEAL_TACTICS -> RevealTacticsPanel(
                        state = state,
                        onReveal = onRevealTactics,
                    )
                    JoustPhase.TASTE_OF_THE_LANCE -> TasteOfLancePanel(
                        state = state,
                        isBusy = false,
                        onRollStrike = onRollTasteOfTheLance,
                        onRollInjury = onRollInjury,
                    )
                    JoustPhase.RUN_SUMMARY -> RunSummaryPanel(
                        state = state,
                        onContinue = onAdvanceRunSummary,
                    )
                    JoustPhase.JOUST_OVER -> Spacer(Modifier.height(1.dp))
                }
            }

            // Latest Chronicle Ticker
            val latestLog = state.logs.lastOrNull()
            if (latestLog != null) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    onClick = { showLogSheet = true },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HeraldicTagPill(
                            text = "R${latestLog.runNumber}",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = latestLog.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showLogSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLogSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
                Text(text = "Chronicle of the Lists", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.fillMaxWidth().height(320.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(state.logs.reversed(), key = { it.id }) { entry ->
                        Column {
                            Text(
                                text = "Run ${entry.runNumber} · ${entry.text}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (entry.isHighlight) FontWeight.Bold else FontWeight.Normal,
                                ),
                                color = if (entry.isHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(4.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun RiderScoreShieldCard(
    rider: RiderState,
    isActive: Boolean,
    traitsEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val accent = rider.profile.heraldry.bannerColor()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isActive) 2.2.dp else 1.2.dp,
            color = if (isActive) accent else MaterialTheme.colorScheme.outline,
        ),
        shadowElevation = if (isActive) 4.dp else 1.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HeraldicShieldCrest(
                heraldry = rider.profile.heraldry,
                pattern = rider.profile.pattern,
                coatOfArms = rider.profile.resolvedCoatOfArms,
                size = 38.dp,
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = rider.profile.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (rider.bruises > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.HeartBroken, contentDescription = "Bruises", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("-${rider.bruises}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.error)
                        }
                    }
                    if (rider.failuresToStart > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = "Fail warning", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("X${rider.failuresToStart}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                    if (rider.bruises == 0 && rider.failuresToStart == 0) {
                        Text(
                            text = if (traitsEnabled && rider.profile.trait.id != "none") rider.profile.trait.label
                            else if (rider.brokenLances > 0) "${rider.brokenLances} broken" else "Fresh",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(9.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.secondary),
            ) {
                Text(
                    text = "${rider.score}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                )
            }
        }
    }
}
