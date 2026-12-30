package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.JoustState
import com.example.game.TacticCard

/**
 * Post-match Rival Breakdown & Tactics Coach showing each knight's tactic tendencies
 * and highlighting the best counter-strategy for the rematch.
 */
@Composable
fun TacticsBreakdownCard(state: JoustState, modifier: Modifier = Modifier) {
    val validRuns = state.runHistory.filter { it.tacticA != null && it.tacticB != null }
    if (validRuns.isEmpty()) return

    val total = validRuns.size
    val aLunge = validRuns.count { it.tacticA == TacticCard.LUNGE }
    val aShield = validRuns.count { it.tacticA == TacticCard.SHIELD }
    val aCounter = validRuns.count { it.tacticA == TacticCard.COUNTER }

    val bLunge = validRuns.count { it.tacticB == TacticCard.LUNGE }
    val bShield = validRuns.count { it.tacticB == TacticCard.SHIELD }
    val bCounter = validRuns.count { it.tacticB == TacticCard.COUNTER }

    val favRival = listOf(
        TacticCard.LUNGE to bLunge,
        TacticCard.SHIELD to bShield,
        TacticCard.COUNTER to bCounter,
    ).maxByOrNull { it.second }?.first ?: TacticCard.LUNGE

    val counterMove = when (favRival) {
        TacticCard.LUNGE -> TacticCard.SHIELD
        TacticCard.SHIELD -> TacticCard.COUNTER
        TacticCard.COUNTER -> TacticCard.LUNGE
    }
    val favCount = when (favRival) {
        TacticCard.LUNGE -> bLunge
        TacticCard.SHIELD -> bShield
        TacticCard.COUNTER -> bCounter
    }
    val favPct = (favCount * 100) / total

    DoubleBorderCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Insights, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Rival Breakdown & Coach", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            }

            TacticDistRow(state.riderA.profile.name, aLunge, aShield, aCounter, total)
            TacticDistRow(state.riderB.profile.name, bLunge, bShield, bCounter, total)

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
            ) {
                Text(
                    text = "Coach Tip: ${state.riderB.profile.name} chose ${favRival.displayName} $favPct% of the time — lead with ${counterMove.displayName} in the rematch to counter it!",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun TacticDistRow(name: String, lunge: Int, shield: Int, counter: Int, total: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(name, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            Text("L:$lunge  S:$shield  C:$counter", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(999.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            if (lunge > 0) Box(Modifier.weight(lunge.toFloat() / total).fillMaxHeight().background(TacticCard.LUNGE.accentColor()))
            if (shield > 0) Box(Modifier.weight(shield.toFloat() / total).fillMaxHeight().background(TacticCard.SHIELD.accentColor()))
            if (counter > 0) Box(Modifier.weight(counter.toFloat() / total).fillMaxHeight().background(TacticCard.COUNTER.accentColor()))
        }
    }
}
