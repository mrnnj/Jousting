package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.KnightProfile
import com.example.game.MiniEventType
import com.example.game.ShareScrollGenerator
import com.example.game.TournamentMatch
import com.example.game.TournamentState
import com.example.ui.components.DoubleBorderCard
import com.example.ui.components.HeraldicShieldCrest
import com.example.ui.components.HeraldicTagPill
import com.example.ui.components.VictoryPetalBurst
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.HeraldicGold

@Composable
fun TournamentScreen(
    tournament: TournamentState?,
    defaultSize: Int,
    defaultHumans: Int,
    onBack: () -> Unit,
    onPlayMatch: (Int, Int) -> Unit,
    onResolveAiMatch: (Int, Int) -> Unit,
    onSimulateAllAi: () -> Unit = {},
    onStartNewTournament: (Int, Int) -> Unit,
    onOpenSideEvent: (MiniEventType) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var setupSize by remember(defaultSize) { mutableIntStateOf(defaultSize) }
    var setupHumans by remember(defaultHumans) { mutableIntStateOf(defaultHumans.coerceIn(1, setupSize)) }
    val hasPendingAiBouts = tournament?.rounds?.flatten()?.any { it.isReady && !it.involvesHuman } == true

    Box(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("tournament_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Grand Tournament", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = if (tournament != null) "${tournament.size} Knights · ${tournament.humanCount} Human${if (tournament.humanCount > 1) "s" else ""}"
                        else "Configure Bracket & Party Size",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = { onOpenSideEvent(MiniEventType.ARCHERY) }) {
                    Icon(Icons.Default.GpsFixed, contentDescription = "Side events", tint = MaterialTheme.colorScheme.secondary)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Setup Card (always handy to launch 4 / 8 / 16 or Party brackets)
                item {
                    DoubleBorderCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Groups, contentDescription = null, tint = HeraldicGold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (tournament == null) "Create Royal Bracket" else "Start a New Bracket",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("Size:", style = MaterialTheme.typography.labelMedium)
                                listOf(4, 8, 16).forEach { sz ->
                                    FilterChip(
                                        selected = setupSize == sz,
                                        onClick = {
                                            setupSize = sz
                                            if (setupHumans > sz) setupHumans = sz
                                        },
                                        label = { Text("$sz Knights") },
                                        modifier = Modifier.testTag("tourney_size_$sz"),
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("Humans:", style = MaterialTheme.typography.labelMedium)
                                listOf(1, 2, 4, 8).filter { it <= setupSize }.forEach { h ->
                                    FilterChip(
                                        selected = setupHumans == h,
                                        onClick = { setupHumans = h },
                                        label = { Text("$h") },
                                    )
                                }
                            }
                            Button(
                                onClick = { onStartNewTournament(setupSize, setupHumans) },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("start_tournament_button"),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Generate $setupSize-Knight Bracket")
                            }
                            if (hasPendingAiBouts) {
                                OutlinedButton(
                                    onClick = onSimulateAllAi,
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sim_all_ai_button"),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Icon(Icons.Default.FastForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Simulate All Ready AI Bouts")
                                }
                            }
                        }
                    }
                }

                if (tournament != null) {
                    tournament.champion?.let { champ ->
                        item {
                            DoubleBorderCard(
                                modifier = Modifier.fillMaxWidth(),
                                borderColor = HeraldicGold,
                                innerTint = MaterialTheme.colorScheme.secondaryContainer,
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = HeraldicGold, modifier = Modifier.size(44.dp))
                                    Spacer(Modifier.height(6.dp))
                                    HeraldicShieldCrest(heraldry = champ.heraldry, pattern = champ.pattern, coatOfArms = champ.resolvedCoatOfArms, size = 64.dp)
                                    Spacer(Modifier.height(8.dp))
                                    Text("TOURNAMENT CHAMPION", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                                    Text(champ.name, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                                    if (champ.motto.isNotBlank()) {
                                        Text("“${champ.motto}”", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    OutlinedButton(
                                        onClick = { ShareScrollGenerator.shareTournamentChampion(context, tournament) },
                                        modifier = Modifier.height(48.dp).testTag("share_champion_scroll_button"),
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Share Coronation Scroll")
                                    }
                                }
                            }
                        }
                    }

                    if (tournament.storylineFeed.isNotEmpty()) {
                        item(key = "storyline_feed") {
                            DoubleBorderCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Town Crier Chronicle", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    }
                                    tournament.storylineFeed.take(4).forEach { line ->
                                        Text("• $line", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }

                    tournament.rounds.forEachIndexed { rIdx, matches ->
                        item(key = "header_$rIdx") {
                            Text(
                                text = tournament.roundLabel(rIdx).uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                        itemsIndexed(matches, key = { _, m -> m.idKey }) { _, match ->
                            TournamentMatchCard(
                                match = match,
                                onPlay = { onPlayMatch(match.roundIndex, match.matchIndex) },
                                onSimulate = { onResolveAiMatch(match.roundIndex, match.matchIndex) },
                            )
                        }
                    }
                }
            }
        }
        if (tournament?.champion != null) {
            VictoryPetalBurst(trigger = tournament.champion.id)
        }
    }
}

@Composable
private fun TournamentMatchCard(
    match: TournamentMatch,
    onPlay: () -> Unit,
    onSimulate: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (match.isReady) 1.6.dp else 1.dp,
            if (match.isReady) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
        ),
        shadowElevation = if (match.isReady) 3.dp else 1.dp,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(match.title, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (match.winner != null) {
                    HeraldicTagPill(
                        text = match.finishNote ?: "Complete",
                        containerColor = ForestEmerald.copy(alpha = 0.14f),
                        contentColor = ForestEmerald,
                    )
                } else if (match.isReady) {
                    HeraldicTagPill(
                        text = if (match.bothHuman) "Party PvP" else if (match.involvesHuman) "Your Bout" else "AI Bout",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            KnightBracketRow(match.knightA, isWinner = match.winner != null && match.winner.id == match.knightA?.id, score = if (match.winner != null) match.scoreA else null)
            Spacer(Modifier.height(6.dp))
            KnightBracketRow(match.knightB, isWinner = match.winner != null && match.winner.id == match.knightB?.id, score = if (match.winner != null) match.scoreB else null)

            if (match.isReady) {
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (match.involvesHuman) {
                        Button(
                            onClick = onPlay,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("play_match_${match.idKey}"),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.action_start_match))
                        }
                    } else {
                        OutlinedButton(
                            onClick = onPlay,
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text("Watch/Play")
                        }
                        Button(
                            onClick = onSimulate,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("sim_match_${match.idKey}"),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Simulate")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KnightBracketRow(knight: KnightProfile?, isWinner: Boolean, score: Int?) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (knight != null) {
            HeraldicShieldCrest(heraldry = knight.heraldry, pattern = knight.pattern, coatOfArms = knight.resolvedCoatOfArms, size = 30.dp)
            Spacer(Modifier.width(8.dp))
            Text(
                text = knight.name + if (knight.isHuman) " ★" else "",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (isWinner) FontWeight.Bold else FontWeight.Normal),
                color = if (isWinner) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (score != null) {
                Text(
                    text = "$score",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isWinner) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            Text("TBD", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
