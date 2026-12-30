package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.BlowType
import com.example.game.CoatOfArms
import com.example.game.InjuryOutcome
import com.example.game.JoustEngine
import com.example.game.JoustState
import com.example.game.KnightHeraldry
import com.example.game.KnightTrait
import com.example.game.LanceStrikeResult
import com.example.game.RiderSlot
import com.example.game.ShieldPattern
import com.example.game.StrikeOdds
import com.example.game.TacticAdvantage
import com.example.game.TacticCard
import com.example.ui.components.DieFace
import com.example.ui.components.DoubleBorderCard
import com.example.ui.components.HeraldicShieldCrest
import com.example.ui.components.HeraldicTagPill
import com.example.ui.components.TacticCardImage
import com.example.ui.components.accentColor
import com.example.ui.components.bannerColor

@Composable
fun SelectTacticPanel(
    state: JoustState,
    slot: RiderSlot,
    onConfirmTactic: (TacticCard) -> Unit,
) {
    val activeKnight = state.rider(slot).profile
    var chosen by remember(state.currentRun, slot) { mutableStateOf<TacticCard?>(null) }

    DoubleBorderCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            HeraldicTagPill(
                text = "STEP 2 · SECRET TACTIC",
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(Modifier.height(6.dp))
            Text("${activeKnight.name}, Choose Your Tactic", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Text("Placed face down until Point of Contact", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TacticCard.entries.forEach { card ->
                    val isSelected = chosen == card
                    val accent = card.accentColor()
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .testTag("tactic_card_${card.name.lowercase()}")
                            .clickable { chosen = card },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(if (isSelected) 2.5.dp else 1.dp, if (isSelected) accent else MaterialTheme.colorScheme.outline),
                        shadowElevation = if (isSelected) 4.dp else 1.dp,
                    ) {
                        Column(modifier = Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))) {
                                TacticCardImage(tactic = card, contentDescription = card.displayName, modifier = Modifier.fillMaxWidth())
                                if (isSelected) {
                                    Surface(
                                        color = accent,
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(22.dp),
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = Color.White, modifier = Modifier.padding(2.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(card.displayName.uppercase(), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = if (isSelected) accent else MaterialTheme.colorScheme.onSurface, maxLines = 1)
                            Text(
                                text = when (card) {
                                    TacticCard.LUNGE -> "Beats Counter\n+1 Strike"
                                    TacticCard.SHIELD -> "Beats Lunge\nHeavy → Light"
                                    TacticCard.COUNTER -> "Beats Shield\n+1 Strike"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Button(
                onClick = { chosen?.let(onConfirmTactic) },
                enabled = chosen != null,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("lock_tactic_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (chosen != null) "Lock In ${chosen!!.displayName}" else "Select a Tactic Card", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun HandoffCurtainPanel(
    nextKnightName: String,
    nextHeraldry: KnightHeraldry,
    nextPattern: ShieldPattern = ShieldPattern.STRIPE,
    nextCoatOfArms: CoatOfArms? = null,
    onReady: () -> Unit,
) {
    DoubleBorderCard(modifier = Modifier.fillMaxWidth(), borderColor = MaterialTheme.colorScheme.secondary) {
        Column(modifier = Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            HeraldicShieldCrest(heraldry = nextHeraldry, pattern = nextPattern, coatOfArms = nextCoatOfArms, size = 60.dp)
            Spacer(Modifier.height(10.dp))
            Text("Pass the Device", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "Rider 1's tactic is hidden face down.\nHand over to $nextKnightName to choose secretly.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onReady,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("handoff_ready_button"),
                colors = ButtonDefaults.buttonColors(containerColor = nextHeraldry.bannerColor()),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(stringResource(R.string.action_ready_handoff), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun KickPhasePanel(state: JoustState, isBusy: Boolean, onRollKick: () -> Unit) {
    val kickA = state.riderA.lastKick
    val kickB = state.riderB.lastKick

    DoubleBorderCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            HeraldicTagPill(
                text = if (state.kickWasTie) "KICK TIE-BREAKER (NO MOVE)" else "STEP 3 · THE KICK",
                containerColor = if (state.kickWasTie) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
                contentColor = if (state.kickWasTie) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(Modifier.height(6.dp))
            Text(if (state.kickWasTie) "Tie! Re-roll for Charge Order" else "Roll 1D6 → Move D3 Spaces", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Text("Highest kick moves first on all Charges. Bruised knights take −1.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)

            if (kickA != null && kickB != null) {
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.riderA.profile.name, style = MaterialTheme.typography.labelMedium, color = state.riderA.profile.heraldry.bannerColor())
                        Spacer(Modifier.height(4.dp))
                        DieFace(kickA.rawDie, false, rollToken = state.diceRollToken, caption = if (kickA.penalty > 0) "${kickA.rawDie}-1=${kickA.effectiveValue}" else "${kickA.effectiveValue}")
                    }
                    Text("VS", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.secondary)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.riderB.profile.name, style = MaterialTheme.typography.labelMedium, color = state.riderB.profile.heraldry.bannerColor())
                        Spacer(Modifier.height(4.dp))
                        DieFace(kickB.rawDie, false, rollToken = state.diceRollToken, caption = if (kickB.penalty > 0) "${kickB.rawDie}-1=${kickB.effectiveValue}" else "${kickB.effectiveValue}")
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onRollKick,
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("roll_kick_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Default.Casino, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (state.kickWasTie) "Re-roll for Initiative" else stringResource(R.string.action_roll_kick), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun ChargePhasePanel(state: JoustState, isBusy: Boolean, onRollCharge: () -> Unit) {
    val activeSlot = state.activeChargeRider ?: RiderSlot.A
    val activeRider = state.rider(activeSlot)
    val isAiTurn = !activeRider.profile.isHuman
    val lastRoll = state.lastChargeRoll

    DoubleBorderCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                HeraldicTagPill("STEP 4 · THE CHARGE", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                state.kickWinner?.let { kw ->
                    HeraldicTagPill("${state.rider(kw).profile.name.split(" ").last()} leads", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (isAiTurn) "${activeRider.profile.name} is charging..." else "${activeRider.profile.name}'s Charge!",
                style = MaterialTheme.typography.headlineSmall,
                color = activeRider.profile.heraldry.bannerColor(),
                textAlign = TextAlign.Center,
            )
            Text("2 White D6 − 1 Red D6 = Movement (minimum 1 space)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)

            if (lastRoll != null) {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    DieFace(lastRoll.whiteDie1, false, rollToken = state.diceRollToken, size = 40.dp)
                    Text("+", style = MaterialTheme.typography.titleLarge)
                    DieFace(lastRoll.whiteDie2, false, rollToken = state.diceRollToken, size = 40.dp)
                    Text("−", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    DieFace(lastRoll.redDie, true, rollToken = state.diceRollToken, size = 40.dp)
                    Text("=", style = MaterialTheme.typography.titleLarge)
                    Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.secondaryContainer, border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary)) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("+${lastRoll.actualMoved}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            Text(
                                text = when {
                                    lastRoll.traitBonusApplied -> "+1 Trait"
                                    lastRoll.rawTotal <= 0 -> "min 1"
                                    else -> "spaces"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text("Last: ${state.rider(lastRoll.rider).profile.name} moved to space ${state.rider(lastRoll.rider).position}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onRollCharge,
                enabled = !isBusy && !isAiTurn,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("roll_charge_button"),
                colors = ButtonDefaults.buttonColors(containerColor = activeRider.profile.heraldry.bannerColor()),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Default.Casino, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (isAiTurn) "Opponent Charging…" else "Charge! (Roll 2W − 1R)", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun FailureToStartPanel(state: JoustState, onRestart: () -> Unit) {
    val offender = state.failureOffender ?: RiderSlot.A
    val offName = state.rider(offender).profile.name
    val oppName = state.rider(offender.other).profile.name

    DoubleBorderCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = MaterialTheme.colorScheme.error,
        innerTint = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(36.dp))
            Spacer(Modifier.height(6.dp))
            Text("Failure to Start!", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onErrorContainer)
            Spacer(Modifier.height(4.dp))
            Text(
                "$offName did not reach the X mark (space 5) before contact.\n$oppName receives +1 bonus point!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text("Next failure by $offName results in Disqualification.", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onRestart,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("restart_run_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.action_restart_run), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun RevealTacticsPanel(state: JoustState, onReveal: () -> Unit) {
    DoubleBorderCard(modifier = Modifier.fillMaxWidth(), borderColor = MaterialTheme.colorScheme.secondary) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            HeraldicTagPill("POINT OF CONTACT!", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, icon = Icons.Default.Whatshot)
            Spacer(Modifier.height(8.dp))
            Text("Reveal Your Tactics Cards", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Text(
                "Position bonuses: ${state.riderA.profile.name} +${JoustEngine.positionBonus(state.riderA.position)} · ${state.riderB.profile.name} +${JoustEngine.positionBonus(state.riderB.position)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FaceDownCardSlot(state.riderA.profile.name, state.riderA.profile.heraldry, state.riderA.profile.pattern, state.riderA.profile.resolvedCoatOfArms, Modifier.weight(1f))
                FaceDownCardSlot(state.riderB.profile.name, state.riderB.profile.heraldry, state.riderB.profile.pattern, state.riderB.profile.resolvedCoatOfArms, Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onReveal,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("reveal_tactics_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.action_reveal_cards), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun FaceDownCardSlot(name: String, heraldry: KnightHeraldry, pattern: ShieldPattern, coatOfArms: CoatOfArms? = null, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.height(96.dp),
        shape = RoundedCornerShape(12.dp),
        color = heraldry.bannerColor().copy(alpha = 0.14f),
        border = BorderStroke(1.5.dp, heraldry.bannerColor()),
    ) {
        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            HeraldicShieldCrest(heraldry = heraldry, pattern = pattern, coatOfArms = coatOfArms, size = 38.dp)
            Spacer(Modifier.height(4.dp))
            Text(name, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("FACE DOWN", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun TasteOfLancePanel(
    state: JoustState,
    isBusy: Boolean,
    onRollStrike: () -> Unit,
    onRollInjury: () -> Unit,
) {
    val strikeA = state.riderA.lastStrike
    val strikeB = state.riderB.lastStrike
    val pendingInjury = (strikeA?.pendingInjuryRoll == true || strikeB?.pendingInjuryRoll == true)

    // 3D Card-Flip reveal entrance
    var flipped by remember(state.currentRun) { mutableStateOf(false) }
    LaunchedEffect(state.currentRun) { flipped = true }
    val flipRotation by animateFloatAsState(
        targetValue = if (flipped) 0f else 180f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "tactic_flip",
    )

    // Live Strike Odds for Rider A before rolling
    val traitsOn = state.houseRules.heroicTraitsEnabled
    val oakBonusA = if (traitsOn && state.riderA.profile.trait == KnightTrait.MASTER_DEFENDER && state.riderA.tacticAdvantage == TacticAdvantage.SHIELD_DEFENSE) 1 else 0
    val favorBonusA = if (state.royalFavorActiveA) 1 else 0
    val tacticBonusA = (if (state.riderA.tacticAdvantage == TacticAdvantage.STRIKE_PLUS_ONE) 1 else 0) + oakBonusA + favorBonusA
    val oddsA = remember(state.currentRun, state.riderA.position, tacticBonusA, state.riderA.bruises, state.riderB.tacticAdvantage, traitsOn) {
        StrikeOdds.compute(
            positionBonus = JoustEngine.positionBonus(state.riderA.position),
            tacticBonus = tacticBonusA,
            effectiveBruises = JoustEngine.effectiveBruisesFor(state.riderA, traitsOn),
            opponentHasShield = state.riderB.tacticAdvantage == TacticAdvantage.SHIELD_DEFENSE,
        )
    }

    DoubleBorderCard(modifier = Modifier.fillMaxWidth(), borderColor = MaterialTheme.colorScheme.secondary) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            HeraldicTagPill("STEP 7 · TASTE OF THE LANCE", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        rotationY = flipRotation
                        cameraDistance = 12f * density
                    },
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RevealedTacticChip(state.riderA.profile.name, state.riderA.selectedTactic, state.riderA.tacticAdvantage, Modifier.weight(1f))
                RevealedTacticChip(state.riderB.profile.name, state.riderB.selectedTactic, state.riderB.tacticAdvantage, Modifier.weight(1f))
            }

            if (pendingInjury) {
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    strikeA?.let { StrikeResultCard(state.riderA.profile.name, it, state.diceRollToken, Modifier.weight(1f)) }
                    strikeB?.let { StrikeResultCard(state.riderB.profile.name, it, state.diceRollToken, Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(12.dp))
                Text("Heavy Blow Landed! Roll D6 for Impact:", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                Text("1–3 No Effect · 4–5 Bruised · 6 UNHORSED!", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onRollInjury,
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("roll_injury_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Default.Whatshot, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.action_roll_injury), style = MaterialTheme.typography.labelLarge)
                }
            } else {
                // Live Strike Odds Card
                Spacer(Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        val modSign = if (oddsA.netModifier >= 0) "+${oddsA.netModifier}" else "${oddsA.netModifier}"
                        Text(
                            text = "${state.riderA.profile.name} Odds ($modSign net mod)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OddsCell("Light (${oddsA.targetLight})", "${oddsA.lightPct}%")
                            OddsCell("Heavy (${oddsA.targetHeavy})", "${oddsA.heavyPct}%")
                            OddsCell("Lance +1", "${oddsA.brokenPct}%")
                            OddsCell("Unhorse", "${oddsA.unhorsePct}%")
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onRollStrike,
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("roll_taste_lance_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Default.Casino, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.action_taste_lance), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun OddsCell(label: String, pct: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(pct, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun RevealedTacticChip(name: String, tactic: TacticCard?, advantage: TacticAdvantage, modifier: Modifier = Modifier) {
    val accent = tactic?.accentColor() ?: MaterialTheme.colorScheme.outline
    val hasAdv = advantage != TacticAdvantage.NONE
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (hasAdv) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(if (hasAdv) 1.8.dp else 1.dp, if (hasAdv) accent else MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(name, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(tactic?.displayName?.uppercase() ?: "-", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = accent)
            Text(if (hasAdv) advantage.label else "No Edge", style = MaterialTheme.typography.labelSmall, color = if (hasAdv) accent else MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun RunSummaryPanel(state: JoustState, onContinue: () -> Unit) {
    val isFinal = state.result != null
    DoubleBorderCard(modifier = Modifier.fillMaxWidth(), borderColor = if (isFinal) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            HeraldicTagPill(
                text = when {
                    isFinal -> "JOUST COMPLETE"
                    state.suddenDeathActive -> "SUDDEN-DEATH ORDERED"
                    else -> "END OF RUN ${state.currentRun}"
                },
                containerColor = if (state.suddenDeathActive && !isFinal) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
                contentColor = if (state.suddenDeathActive && !isFinal) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.riderA.lastStrike?.let { StrikeResultCard(state.riderA.profile.name, it, state.diceRollToken, Modifier.weight(1f)) }
                state.riderB.lastStrike?.let { StrikeResultCard(state.riderB.profile.name, it, state.diceRollToken, Modifier.weight(1f)) }
            }
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("run_summary_continue_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(if (isFinal) Icons.Default.EmojiEvents else Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when {
                        isFinal -> stringResource(R.string.action_view_results)
                        state.suddenDeathActive -> "Ride Sudden-Death Run!"
                        else -> "Begin Run ${state.currentRun + 1}"
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun StrikeResultCard(name: String, result: LanceStrikeResult, rollToken: Int, modifier: Modifier = Modifier) {
    val blowColor = when (result.finalBlow) {
        BlowType.HEAVY -> MaterialTheme.colorScheme.primary
        BlowType.LIGHT -> MaterialTheme.colorScheme.secondary
        BlowType.GLANCING -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        border = BorderStroke(1.2.dp, blowColor.copy(alpha = 0.6f)),
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(name, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DieFace(result.whiteDie, false, size = 34.dp, rollToken = rollToken, caption = "Strike")
                DieFace(result.redDie, true, size = 34.dp, rollToken = rollToken, caption = "Lance")
            }
            Spacer(Modifier.height(6.dp))
            val mods = buildString {
                append("W:${result.whiteDie}")
                if (result.positionBonus > 0) append("+${result.positionBonus}")
                if (result.tacticBonus > 0) append("+${result.tacticBonus}")
                if (result.bruisePenalty > 0) append("-${result.bruisePenalty}")
                append("=${result.modifiedTotal}")
            }
            Text(mods, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(result.finalBlow.label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = blowColor, textAlign = TextAlign.Center)
            if (result.shieldDowngraded) Text("Shielded! (was Heavy)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
            if (result.lanceBroken) Text("Broken Lance +1!", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
            if (result.crowdBonusPoint) Text("Crowd Favorite +1!", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.secondary)
            Text("+${result.pointsScored} pts", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            if (result.injuryRoll != null) {
                val injColor = if (result.injuryOutcome == InjuryOutcome.NONE) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error
                Surface(shape = RoundedCornerShape(6.dp), color = injColor.copy(alpha = 0.14f), modifier = Modifier.padding(top = 4.dp)) {
                    Text("Impact (${result.injuryRoll}): ${result.injuryOutcome.label}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = injColor, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            } else if (result.pendingInjuryRoll) {
                Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.padding(top = 4.dp)) {
                    Text("Roll Pending!", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            }
        }
    }
}
