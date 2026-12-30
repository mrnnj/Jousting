package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsMartialArts
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.game.PentathlonEvent
import com.example.game.PentathlonState
import com.example.ui.components.DoubleBorderCard
import com.example.ui.components.HeraldicTagPill
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.HeraldicGold
import com.example.ui.theme.HeraldicGoldLight
import com.example.ui.theme.KnightCrimsonColor

@Composable
fun PentathlonScreen(
    state: PentathlonState,
    onBack: () -> Unit,
    onLaunchEvent: (PentathlonEvent) -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("pentathlon_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Grand Tourney Weekend", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "3-event festival · Archery, Joust & Barrier Melee",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                HeraldicTagPill(
                    text = "${state.completedCount}/3 Done",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    icon = Icons.Default.EmojiEvents,
                )
            }

            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Combined Scoreboard Banner
                DoubleBorderCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = HeraldicGold,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        ForestEmerald.copy(alpha = 0.14f),
                                        HeraldicGold.copy(alpha = 0.10f),
                                        KnightCrimsonColor.copy(alpha = 0.14f),
                                    )
                                )
                            )
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(state.playerName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text("${state.playerTotal}", style = MaterialTheme.typography.displaySmall, color = ForestEmerald)
                            Text("Festival Pts", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("VS", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = HeraldicGold)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(state.rivalName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text("${state.rivalTotal}", style = MaterialTheme.typography.displaySmall, color = KnightCrimsonColor)
                            Text("Festival Pts", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                // 3 Events
                PentathlonEventCard(
                    event = PentathlonEvent.ARCHERY,
                    icon = Icons.Default.GpsFixed,
                    desc = "Score points across 3 arrows at the Royal Butts.",
                    playerPts = state.archeryPlayerPts,
                    rivalPts = state.archeryRivalPts,
                    onLaunch = { onLaunchEvent(PentathlonEvent.ARCHERY) },
                )
                PentathlonEventCard(
                    event = PentathlonEvent.JOUST,
                    icon = Icons.Default.Shield,
                    desc = "Three thunderous passes down the Royal Lists (scores ×2).",
                    playerPts = state.joustPlayerPts,
                    rivalPts = state.joustRivalPts,
                    onLaunch = { onLaunchEvent(PentathlonEvent.JOUST) },
                )
                PentathlonEventCard(
                    event = PentathlonEvent.FOOT_COMBAT,
                    icon = Icons.Default.SportsMartialArts,
                    desc = "Duel on foot across the oak barrier (+3 pts per remaining Guard).",
                    playerPts = state.footPlayerPts,
                    rivalPts = state.footRivalPts,
                    onLaunch = { onLaunchEvent(PentathlonEvent.FOOT_COMBAT) },
                )

                // Champion Podium when all 3 complete
                if (state.allFinished) {
                    val won = state.playerTotal > state.rivalTotal
                    val tied = state.playerTotal == state.rivalTotal
                    val headline = when {
                        won -> "Champion of the Realm!"
                        tied -> "Co-Champions in Honor!"
                        else -> "${state.rivalName} Takes the Crown"
                    }
                    DoubleBorderCard(
                        modifier = Modifier.fillMaxWidth().testTag("pentathlon_podium_card"),
                        borderColor = if (won) HeraldicGold else MaterialTheme.colorScheme.primary,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "Podium Trophy",
                                tint = HeraldicGold,
                                modifier = Modifier.size(44.dp),
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(headline, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Final Festival Tally: ${state.playerTotal} – ${state.rivalTotal}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            Spacer(Modifier.height(14.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val shareText = "I finished the Grand Tourney Weekend in To Cry a Joust: " +
                                            "${state.playerName} ${state.playerTotal} – ${state.rivalTotal} ${state.rivalName}! ($headline)"
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Share Tourney Result"))
                                    },
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("share_pentathlon_button"),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Share")
                                }
                                Button(
                                    onClick = onRestart,
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("restart_pentathlon_button"),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("New Weekend")
                                }
                            }
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = onRestart,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reset Festival Scorecard")
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun PentathlonEventCard(
    event: PentathlonEvent,
    icon: ImageVector,
    desc: String,
    playerPts: Int?,
    rivalPts: Int?,
    onLaunch: () -> Unit,
) {
    val done = playerPts != null && rivalPts != null
    DoubleBorderCard(
        modifier = Modifier.fillMaxWidth().testTag("pentathlon_event_${event.name.lowercase()}"),
        borderColor = if (done) ForestEmerald else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = if (done) ForestEmerald.copy(alpha = 0.16f) else HeraldicGold.copy(alpha = 0.18f),
                border = BorderStroke(1.2.dp, if (done) ForestEmerald else HeraldicGold),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (done) Icons.Default.Check else icon,
                        contentDescription = null,
                        tint = if (done) ForestEmerald else HeraldicGold,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Event ${event.stepNumber}: ${event.label}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                    text = if (done) "Scored: You $playerPts · Rival $rivalPts" else desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (done) ForestEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onLaunch,
                enabled = !done,
                modifier = Modifier.height(48.dp).testTag("launch_${event.name.lowercase()}"),
                shape = RoundedCornerShape(12.dp),
            ) {
                if (!done) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(2.dp))
                }
                Text(if (done) "Done" else "Play")
            }
        }
    }
}
