package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SportsMartialArts
import androidx.compose.material3.Button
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import androidx.compose.material3.FilterChip
import com.example.game.ArcheryState
import com.example.game.CoatOfArms
import com.example.game.FootCombatState
import com.example.game.FootMove
import com.example.game.FootWeapon
import com.example.game.MiniEventType
import com.example.ui.components.ArcheryArenaCanvas
import com.example.ui.components.DoubleBorderCard
import com.example.ui.components.FootCombatArenaCanvas
import com.example.ui.components.HeraldicTagPill
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.HeraldicGold
import com.example.ui.theme.HeraldicGoldLight
import com.example.ui.theme.KnightCrimsonColor
import com.example.ui.theme.RoyalSapphire
import kotlin.math.abs

@Composable
fun MiniEventsScreen(
    activeEvent: MiniEventType,
    archery: ArcheryState,
    foot: FootCombatState,
    playerArms: CoatOfArms,
    archeryWins: Int,
    footWins: Int,
    onBack: () -> Unit,
    onSelectEvent: (MiniEventType) -> Unit,
    onLooseArrow: (Int) -> Unit,
    onResetArchery: () -> Unit,
    onToggleMovingTarget: () -> Unit = {},
    onToggleArcheryTwoPlayer: () -> Unit = {},
    onPlayFootMove: (FootMove) -> Unit,
    onResetFoot: () -> Unit,
    onSelectFootWeapon: (FootWeapon) -> Unit = {},
    onToggleFootBestOfFive: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 620.dp).fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("mini_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Royal Side Events", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Archery $archeryWins W · Melee $footWins W",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
                HeraldicTagPill(
                    text = "${archeryWins + footWins} Crowns",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    icon = Icons.Default.EmojiEvents,
                )
            }

            PrimaryTabRow(selectedTabIndex = activeEvent.ordinal) {
                Tab(
                    selected = activeEvent == MiniEventType.ARCHERY,
                    onClick = { onSelectEvent(MiniEventType.ARCHERY) },
                    text = { Text("Archery Butts") },
                    modifier = Modifier.testTag("tab_archery"),
                )
                Tab(
                    selected = activeEvent == MiniEventType.FOOT_COMBAT,
                    onClick = { onSelectEvent(MiniEventType.FOOT_COMBAT) },
                    text = { Text("Foot Combat") },
                    modifier = Modifier.testTag("tab_foot_combat"),
                )
            }

            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (activeEvent) {
                    MiniEventType.ARCHERY -> ArcheryPanel(
                        state = archery,
                        onLooseArrow = onLooseArrow,
                        onReset = onResetArchery,
                        onToggleMoving = onToggleMovingTarget,
                        onToggleTwoPlayer = onToggleArcheryTwoPlayer,
                    )
                    MiniEventType.FOOT_COMBAT -> FootCombatPanel(
                        state = foot,
                        playerArms = playerArms,
                        onPlayMove = onPlayFootMove,
                        onReset = onResetFoot,
                        onSelectWeapon = onSelectFootWeapon,
                        onToggleBestOfFive = onToggleFootBestOfFive,
                    )
                }
            }
        }
    }
}

@Composable
private fun EventHeroBanner(drawableRes: Int, title: String, subtitle: String, contentDesc: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.8.dp, HeraldicGold.copy(alpha = 0.72f)),
        shadowElevation = 6.dp,
    ) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 7.2f)) {
            val preview = if (LocalInspectionMode.current) painterResource(drawableRes) else null
            AsyncImage(
                model = drawableRes,
                contentDescription = contentDesc,
                placeholder = preview,
                error = preview,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC18100A)), startY = 60f)
                )
            )
            Column(modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = Color(0xFFFFF6E4))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFEEDAB4))
            }
        }
    }
}

@Composable
private fun ArcheryPanel(
    state: ArcheryState,
    onLooseArrow: (Int) -> Unit,
    onReset: () -> Unit,
    onToggleMoving: () -> Unit,
    onToggleTwoPlayer: () -> Unit,
) {
    val windLabel = when {
        state.windMod > 0 -> "Tailwind +1"
        state.windMod < 0 -> "Crosswind -1"
        else -> "Calm Wind"
    }

    val inf = rememberInfiniteTransition(label = "draw_meter")
    val aimPos by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1150, easing = LinearEasing), RepeatMode.Reverse),
        label = "aim_pos",
    )

    EventHeroBanner(
        drawableRes = R.drawable.img_archery_field,
        title = "The Royal Butts",
        subtitle = "Release in the center gold ring for a +1 precision bonus",
        contentDesc = "3D miniature archery range diorama",
    )

    // Live 3D Archery Target Diorama
    ArcheryArenaCanvas(state = state)

    DoubleBorderCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Scoreboard", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                HeraldicTagPill(
                    text = windLabel,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    icon = Icons.Default.Air,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = state.movingTarget,
                    onClick = onToggleMoving,
                    label = { Text("Moving Target") },
                    modifier = Modifier.testTag("chip_moving_target"),
                )
                FilterChip(
                    selected = state.isTwoPlayer,
                    onClick = onToggleTwoPlayer,
                    label = { Text("2P Shootout") },
                    modifier = Modifier.testTag("chip_archery_2p"),
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (state.isTwoPlayer) "Player 1" else "You", style = MaterialTheme.typography.labelLarge)
                    Text("${state.playerTotal}", style = MaterialTheme.typography.headlineMedium, color = ForestEmerald)
                    Text(state.playerShots.joinToString(" · ").ifBlank { "—" }, style = MaterialTheme.typography.bodySmall)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (state.isTwoPlayer) "Player 2" else "Yeoman Rival", style = MaterialTheme.typography.labelLarge)
                    val secondTotal = if (state.isTwoPlayer) state.p2Total else state.aiTotal
                    val secondShots = if (state.isTwoPlayer) state.p2Shots else state.aiShots
                    Text("$secondTotal", style = MaterialTheme.typography.headlineMedium, color = KnightCrimsonColor)
                    Text(secondShots.joinToString(" · ").ifBlank { "—" }, style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(state.lastShotNote, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (!state.finished) {
                Spacer(Modifier.height(12.dp))
                // Draw-Timing Sweet Spot Gauge
                Text("Bow Sight — Tap when marker hits gold!", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(18.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xFF28201B)),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    // Gold sweet spot zone
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.24f)
                            .fillMaxHeight()
                            .align(Alignment.Center)
                            .background(HeraldicGold.copy(alpha = 0.72f)),
                    )
                    // Moving bow sight needle
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(aimPos.coerceIn(0.02f, 0.98f))
                            .fillMaxHeight(),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(8.dp)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White),
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        val precisionBonus = if (abs(aimPos - 0.5f) <= 0.12f) 1 else 0
                        onLooseArrow(precisionBonus)
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("loose_arrow_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Default.GpsFixed, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (state.isTwoPlayer) "P${state.activePlayer}: Loose Arrow ${state.arrowIndex + 1} of ${state.totalArrows}"
                        else "Loose Arrow ${state.arrowIndex + 1} of ${state.totalArrows}"
                    )
                }
            } else {
                Spacer(Modifier.height(12.dp))
                val secondScore = if (state.isTwoPlayer) state.p2Total else state.aiTotal
                val verdict = when {
                    state.isTwoPlayer && state.playerTotal > secondScore -> "Player 1 Wins the Shootout!"
                    state.isTwoPlayer && state.playerTotal < secondScore -> "Player 2 Wins the Shootout!"
                    state.playerTotal > secondScore -> "Gold Crown in Archery! (+Renown)"
                    state.playerTotal < secondScore -> "Rival Takes the Match"
                    else -> "Honored Tie at the Butts!"
                }
                Text(verdict, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = onReset, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Shoot Another Round")
                }
            }
        }
    }
}

@Composable
private fun FootCombatPanel(
    state: FootCombatState,
    playerArms: CoatOfArms,
    onPlayMove: (FootMove) -> Unit,
    onReset: () -> Unit,
    onSelectWeapon: (FootWeapon) -> Unit,
    onToggleBestOfFive: () -> Unit,
) {
    EventHeroBanner(
        drawableRes = R.drawable.img_foot_combat_arena,
        title = "The Barrier Melee",
        subtitle = "${if (state.bestOfFive) "Best of 5 Stamina Duel" else "Best of 3 bouts"} · ${state.weapon.label}",
        contentDesc = "3D miniature foot combat sandpit arena",
    )

    // Live 3D Animated Melee Sandpit Arena wearing the player's Coat of Arms!
    FootCombatArenaCanvas(state = state, playerArms = playerArms)

    DoubleBorderCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            // Weapon Loadout & Best-of-5 toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FootWeapon.entries.forEach { w ->
                    FilterChip(
                        selected = state.weapon == w,
                        onClick = { onSelectWeapon(w) },
                        label = { Text(w.label.substringAfter(" "), maxLines = 1) },
                        modifier = Modifier.testTag("weapon_${w.id}"),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = state.weapon.perk,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                FilterChip(
                    selected = state.bestOfFive,
                    onClick = onToggleBestOfFive,
                    label = { Text("Best of 5") },
                    modifier = Modifier.testTag("chip_foot_bo5"),
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Your Guard", style = MaterialTheme.typography.labelLarge)
                    Row {
                        repeat(state.maxHp) { i ->
                            Icon(
                                Icons.Default.Security,
                                contentDescription = null,
                                tint = if (i < state.playerHp) ForestEmerald else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                    Text("Stamina ${state.playerStamina}/3", style = MaterialTheme.typography.labelSmall, color = HeraldicGold)
                    state.lastPlayerMove?.let { Text(it.label, style = MaterialTheme.typography.labelSmall) }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Sir Gareth", style = MaterialTheme.typography.labelLarge)
                    Row {
                        repeat(state.maxHp) { i ->
                            Icon(
                                Icons.Default.Security,
                                contentDescription = null,
                                tint = if (i < state.aiHp) KnightCrimsonColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                    Text("Stamina ${state.aiStamina}/3", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    state.lastAiMove?.let { Text(it.label, style = MaterialTheme.typography.labelSmall) }
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(state.lastNote, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))

            if (!state.finished) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FootMove.entries.forEach { move ->
                        val col = when (move) {
                            FootMove.SLASH -> KnightCrimsonColor
                            FootMove.PARRY -> RoyalSapphire
                            FootMove.FEINT -> ForestEmerald
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { onPlayMove(move) }.testTag("foot_${move.name.lowercase()}"),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, col.copy(alpha = 0.72f)),
                            shadowElevation = 2.dp,
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.SportsMartialArts, contentDescription = null, tint = col)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(move.label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text(move.rule, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text("Strike", style = MaterialTheme.typography.labelMedium, color = col)
                            }
                        }
                    }
                }
            } else {
                val verdict = when {
                    state.playerHp > state.aiHp -> "Victory at the Barriers! (+Renown)"
                    state.playerHp < state.aiHp -> "Best of Luck Next Melee"
                    else -> "Honorable Draw!"
                }
                Text(verdict, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = onReset, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Fight Again")
                }
            }
        }
    }
}
