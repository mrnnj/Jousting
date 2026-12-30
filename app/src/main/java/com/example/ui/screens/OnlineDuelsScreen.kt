package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.SuggestionChip
import com.example.game.DuelEmote
import com.example.game.KnightHeraldry
import com.example.game.OnlineDuel
import com.example.game.ShieldPattern
import com.example.game.TacticCard
import com.example.ui.components.DoubleBorderCard
import com.example.ui.components.HeraldicShieldCrest
import com.example.ui.components.HeraldicTagPill
import com.example.ui.components.ParchmentOrnamentDivider
import com.example.ui.components.accentColor
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.HeraldicGold

@Composable
fun OnlineDuelsScreen(
    currentUid: String,
    openDuels: List<OnlineDuel>,
    myDuels: List<OnlineDuel>,
    activeDuel: OnlineDuel?,
    busy: Boolean,
    onBack: () -> Unit,
    onCreateDuel: () -> Unit,
    onJoinDuel: (String) -> Unit,
    onJoinByCode: (String) -> Unit,
    onOpenDuel: (String) -> Unit,
    onCloseDuel: () -> Unit,
    onCancelDuel: (String) -> Unit,
    onSubmitTactic: (OnlineDuel, TacticCard) -> Unit,
    onResolveRun: (OnlineDuel) -> Unit,
    onSendEmote: (OnlineDuel, DuelEmote) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    BackHandler {
        if (activeDuel != null) onCloseDuel() else onBack()
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 620.dp).fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = { if (activeDuel != null) onCloseDuel() else onBack() },
                    modifier = Modifier.testTag("online_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = if (activeDuel != null) "Duel Room · ${activeDuel.joinCode}" else "Online Duels",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                if (busy) {
                    CircularProgressIndicator(modifier = Modifier.padding(end = 12.dp).size(20.dp), strokeWidth = 2.dp)
                }
            }

            if (activeDuel != null) {
                ActiveDuelView(
                    duel = activeDuel,
                    currentUid = currentUid,
                    busy = busy,
                    onCancel = { onCancelDuel(activeDuel.id) },
                    onSubmitTactic = { onSubmitTactic(activeDuel, it) },
                    onResolveRun = { onResolveRun(activeDuel) },
                    onSendEmote = { onSendEmote(activeDuel, it) },
                    onClose = onCloseDuel,
                )
            } else {
                DuelLobbyView(
                    currentUid = currentUid,
                    openDuels = openDuels,
                    myDuels = myDuels,
                    busy = busy,
                    onCreateDuel = onCreateDuel,
                    onJoinDuel = onJoinDuel,
                    onJoinByCode = onJoinByCode,
                    onOpenDuel = onOpenDuel,
                )
            }
        }
    }
}

@Composable
private fun DuelLobbyView(
    currentUid: String,
    openDuels: List<OnlineDuel>,
    myDuels: List<OnlineDuel>,
    busy: Boolean,
    onCreateDuel: () -> Unit,
    onJoinDuel: (String) -> Unit,
    onJoinByCode: (String) -> Unit,
    onOpenDuel: (String) -> Unit,
) {
    var codeInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            DoubleBorderCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Public, contentDescription = null, tint = HeraldicGold)
                        Spacer(Modifier.width(8.dp))
                        Text("Real-Time Jousting Lobby", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Challenge another knight worldwide with a 6-character code or join an open challenge below.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onCreateDuel,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("create_duel_button"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Host a New Duel")
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = codeInput,
                            onValueChange = { codeInput = it.uppercase().take(6) },
                            label = { Text("Join Code") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("join_code_input"),
                        )
                        Spacer(Modifier.width(10.dp))
                        OutlinedButton(
                            onClick = { onJoinByCode(codeInput) },
                            enabled = !busy && codeInput.length >= 4,
                            modifier = Modifier.height(54.dp).testTag("join_code_button"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("Join")
                        }
                    }
                }
            }
        }

        if (myDuels.isNotEmpty()) {
            item {
                Text("My Duels", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp))
            }
            items(myDuels, key = { "my_${it.id}" }) { duel ->
                DuelListCard(
                    duel = duel,
                    badgeText = duel.status.replace('_', ' '),
                    onClick = { onOpenDuel(duel.id) },
                )
            }
        }

        item {
            Text("Open Challenges", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp))
        }
        val joinable = openDuels.filter { it.hostUid != currentUid }
        if (joinable.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                ) {
                    Text(
                        text = "No open challenges right now. Host a duel and share the code with a friend!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        } else {
            items(joinable, key = { "open_${it.id}" }) { duel ->
                DuelListCard(
                    duel = duel,
                    badgeText = "JOIN",
                    onClick = { onJoinDuel(duel.id) },
                )
            }
        }
    }
}

@Composable
private fun DuelListCard(duel: OnlineDuel, badgeText: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HeraldicShieldCrest(
                heraldry = KnightHeraldry.fromId(duel.hostHeraldry),
                pattern = ShieldPattern.fromId(duel.hostPattern),
                size = 40.dp,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (duel.guestName.isNotBlank()) "${duel.hostName} vs ${duel.guestName}" else "${duel.hostName} awaits a rival",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Code: ${duel.joinCode} · Run ${duel.runNumber}/${duel.maxRuns} · ${duel.scoreA}–${duel.scoreB}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            HeraldicTagPill(
                text = badgeText,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveDuelView(
    duel: OnlineDuel,
    currentUid: String,
    busy: Boolean,
    onCancel: () -> Unit,
    onSubmitTactic: (TacticCard) -> Unit,
    onResolveRun: () -> Unit,
    onSendEmote: (DuelEmote) -> Unit,
    onClose: () -> Unit,
) {
    val isHost = duel.hostUid == currentUid
    val myTacticStr = if (isHost) duel.hostTactic else duel.guestTactic
    val bothReady = duel.hostTactic.isNotBlank() && duel.guestTactic.isNotBlank()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            DoubleBorderCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (duel.status == "FINISHED") "DUEL CONCLUDED" else "RUN ${duel.runNumber} OF ${duel.maxRuns}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            HeraldicShieldCrest(
                                heraldry = KnightHeraldry.fromId(duel.hostHeraldry),
                                pattern = ShieldPattern.fromId(duel.hostPattern),
                                size = 50.dp,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(duel.hostName, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${duel.scoreA}", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                            Text("Bruises ${duel.bruisesA} · Lances ${duel.brokenA}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            DuelEmote.fromId(duel.hostEmote)?.let { emote ->
                                Spacer(Modifier.height(4.dp))
                                HeraldicTagPill(
                                    text = emote.label,
                                    containerColor = HeraldicGold.copy(alpha = 0.22f),
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                        Text("VS", style = MaterialTheme.typography.titleMedium, color = HeraldicGold)
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            HeraldicShieldCrest(
                                heraldry = KnightHeraldry.fromId(duel.guestHeraldry),
                                pattern = ShieldPattern.fromId(duel.guestPattern),
                                size = 50.dp,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(duel.guestName.ifBlank { "Waiting…" }, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${duel.scoreB}", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                            Text("Bruises ${duel.bruisesB} · Lances ${duel.brokenB}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            DuelEmote.fromId(duel.guestEmote)?.let { emote ->
                                Spacer(Modifier.height(4.dp))
                                HeraldicTagPill(
                                    text = emote.label,
                                    containerColor = HeraldicGold.copy(alpha = 0.22f),
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                    if (duel.lastNote.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        ParchmentOrnamentDivider()
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = duel.lastNote,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                    if (duel.status != "WAITING") {
                        Spacer(Modifier.height(10.dp))
                        Text("Quick Salute", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            DuelEmote.entries.forEach { emote ->
                                SuggestionChip(
                                    onClick = { onSendEmote(emote) },
                                    label = { Text(emote.label, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("emote_${emote.id.lowercase()}"),
                                )
                            }
                        }
                    }
                }
            }
        }

        when (duel.status) {
            "WAITING" -> {
                item {
                    val ctx = LocalContext.current
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Share This Challenge Code", style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.height(6.dp))
                            Text(duel.joinCode, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "I challenge you to a joust in To Cry a Joust! Enter duel code: ${duel.joinCode}",
                                        )
                                    }
                                    ctx.startActivity(Intent.createChooser(shareIntent, "Share Joust Challenge"))
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("share_duel_code_button"),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Send Invite to Friend")
                            }
                            Spacer(Modifier.height(8.dp))
                            if (isHost) {
                                OutlinedButton(onClick = onCancel, enabled = !busy, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Cancel Duel")
                                }
                            }
                        }
                    }
                }
            }
            "SELECT_TACTICS" -> {
                if (myTacticStr.isBlank()) {
                    item {
                        Text("Pick Your Secret Tactic", style = MaterialTheme.typography.titleMedium)
                    }
                    items(TacticCard.entries) { card ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable(enabled = !busy) { onSubmitTactic(card) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, card.accentColor().copy(alpha = 0.7f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Default.Shield, contentDescription = null, tint = card.accentColor())
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(card.displayName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text(card.shortRule, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text("Select", style = MaterialTheme.typography.labelLarge, color = card.accentColor())
                            }
                        }
                    }
                } else {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = ForestEmerald.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, ForestEmerald.copy(alpha = 0.45f)),
                        ) {
                            Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Tactic Locked: $myTacticStr", style = MaterialTheme.typography.titleMedium, color = ForestEmerald)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = if (bothReady) {
                                        if (isHost) "Both knights are ready! Resolve the run."
                                        else "Both knights are ready! Waiting for host to resolve the run."
                                    } else {
                                        "Waiting for opponent to lock their tactic…"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                )
                                if (bothReady && isHost) {
                                    Spacer(Modifier.height(14.dp))
                                    Button(
                                        onClick = onResolveRun,
                                        enabled = !busy,
                                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("resolve_online_run_button"),
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Resolve Run ${duel.runNumber}")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            "FINISHED" -> {
                item {
                    val outcomeLabel = when {
                        duel.winnerUid.isBlank() -> "Honorable Draw!"
                        duel.winnerUid == currentUid -> "Victory Is Yours!"
                        else -> "Defeat at the Lists"
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(outcomeLabel, style = MaterialTheme.typography.headlineSmall)
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = onClose,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                            ) {
                                Text("Back to Lobby")
                            }
                        }
                    }
                }
            }
        }
    }
}
