package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Air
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.game.ArcheryState
import com.example.game.FootCombatState
import com.example.game.FootMove
import com.example.game.MiniEventType
import com.example.ui.components.DoubleBorderCard
import com.example.ui.components.HeraldicTagPill
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.HeraldicGold
import com.example.ui.theme.KnightCrimsonColor
import com.example.ui.theme.RoyalSapphire

@Composable
fun MiniEventsScreen(
    activeEvent: MiniEventType,
    archery: ArcheryState,
    foot: FootCombatState,
    onBack: () -> Unit,
    onSelectEvent: (MiniEventType) -> Unit,
    onLooseArrow: () -> Unit,
    onResetArchery: () -> Unit,
    onPlayFootMove: (FootMove) -> Unit,
    onResetFoot: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("mini_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("Royal Side Events", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            }

            PrimaryTabRow(selectedTabIndex = activeEvent.ordinal) {
                Tab(
                    selected = activeEvent == MiniEventType.ARCHERY,
                    onClick = { onSelectEvent(MiniEventType.ARCHERY) },
                    text = { Text("Archery") },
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
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                when (activeEvent) {
                    MiniEventType.ARCHERY -> ArcheryPanel(archery, onLooseArrow, onResetArchery)
                    MiniEventType.FOOT_COMBAT -> FootCombatPanel(foot, onPlayFootMove, onResetFoot)
                }
            }
        }
    }
}

@Composable
private fun ArcheryPanel(
    state: ArcheryState,
    onLooseArrow: () -> Unit,
    onReset: () -> Unit,
) {
    val windLabel = when {
        state.windMod > 0 -> "Tailwind +1"
        state.windMod < 0 -> "Crosswind -1"
        else -> "Calm Wind"
    }
    DoubleBorderCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Archery Shootout", style = MaterialTheme.typography.titleMedium)
                HeraldicTagPill(
                    text = windLabel,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    icon = Icons.Default.Air,
                )
            }
            Spacer(Modifier.height(14.dp))

            // Concentric archery target ring canvas
            Canvas(modifier = Modifier.size(168.dp)) {
                val c = Offset(size.width / 2f, size.height / 2f)
                val maxR = size.minDimension / 2f
                drawCircle(Color(0xFFF3ECE0), maxR, c)
                drawCircle(Color(0xFF2B2420), maxR * 0.80f, c)
                drawCircle(RoyalSapphire, maxR * 0.60f, c)
                drawCircle(KnightCrimsonColor, maxR * 0.40f, c)
                drawCircle(HeraldicGold, maxR * 0.20f, c)

                state.playerShots.forEachIndexed { idx, score ->
                    val rNorm = ((6 - score).coerceIn(0, 5) / 5.5f) * maxR * 0.88f
                    val angle = (idx * 2.1 + 0.4)
                    val px = c.x + (kotlin.math.cos(angle) * rNorm).toFloat()
                    val py = c.y + (kotlin.math.sin(angle) * rNorm).toFloat()
                    drawCircle(Color.White, 6.dp.toPx(), Offset(px, py))
                    drawCircle(ForestEmerald, 3.5.dp.toPx(), Offset(px, py))
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("You", style = MaterialTheme.typography.labelLarge)
                    Text("${state.playerTotal}", style = MaterialTheme.typography.headlineMedium, color = ForestEmerald)
                    Text(state.playerShots.joinToString(" · ").ifBlank { "—" }, style = MaterialTheme.typography.bodySmall)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Yeoman Rival", style = MaterialTheme.typography.labelLarge)
                    Text("${state.aiTotal}", style = MaterialTheme.typography.headlineMedium, color = KnightCrimsonColor)
                    Text(state.aiShots.joinToString(" · ").ifBlank { "—" }, style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(state.lastShotNote, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))

            if (!state.finished) {
                Button(
                    onClick = onLooseArrow,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("loose_arrow_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Default.GpsFixed, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Loose Arrow ${state.arrowIndex + 1} of ${state.totalArrows}")
                }
            } else {
                val verdict = when {
                    state.playerTotal > state.aiTotal -> "Gold Crown in Archery! (+Renown)"
                    state.playerTotal < state.aiTotal -> "Rival Takes the Match"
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
    onPlayMove: (FootMove) -> Unit,
    onReset: () -> Unit,
) {
    DoubleBorderCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Foot Combat Melee", style = MaterialTheme.typography.titleMedium)
            Text("Best of 3 rounds with sword & buckler", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Your Guard", style = MaterialTheme.typography.labelLarge)
                    Row {
                        repeat(3) { i ->
                            Icon(
                                Icons.Default.Security,
                                contentDescription = null,
                                tint = if (i < state.playerHp) ForestEmerald else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                    state.lastPlayerMove?.let { Text(it.label, style = MaterialTheme.typography.labelSmall) }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Sir Gareth", style = MaterialTheme.typography.labelLarge)
                    Row {
                        repeat(3) { i ->
                            Icon(
                                Icons.Default.Security,
                                contentDescription = null,
                                tint = if (i < state.aiHp) KnightCrimsonColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                    state.lastAiMove?.let { Text(it.label, style = MaterialTheme.typography.labelSmall) }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(state.lastNote, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))

            if (!state.finished) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            border = BorderStroke(1.5.dp, col.copy(alpha = 0.7f)),
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.SportsMartialArts, contentDescription = null, tint = col)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(move.label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text(move.rule, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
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
