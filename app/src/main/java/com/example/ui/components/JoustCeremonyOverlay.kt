package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.game.ArenaTheme
import com.example.game.JoustState
import com.example.game.RoyalCircuitCatalog
import com.example.game.TournamentOath
import com.example.ui.theme.HeraldicGold
import com.example.ui.theme.HeraldicGoldLight
import kotlin.math.roundToInt

/**
 * Dramatic pre-joust Opening Lists Ceremony card:
 * shields slide in from opposite wings, mottos clash, optional boss scout tip appears,
 * and the player may swear a chivalric Oath for bonus Florins.
 */
@Composable
fun JoustCeremonyCard(
    state: JoustState,
    arenaTheme: ArenaTheme,
    onSelectOath: (TournamentOath) -> Unit,
    onStartJoust: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val slide = remember { Animatable(90f) }
    LaunchedEffect(Unit) {
        slide.animateTo(0f, spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow))
    }

    val boss = state.circuitBossId?.let { RoyalCircuitCatalog.byId(it) }
    val showOathPicker = state.riderA.profile.isHuman

    AnimatedVisibility(visible = true, enter = fadeIn(), exit = fadeOut()) {
        DoubleBorderCard(
            modifier = modifier.fillMaxWidth().testTag("ceremony_card"),
            borderColor = HeraldicGold,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                arenaTheme.frameDark.copy(alpha = 0.94f),
                                MaterialTheme.colorScheme.surface,
                            )
                        )
                    )
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                HeraldicTagPill(
                    text = state.tournamentMatchLabel ?: arenaTheme.label.uppercase(),
                    containerColor = HeraldicGold.copy(alpha = 0.22f),
                    contentColor = HeraldicGoldLight,
                    icon = Icons.Default.Campaign,
                )

                Spacer(Modifier.height(14.dp))

                // Sliding Shield Face-Off
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .offset { IntOffset((-slide.value).roundToInt(), 0) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        HeraldicShieldCrest(
                            heraldry = state.riderA.profile.heraldry,
                            pattern = state.riderA.profile.pattern,
                            coatOfArms = state.riderA.profile.resolvedCoatOfArms,
                            size = 64.dp,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = state.riderA.profile.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFFFF5DF),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                        if (state.riderA.profile.motto.isNotBlank()) {
                            Text(
                                text = "“${state.riderA.profile.motto}”",
                                style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                                color = HeraldicGoldLight.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    Text(
                        text = "VS",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                        color = HeraldicGoldLight,
                        modifier = Modifier.padding(horizontal = 6.dp),
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .offset { IntOffset(slide.value.roundToInt(), 0) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        HeraldicShieldCrest(
                            heraldry = state.riderB.profile.heraldry,
                            pattern = state.riderB.profile.pattern,
                            coatOfArms = state.riderB.profile.resolvedCoatOfArms,
                            size = 64.dp,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = state.riderB.profile.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFFFF5DF),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = boss?.epithet ?: state.riderB.profile.trait.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                            color = HeraldicGoldLight.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                // Boss scouting note
                if (boss != null) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, HeraldicGold.copy(alpha = 0.5f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Scout report: Favors ${boss.preferredTactic.displayName} · \"${boss.introLine}\"",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                if (showOathPicker) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "SWEAR A CHIVALRIC OATH (BONUS FLORINS)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TournamentOath.entries.forEach { oath ->
                            val selected = state.activeOath == oath
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) HeraldicGold.copy(alpha = 0.25f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                                border = BorderStroke(
                                    if (selected) 2.dp else 1.dp,
                                    if (selected) HeraldicGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                ),
                                modifier = Modifier
                                    .width(136.dp)
                                    .clickable { onSelectOath(oath) }
                                    .testTag("oath_chip_${oath.id}"),
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                    Text(
                                        text = oath.title.removePrefix("Oath of ").removePrefix("the "),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = oath.goal,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                    )
                                    if (oath.bonusFlorins > 0) {
                                        Spacer(Modifier.height(2.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = HeraldicGold, modifier = Modifier.size(12.dp))
                                            Spacer(Modifier.width(3.dp))
                                            Text(
                                                text = "+${oath.bonusFlorins} F",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.secondary,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Button(
                    onClick = onStartJoust,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("ceremony_start_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                ) {
                    Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sound the Trumpets!", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
