package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.UserPrefs
import com.example.game.ClashEffect
import com.example.game.CoatOfArms
import com.example.game.FieldDivision
import com.example.game.HeraldicCharge
import com.example.game.HeraldicTincture
import com.example.game.KnightHeraldry
import com.example.game.KnightTrait
import com.example.game.ShieldFinish
import com.example.game.ShieldPattern
import com.example.game.ShieldShape
import com.example.game.TrimMetal
import com.example.ui.components.DoubleBorderCard
import com.example.ui.components.HeraldicShieldCrest
import com.example.ui.components.Interactive3DShield
import kotlin.random.Random

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CoatOfArmsDialog(
    prefs: UserPrefs,
    unlockedBadgeCount: Int = 0,
    onDismiss: () -> Unit,
    onConfirm: (String, KnightHeraldry, ShieldPattern, String, KnightTrait, CoatOfArms) -> Unit,
    onClashEffectSelected: (ClashEffect) -> Unit = {},
) {
    var name by remember { mutableStateOf(prefs.playerName) }
    var motto by remember { mutableStateOf(prefs.playerMotto) }
    var selectedTrait by remember { mutableStateOf(prefs.playerTrait) }
    var arms by remember { mutableStateOf(prefs.playerCoatOfArms) }
    var selectedClash by remember { mutableStateOf(prefs.clashEffect) }
    var tab by remember { mutableIntStateOf(1) } // Open directly on Shape/Finish studio to showcase 3D customization

    val tabs = listOf("Knight", "Shape", "Field", "Charge")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        DoubleBorderCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 18.dp)
                .widthIn(max = 560.dp)
                .heightIn(max = 720.dp),
            borderColor = MaterialTheme.colorScheme.secondary,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Heraldry Studio", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "${arms.shape.label} · ${arms.division.label} · ${arms.charge.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            val pri = HeraldicTincture.entries[Random.nextInt(HeraldicTincture.entries.size)]
                            val secCandidates = HeraldicTincture.entries.filter { it != pri }
                            arms = CoatOfArms(
                                shape = ShieldShape.entries[Random.nextInt(ShieldShape.entries.size)],
                                primary = pri,
                                secondary = secCandidates[Random.nextInt(secCandidates.size)],
                                trim = TrimMetal.entries[Random.nextInt(TrimMetal.entries.size)],
                                division = FieldDivision.entries[Random.nextInt(FieldDivision.entries.size)],
                                charge = HeraldicCharge.entries[Random.nextInt(HeraldicCharge.entries.size)],
                                finish = ShieldFinish.entries[Random.nextInt(ShieldFinish.entries.size)],
                            )
                        },
                        modifier = Modifier.height(48.dp).testTag("randomize_arms_button"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Random", style = MaterialTheme.typography.labelMedium)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_heraldry_button")) {
                        Icon(Icons.Default.Close, contentDescription = "Close heraldry studio")
                    }
                }

                // Live 3D Interactive Stage
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    arms.primary.color.copy(alpha = 0.24f),
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                                )
                            )
                        )
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Interactive3DShield(
                            arms = arms,
                            size = 118.dp,
                            modifier = Modifier.testTag("interactive_3d_shield_preview"),
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.TouchApp,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Drag shield to tilt in 3D · ${arms.finish.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Pill Tab Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    tabs.forEachIndexed { idx, label ->
                        val selected = tab == idx
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .testTag("heraldry_tab_${label.lowercase()}")
                                .clickable { tab = idx },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.2.dp,
                                if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                            ),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                // Scrollable Tab Content
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    when (tab) {
                        0 -> IdentityTab(
                            name = name,
                            onNameChange = { if (it.length <= 24) name = it },
                            motto = motto,
                            onMottoChange = { if (it.length <= 48) motto = it },
                            selectedTrait = selectedTrait,
                            onTraitSelect = { selectedTrait = it },
                        )

                        1 -> ShapeAndMaterialTab(
                            arms = arms,
                            onUpdate = { arms = it },
                            selectedClash = selectedClash,
                            unlockedBadgeCount = unlockedBadgeCount,
                            defeatedBossIds = prefs.defeatedBossIds,
                            onClashSelect = { selectedClash = it },
                        )

                        2 -> FieldTab(
                            arms = arms,
                            onUpdate = { arms = it },
                        )

                        else -> ChargeTab(
                            arms = arms,
                            onUpdate = { arms = it },
                        )
                    }
                }

                // Footer Actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text("Cancel")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val baseHeraldry = arms.primary.toBaseHeraldry()
                            val basePattern = arms.division.toBasePattern()
                            onClashEffectSelected(selectedClash)
                            onConfirm(
                                name.trim().ifBlank { baseHeraldry.defaultName },
                                baseHeraldry,
                                basePattern,
                                motto.trim(),
                                selectedTrait,
                                arms,
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp).testTag("save_knight_button"),
                    ) {
                        Text("Save Heraldry", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun IdentityTab(
    name: String,
    onNameChange: (String) -> Unit,
    motto: String,
    onMottoChange: (String) -> Unit,
    selectedTrait: KnightTrait,
    onTraitSelect: (KnightTrait) -> Unit,
) {
    OutlinedTextField(
        value = name,
        onValueChange = onNameChange,
        label = { Text("Knight's Name") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("knight_name_input"),
    )
    OutlinedTextField(
        value = motto,
        onValueChange = onMottoChange,
        label = { Text("War Cry / Motto") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("knight_motto_input"),
    )
    SectionLabel("Knight Trait (for House Rules)")
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        KnightTrait.entries.forEach { tr ->
            val sel = selectedTrait == tr
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { onTraitSelect(tr) },
                shape = RoundedCornerShape(12.dp),
                color = if (sel) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                border = BorderStroke(if (sel) 1.6.dp else 1.dp, if (sel) MaterialTheme.colorScheme.secondary else Color.Transparent),
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text(tr.label, style = MaterialTheme.typography.labelLarge)
                    Text(tr.shortDesc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShapeAndMaterialTab(
    arms: CoatOfArms,
    onUpdate: (CoatOfArms) -> Unit,
    selectedClash: ClashEffect,
    unlockedBadgeCount: Int,
    defeatedBossIds: Set<String>,
    onClashSelect: (ClashEffect) -> Unit,
) {
    SectionLabel("Shield Shape (6 silhouettes)")
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = 3,
    ) {
        ShieldShape.entries.forEach { shape ->
            val selected = arms.shape == shape
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 68.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .testTag("shape_${shape.id}")
                    .clickable { onUpdate(arms.copy(shape = shape)) },
                shape = RoundedCornerShape(12.dp),
                color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(
                    if (selected) 2.dp else 1.dp,
                    if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                ),
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    HeraldicShieldCrest(
                        heraldry = arms.primary.toBaseHeraldry(),
                        pattern = arms.division.toBasePattern(),
                        coatOfArms = arms.copy(shape = shape),
                        size = 36.dp,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(shape.label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium), maxLines = 1)
                }
            }
        }
    }

    SectionLabel("Surface Finish")
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ShieldFinish.entries.forEach { fin ->
            val selected = arms.finish == fin
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .testTag("finish_${fin.id}")
                    .clickable { onUpdate(arms.copy(finish = fin)) },
                shape = RoundedCornerShape(12.dp),
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                border = BorderStroke(
                    if (selected) 1.6.dp else 1.dp,
                    if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                ),
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                    Text(
                        text = fin.label.substringAfter(" "),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                }
            }
        }
    }

    SectionLabel("Rim & Charge Metal")
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = 3,
    ) {
        TrimMetal.entries.forEach { metal ->
            val selected = arms.trim == metal
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .testTag("trim_${metal.id}")
                    .clickable { onUpdate(arms.copy(trim = metal)) },
                shape = RoundedCornerShape(12.dp),
                color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) metal.color else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(metal.highlightColor, metal.color))),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = metal.label.substringAfter(" "),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }

    SectionLabel("Lance Clash Trail (Unlockable)")
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = 2,
    ) {
        ClashEffect.entries.forEach { fx ->
            val unlocked = fx.isUnlocked(unlockedBadgeCount, defeatedBossIds)
            val isSel = selectedClash == fx
            val swatch = when (fx) {
                ClashEffect.CLASSIC_WOOD -> Color(0xFFD2A679)
                ClashEffect.GOLDEN_SPARKS -> Color(0xFFFFD54F)
                ClashEffect.FROST_SHARDS -> Color(0xFF4FC3F7)
                ClashEffect.THUNDER_STREAKS -> Color(0xFFB388FF)
                ClashEffect.ROYAL_FLAME -> Color(0xFFFF7043)
            }
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .testTag("clash_effect_${fx.id}")
                    .clickable(enabled = unlocked) { onClashSelect(fx) },
                shape = RoundedCornerShape(12.dp),
                color = when {
                    isSel -> MaterialTheme.colorScheme.secondaryContainer
                    unlocked -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
                },
                border = BorderStroke(
                    if (isSel) 2.dp else 1.dp,
                    if (isSel) swatch else MaterialTheme.colorScheme.outline.copy(alpha = if (unlocked) 0.4f else 0.2f),
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (unlocked) swatch else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (!unlocked) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Locked",
                                modifier = Modifier.size(10.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = fx.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium),
                            color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!unlocked) {
                            Text(
                                text = fx.unlockHint,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FieldTab(
    arms: CoatOfArms,
    onUpdate: (CoatOfArms) -> Unit,
) {
    SectionLabel("Heraldic Division (8 patterns)")
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = 4,
    ) {
        FieldDivision.entries.forEach { div ->
            val selected = arms.division == div
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 66.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .testTag("division_${div.id}")
                    .clickable { onUpdate(arms.copy(division = div)) },
                shape = RoundedCornerShape(12.dp),
                color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(
                    if (selected) 2.dp else 1.dp,
                    if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                ),
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    HeraldicShieldCrest(
                        heraldry = arms.primary.toBaseHeraldry(),
                        pattern = div.toBasePattern(),
                        coatOfArms = arms.copy(division = div, charge = HeraldicCharge.NONE),
                        size = 32.dp,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(div.label, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }

    SectionLabel("Primary Tincture (${arms.primary.label})")
    TincturePickerRow(
        selected = arms.primary,
        tagPrefix = "primary_tincture",
        onSelect = { onUpdate(arms.copy(primary = it)) },
    )

    SectionLabel("Secondary Tincture (${arms.secondary.label})")
    TincturePickerRow(
        selected = arms.secondary,
        tagPrefix = "secondary_tincture",
        onSelect = { onUpdate(arms.copy(secondary = it)) },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TincturePickerRow(
    selected: HeraldicTincture,
    tagPrefix: String,
    onSelect: (HeraldicTincture) -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = 4,
    ) {
        HeraldicTincture.entries.forEach { tincture ->
            val isSel = selected == tincture
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .testTag("${tagPrefix}_${tincture.id}")
                    .clickable { onSelect(tincture) },
                shape = RoundedCornerShape(12.dp),
                color = tincture.color,
                border = BorderStroke(
                    if (isSel) 2.5.dp else 1.dp,
                    if (isSel) MaterialTheme.colorScheme.secondary else Color.White.copy(alpha = 0.25f),
                ),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isSel) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected ${tincture.label}",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    } else {
                        Text(
                            text = tincture.id.replaceFirstChar { it.uppercase() }.take(6),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChargeTab(
    arms: CoatOfArms,
    onUpdate: (CoatOfArms) -> Unit,
) {
    SectionLabel("Embossed Crest Charge (10 emblems)")
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = 3,
    ) {
        HeraldicCharge.entries.forEach { ch ->
            val selected = arms.charge == ch
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 70.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .testTag("charge_${ch.id}")
                    .clickable { onUpdate(arms.copy(charge = ch)) },
                shape = RoundedCornerShape(12.dp),
                color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(
                    if (selected) 2.dp else 1.dp,
                    if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                ),
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    HeraldicShieldCrest(
                        heraldry = arms.primary.toBaseHeraldry(),
                        pattern = arms.division.toBasePattern(),
                        coatOfArms = arms.copy(charge = ch),
                        size = 36.dp,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = ch.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
