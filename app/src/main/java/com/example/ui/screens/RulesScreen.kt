package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.DoubleBorderCard
import com.example.ui.components.ParchmentOrnamentDivider

@Composable
fun RulesScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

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
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("rules_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                    )
                }
                Text(
                    text = "Quick Reference",
                    style = MaterialTheme.typography.headlineMedium,
                )
            }

            // Tactics Triangle
            DoubleBorderCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Joust Tactics Cards",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Secretly choose one card at the start of each run. Matching cards cancel out.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    RuleRow("Shield beats Lunge", "Heavy blows received count as Light blows.")
                    RuleRow("Counter beats Shield", "+1 to Lance Strike roll.")
                    RuleRow("Lunge beats Counter", "+1 to Lance Strike roll.")
                }
            }

            // Sequence of Play
            DoubleBorderCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Sequence of Play (3 Runs)",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    StepRow("1", "Riders to the Line — start at opposite ends of the 24-space run.")
                    StepRow("2", "Choose Tactic Card — placed face down until Point of Contact.")
                    StepRow("3", "The Kick — roll 1D6, move D3 spaces (rounded up). High die moves first on Charges. Ties re-roll without moving.")
                    StepRow("4", "The Charge — alternate rolling 2 White D6 minus 1 Red D6 (minimum 1 space forward) until Point of Contact.")
                    StepRow("5", "Failure to Start — riders who haven't reached space 5 (X) restart the run; opponent gains +1 point. Twice = Disqualified!")
                    StepRow("6", "Reveal Tactics — compare cards and apply advantages.")
                    StepRow("7", "Taste of the Lance — roll 1 White D6 (strike) and 1 Red D6 (broken lance). End of run.")
                }
            }

            // Lance Strike Table
            DoubleBorderCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Lance Strike Roll (White D6)",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    TableLine("1 – 2", "Glancing Blow (0 pts, never breaks lance)")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    TableLine("3 – 4", "Light Blow (2 pts)")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    TableLine("5 – 6+", "Heavy Blow (3 pts) — roll D6: 1-3 None, 4-5 Bruised, 6 Unhorsed!")

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Strike Modifiers",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Text(
                        text = "• Position Bonus: +1 (spaces 13–15) or +2 (spaces 16+)\n• Counter / Lunge Advantage: +1\n• Bruised Penalty: −1 per bruise on Strike rolls (and −1 on Kick rolls)\n• Shield Advantage: Heavy hits taken become Light hits",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // Broken Lance Table
            DoubleBorderCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Broken Lance Roll (Red D6)",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    TableLine("1 – 3", "Lance not broken (+0 pts)")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    TableLine("4 – 6", "Lance broken! (+1 bonus pt on Light or Heavy blows)")
                }
            }

            // Winning
            DoubleBorderCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Victory & Tie-Breakers",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "After 3 runs (or immediately upon Unhorsing or 2 Failures to Start), the highest score wins. Ties break in favor of the knight who inflicted more bruises. Equal bruises result in an honorable draw!",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            // Optional House Rules & Heroic Traits
            DoubleBorderCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "House Rules & Heroic Traits",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    RuleRow("Heavy Charger", "+1 space on one Charge roll per run.")
                    RuleRow("Iron Will", "Ignores the −1 penalty from your first bruise.")
                    RuleRow("Oak Ward", "Winning with Shield also adds +1 to your Strike roll.")
                    RuleRow("Crowd Favorite", "+25% Renown & +1 bonus point on your first broken lance.")
                    Text(
                        text = "Optional toggles: Sudden-Death Tie-Break (rides an extra decisive run when score & bruises are equal) and 5-Run Grand Finals.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Companion Side Events
            DoubleBorderCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Royal Side Events",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    RuleRow("Archery Shootout", "Loose 3 arrows (1D6 ± wind) against a Yeoman Rival.")
                    RuleRow("Foot Combat Melee", "Best of 3 rounds: Slash beats Feint, Parry beats Slash, Feint beats Parry.")
                }
            }

            ParchmentOrnamentDivider(modifier = Modifier.padding(vertical = 4.dp))
            Text(
                text = stringResource(R.string.credits_line),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            )
        }
    }
}

@Composable
private fun RuleRow(lead: String, body: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(lead, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun StepRow(number: String, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(text = text, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun TableLine(range: String, effect: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = range,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(64.dp),
        )
        Text(text = effect, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
    }
}
