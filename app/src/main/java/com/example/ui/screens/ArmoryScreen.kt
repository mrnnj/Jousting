package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UserPrefs
import com.example.game.ArmoryCatalog
import com.example.game.HelmPlume
import com.example.game.HorseCoat
import com.example.game.LanceStyle
import com.example.ui.components.DoubleBorderCard
import com.example.ui.components.HeraldicTagPill
import com.example.ui.components.drawDetailedKnightMiniature
import com.example.ui.components.drawWeatherParticles
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.HeraldicGold

@Composable
fun ArmoryScreen(
    prefs: UserPrefs,
    onBack: () -> Unit,
    onSelectOrBuyHorse: (HorseCoat) -> Unit,
    onSelectOrBuyLance: (LanceStyle) -> Unit,
    onSelectOrBuyPlume: (HelmPlume) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    var selectedTab by remember { mutableIntStateOf(0) }

    val infinite = rememberInfiniteTransition(label = "armory_preview")
    val wave by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(2100, easing = LinearEasing), RepeatMode.Restart),
        label = "armory_wave",
    )

    val arms = prefs.playerCoatOfArms

    Box(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("armory_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Royal Armory", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Earn Tourney Florins in every bout",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                HeraldicTagPill(
                    text = "${prefs.florins} F",
                    containerColor = HeraldicGold.copy(alpha = 0.2f),
                    contentColor = MaterialTheme.colorScheme.secondary,
                    icon = Icons.Default.MonetizationOn,
                )
                Spacer(Modifier.width(8.dp))
            }

            // Live 3D miniature galloping knight preview
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                DoubleBorderCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = HeraldicGold.copy(alpha = 0.85f),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(152.dp),
                        ) {
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    listOf(prefs.arenaTheme.turfTop, prefs.arenaTheme.turfBottom)
                                ),
                                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(Color(0x55FFE7A3), Color.Transparent),
                                    center = Offset(size.width * 0.5f, size.height * 0.45f),
                                    radius = size.height * 0.72f,
                                ),
                                radius = size.height * 0.72f,
                                center = Offset(size.width * 0.5f, size.height * 0.45f),
                            )
                            drawWeatherParticles(prefs.arenaTheme.weather, wave)
                            val cx = size.width * 0.48f
                            val cy = size.height * 0.56f
                            scale(scale = 2.05f, pivot = Offset(cx, cy)) {
                                drawDetailedKnightMiniature(
                                    center = Offset(cx, cy),
                                    facingRight = true,
                                    primaryColor = arms.primary.color,
                                    secondaryColor = arms.secondary.color,
                                    trimColor = arms.trim.highlightColor,
                                    isUnhorsed = false,
                                    isCharging = true,
                                    wave = wave,
                                    nearContact = false,
                                    horseCoat = prefs.horseCoat,
                                    lanceStyle = prefs.lanceStyle,
                                    helmPlume = prefs.helmPlume,
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = prefs.playerName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${prefs.horseCoat.label} · ${prefs.lanceStyle.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Destrier") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Lance") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Plume") })
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when (selectedTab) {
                    0 -> items(HorseCoat.entries, key = { it.id }) { horse ->
                        val unlocked = ArmoryCatalog.isUnlocked(horse.id, horse.cost, prefs.unlockedGearIds)
                        val equipped = prefs.horseCoat == horse
                        ArmoryGearRow(
                            title = horse.label,
                            desc = horse.desc,
                            swatchPrimary = horse.legColor,
                            swatchSecondary = horse.tailColor,
                            cost = horse.cost,
                            unlocked = unlocked,
                            equipped = equipped,
                            canAfford = prefs.florins >= horse.cost,
                            tag = "armory_horse_${horse.id}",
                            onAction = { onSelectOrBuyHorse(horse) },
                        )
                    }
                    1 -> items(LanceStyle.entries, key = { it.id }) { lance ->
                        val unlocked = ArmoryCatalog.isUnlocked(lance.id, lance.cost, prefs.unlockedGearIds)
                        val equipped = prefs.lanceStyle == lance
                        ArmoryGearRow(
                            title = lance.label,
                            desc = lance.desc,
                            swatchPrimary = lance.midColor,
                            swatchSecondary = lance.lightColor,
                            cost = lance.cost,
                            unlocked = unlocked,
                            equipped = equipped,
                            canAfford = prefs.florins >= lance.cost,
                            tag = "armory_lance_${lance.id}",
                            onAction = { onSelectOrBuyLance(lance) },
                        )
                    }
                    else -> items(HelmPlume.entries, key = { it.id }) { plume ->
                        val unlocked = ArmoryCatalog.isUnlocked(plume.id, plume.cost, prefs.unlockedGearIds)
                        val equipped = prefs.helmPlume == plume
                        val col = plume.resolveColor(arms.trim.highlightColor)
                        ArmoryGearRow(
                            title = plume.label,
                            desc = plume.desc,
                            swatchPrimary = col,
                            swatchSecondary = col.copy(alpha = 0.55f),
                            cost = plume.cost,
                            unlocked = unlocked,
                            equipped = equipped,
                            canAfford = prefs.florins >= plume.cost,
                            tag = "armory_plume_${plume.id}",
                            onAction = { onSelectOrBuyPlume(plume) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ArmoryGearRow(
    title: String,
    desc: String,
    swatchPrimary: Color,
    swatchSecondary: Color,
    cost: Int,
    unlocked: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    tag: String,
    onAction: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (equipped) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (equipped) 1.8.dp else 1.dp,
            if (equipped) HeraldicGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
        ),
        shadowElevation = if (equipped) 3.dp else 1.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        Brush.linearGradient(listOf(swatchPrimary, swatchSecondary)),
                        shape = CircleShape,
                    ),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }
            Spacer(Modifier.width(8.dp))
            when {
                equipped -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp)) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Equipped", tint = ForestEmerald, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Equipped", style = MaterialTheme.typography.labelMedium, color = ForestEmerald)
                }
                unlocked -> OutlinedButton(
                    onClick = onAction,
                    modifier = Modifier.height(48.dp).testTag(tag),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Equip")
                }
                else -> Button(
                    onClick = onAction,
                    enabled = canAfford,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier.height(48.dp).testTag(tag),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(
                        imageVector = if (canAfford) Icons.Default.MonetizationOn else Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("$cost F")
                }
            }
        }
    }
}
