package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.UserPrefs
import com.example.game.AiDifficulty
import com.example.game.ArenaTheme
import com.example.game.ClashEffect
import com.example.game.CloudUserProfile
import com.example.game.CoatOfArms
import com.example.game.DailyChallengeGenerator
import com.example.game.HouseRules
import com.example.game.KnightHeraldry
import com.example.game.KnightTrait
import com.example.game.MiniEventType
import com.example.game.RoyalCircuitCatalog
import com.example.game.SavedLocalKnight
import com.example.game.ShieldPattern
import com.example.game.Unlockables
import com.example.ui.components.DoubleBorderCard
import com.example.ui.components.HeraldicShieldCrest
import com.example.ui.components.HeraldicTagPill
import com.example.ui.components.ParchmentOrnamentDivider
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.HeraldicGold

@Composable
fun HomeScreen(
    prefs: UserPrefs,
    cloudProfile: CloudUserProfile?,
    isDark: Boolean,
    hasActiveTournament: Boolean,
    earnedBadgesCount: Int,
    totalBadgesCount: Int,
    onStartAiJoust: () -> Unit,
    onStartPassAndPlay: () -> Unit,
    onOpenTournament: () -> Unit,
    onOpenOnlineDuels: () -> Unit,
    onOpenChronicle: () -> Unit,
    onOpenBadges: () -> Unit,
    onOpenMiniEvents: (MiniEventType) -> Unit,
    onOpenRoyalCircuit: () -> Unit = {},
    onStartDailyChallenge: () -> Unit = {},
    onOpenPentathlon: () -> Unit = {},
    onOpenArmory: () -> Unit = {},
    onUpdatePlayerKnight: (String, KnightHeraldry, ShieldPattern, String, KnightTrait, CoatOfArms) -> Unit,
    onUpdateClashEffect: (ClashEffect) -> Unit = {},
    onUpdateDifficulty: (AiDifficulty) -> Unit,
    onUpdateArenaTheme: (ArenaTheme) -> Unit,
    onUpdateHouseRules: (HouseRules) -> Unit,
    onSaveCurrentToRoster: () -> Unit,
    onEquipRosterKnight: (SavedLocalKnight) -> Unit,
    onDuelRosterKnight: (SavedLocalKnight) -> Unit,
    onDeleteRosterKnight: (String) -> Unit,
    onOpenRules: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleAmbient: () -> Unit = {},
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showKnightDialog by remember { mutableStateOf(false) }
    var showHouseRulesDialog by remember { mutableStateOf(false) }
    var showRosterDialog by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val daily = remember { DailyChallengeGenerator.forToday() }
    val dailyClearedToday = prefs.dailyCompletedDate == daily.dateKey
    val bossesDefeated = prefs.defeatedBossIds.size
    val totalBosses = RoyalCircuitCatalog.bosses.size

    val activeWins = cloudProfile?.wins ?: 0L
    val activeRenown = cloudProfile?.renown ?: 0L
    val activeTitle = cloudProfile?.activeTitle ?: "Novice Rider"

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
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top Utility Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("open_badges_pill")
                        .clickable(onClick = onOpenBadges),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    HeraldicTagPill(
                        text = "$earnedBadgesCount/$totalBadgesCount Badges",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        icon = Icons.Default.WorkspacePremium,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleSound, modifier = Modifier.testTag("toggle_sound_button")) {
                        Icon(
                            imageVector = if (prefs.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = "Sound effects",
                            tint = if (prefs.soundEnabled) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                        )
                    }
                    IconButton(onClick = onToggleAmbient, modifier = Modifier.testTag("toggle_ambient_button")) {
                        Icon(
                            imageVector = if (prefs.ambientEnabled && prefs.soundEnabled) Icons.Default.MusicNote else Icons.Default.MusicOff,
                            contentDescription = "Ambient tourney soundscape",
                            tint = if (prefs.ambientEnabled && prefs.soundEnabled) HeraldicGold
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                        )
                    }
                    IconButton(onClick = onToggleHaptics, modifier = Modifier.testTag("toggle_haptics_button")) {
                        Icon(
                            imageVector = Icons.Default.Vibration,
                            contentDescription = stringResource(R.string.action_haptics),
                            tint = if (prefs.hapticsEnabled) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                        )
                    }
                    IconButton(onClick = onToggleTheme, modifier = Modifier.testTag("toggle_theme_button")) {
                        Icon(
                            imageVector = if (isDark) Icons.Default.Brightness7 else Icons.Default.Brightness4,
                            contentDescription = stringResource(R.string.action_dark_mode),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onOpenRules, modifier = Modifier.testTag("open_rules_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = stringResource(R.string.action_rules),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // 3D Miniature Hero Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.85f)),
                shadowElevation = 10.dp,
            ) {
                Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 8.8f)) {
                    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_joust) else null
                    AsyncImage(
                        model = R.drawable.img_hero_joust,
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier.fillMaxSize().background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0x3318100B), Color(0xDE1A110C)),
                                startY = 80f,
                            )
                        ),
                    )
                    Column(
                        modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = stringResource(R.string.app_name).uppercase(),
                            style = MaterialTheme.typography.displayMedium,
                            color = Color(0xFFFFF6E4),
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.app_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFEEDAB4),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Champion Card (with Custom Pattern, Motto, Trait)
            DoubleBorderCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customize_knight_card")
                    .clickable { showKnightDialog = true },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HeraldicShieldCrest(
                        heraldry = prefs.playerHeraldry,
                        pattern = prefs.playerPattern,
                        coatOfArms = prefs.playerCoatOfArms,
                        size = 54.dp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (activeRenown == 0L && activeWins == 0L) activeTitle.uppercase()
                            else "${activeTitle.uppercase()} · ${activeWins}W · $activeRenown RENOWN",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = prefs.playerName,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${prefs.playerCoatOfArms.shape.label} · ${prefs.playerCoatOfArms.division.label} · ${prefs.playerCoatOfArms.charge.label}" +
                                if (prefs.playerMotto.isNotBlank()) " · “${prefs.playerMotto}”" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(
                        onClick = { showRosterDialog = true },
                        modifier = Modifier.testTag("open_roster_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = "Family and party knight roster",
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Customize heraldry",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(10.dp).size(20.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Difficulty & House Rules Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AiDifficulty.entries.forEach { diff ->
                    val selected = prefs.difficulty == diff
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("difficulty_${diff.name.lowercase()}")
                            .clickable { onUpdateDifficulty(diff) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.2.dp,
                            if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                        ),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = diff.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("house_rules_button")
                        .clickable { showHouseRulesDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    color = if (prefs.houseRules.heroicTraitsEnabled || prefs.houseRules.fiveRunFinals) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "House Rules",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Arena Theme Selector Strip (with unlockable Imperial Pavilion lock cue)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ArenaTheme.entries.forEach { theme ->
                    val unlocked = Unlockables.isArenaUnlocked(theme, earnedBadgesCount, prefs.defeatedBossIds)
                    val selected = prefs.arenaTheme == theme
                    FilterChip(
                        selected = selected,
                        onClick = { onUpdateArenaTheme(theme) },
                        leadingIcon = if (!unlocked) {
                            { Icon(Icons.Default.Lock, contentDescription = "Locked", modifier = Modifier.size(14.dp)) }
                        } else null,
                        label = {
                            Text(
                                theme.label,
                                maxLines = 1,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            )
                        },
                        modifier = Modifier.height(48.dp).testTag("arena_chip_${theme.id}"),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Daily Royal Challenge Featured Banner
            DoubleBorderCard(
                modifier = Modifier.fillMaxWidth().testTag("daily_challenge_card"),
                borderColor = if (dailyClearedToday) ForestEmerald else HeraldicGold,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = if (dailyClearedToday) ForestEmerald.copy(alpha = 0.16f) else HeraldicGold.copy(alpha = 0.20f),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (dailyClearedToday) Icons.Default.Check else Icons.Default.Star,
                                contentDescription = null,
                                tint = if (dailyClearedToday) ForestEmerald else HeraldicGold,
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily: ${daily.title}" + if (prefs.dailyStreak > 0) " · ${prefs.dailyStreak} Streak" else "",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (dailyClearedToday) "Cleared today! Share your victory or replay." else "${daily.rivalName} · ${daily.twistDescription}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (dailyClearedToday) {
                        IconButton(
                            onClick = {
                                val text = "I conquered today's Daily Challenge (${daily.title}) in To Cry a Joust! Streak: ${prefs.dailyStreak}."
                                val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(android.content.Intent.EXTRA_TEXT, text)
                                }
                                context.startActivity(android.content.Intent.createChooser(intent, "Share Daily Victory"))
                            },
                            modifier = Modifier.testTag("share_daily_button"),
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share daily victory", tint = ForestEmerald)
                        }
                    } else {
                        Button(
                            onClick = onStartDailyChallenge,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp).testTag("play_daily_button"),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                        ) {
                            Text("Ride", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            ParchmentOrnamentDivider()
            Spacer(Modifier.height(12.dp))

            // Primary Modes
            ModeActionCard(
                title = stringResource(R.string.mode_ai_title),
                description = stringResource(R.string.mode_ai_desc),
                icon = Icons.Default.SportsKabaddi,
                accentColor = MaterialTheme.colorScheme.primary,
                isPrimary = true,
                testTag = "mode_vs_ai_button",
                onClick = onStartAiJoust,
            )
            Spacer(Modifier.height(10.dp))
            ModeActionCard(
                title = stringResource(R.string.mode_pvp_title),
                description = stringResource(R.string.mode_pvp_desc),
                icon = Icons.Default.Groups,
                accentColor = MaterialTheme.colorScheme.tertiary,
                isPrimary = false,
                testTag = "mode_pass_play_button",
                onClick = onStartPassAndPlay,
            )
            Spacer(Modifier.height(10.dp))
            ModeActionCard(
                title = stringResource(R.string.mode_tournament_title),
                description = if (hasActiveTournament) "Continue your active royal bracket"
                else "4, 8, or 16 knights · Party Pass & Play",
                icon = Icons.Default.EmojiEvents,
                accentColor = MaterialTheme.colorScheme.secondary,
                isPrimary = false,
                testTag = "mode_tournament_button",
                onClick = onOpenTournament,
            )
            Spacer(Modifier.height(10.dp))
            ModeActionCard(
                title = "The Royal Circuit",
                description = "$bossesDefeated/$totalBosses champions vanquished · Unlock Imperial Arena",
                icon = Icons.Default.WorkspacePremium,
                accentColor = HeraldicGold,
                isPrimary = false,
                testTag = "mode_royal_circuit_button",
                onClick = onOpenRoyalCircuit,
            )
            Spacer(Modifier.height(10.dp))
            ModeActionCard(
                title = "Online Duels",
                description = "Challenge rivals live with join codes & quick salutes",
                icon = Icons.Default.Public,
                accentColor = MaterialTheme.colorScheme.tertiary,
                isPrimary = false,
                testTag = "mode_online_duels_button",
                onClick = onOpenOnlineDuels,
            )

            Spacer(Modifier.height(12.dp))

            // Secondary Row: Pentathlon, Chronicle & Side Events
            OutlinedButton(
                onClick = onOpenPentathlon,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("open_pentathlon_button"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp), tint = HeraldicGold)
                Spacer(Modifier.width(8.dp))
                Text("Grand Tourney Weekend (Pentathlon)", style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onOpenArmory,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("open_armory_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, HeraldicGold.copy(alpha = 0.75f)),
            ) {
                Icon(Icons.Default.MonetizationOn, contentDescription = null, modifier = Modifier.size(18.dp), tint = HeraldicGold)
                Spacer(Modifier.width(8.dp))
                Text("Royal Armory · ${prefs.florins} Florins", style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onOpenChronicle,
                    modifier = Modifier.weight(1f).height(50.dp).testTag("open_chronicle_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                ) {
                    Icon(Icons.Default.HistoryEdu, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Chronicle", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
                OutlinedButton(
                    onClick = { onOpenMiniEvents(MiniEventType.ARCHERY) },
                    modifier = Modifier.weight(1f).height(50.dp).testTag("open_mini_events_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                ) {
                    Icon(Icons.Default.GpsFixed, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Side Events", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.credits_line),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 12.dp),
            )
        }
    }

    if (showKnightDialog) {
        CoatOfArmsDialog(
            prefs = prefs,
            unlockedBadgeCount = earnedBadgesCount,
            onDismiss = { showKnightDialog = false },
            onConfirm = { name, heraldry, pattern, motto, trait, coatOfArms ->
                onUpdatePlayerKnight(name, heraldry, pattern, motto, trait, coatOfArms)
                showKnightDialog = false
            },
            onClashEffectSelected = onUpdateClashEffect,
        )
    }

    if (showHouseRulesDialog) {
        HouseRulesDialog(
            current = prefs.houseRules,
            onDismiss = { showHouseRulesDialog = false },
            onSave = {
                onUpdateHouseRules(it)
                showHouseRulesDialog = false
            },
        )
    }

    if (showRosterDialog) {
        LocalRosterDialog(
            prefs = prefs,
            onDismiss = { showRosterDialog = false },
            onSaveCurrentKnight = onSaveCurrentToRoster,
            onEquipKnight = {
                onEquipRosterKnight(it)
                showRosterDialog = false
            },
            onStartPassPlayWithRival = {
                showRosterDialog = false
                onDuelRosterKnight(it)
            },
            onDeleteKnight = onDeleteRosterKnight,
        )
    }
}

@Composable
private fun ModeActionCard(
    title: String,
    description: String,
    icon: ImageVector,
    accentColor: Color,
    isPrimary: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    val bgColor = if (isPrimary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val fgColor = if (isPrimary) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val subColor = if (isPrimary) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
    val border = if (isPrimary) BorderStroke(2.dp, MaterialTheme.colorScheme.secondary) else BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline)

    Surface(
        modifier = Modifier.fillMaxWidth().testTag(testTag).clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        shadowElevation = if (isPrimary) 5.dp else 2.dp,
        border = border,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(46.dp),
                shape = RoundedCornerShape(12.dp),
                color = if (isPrimary) Color.White.copy(alpha = 0.16f) else accentColor.copy(alpha = 0.14f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isPrimary) Color(0xFFFFE59E) else accentColor,
                        modifier = Modifier.size(25.dp),
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = fgColor)
                Text(text = description, style = MaterialTheme.typography.bodySmall, color = subColor)
            }
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = null,
                tint = if (isPrimary) Color(0xFFFFE59E).copy(alpha = 0.8f) else accentColor.copy(alpha = 0.55f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}


@Composable
private fun HouseRulesDialog(
    current: HouseRules,
    onDismiss: () -> Unit,
    onSave: (HouseRules) -> Unit,
) {
    var traits by remember { mutableStateOf(current.heroicTraitsEnabled) }
    var suddenDeath by remember { mutableStateOf(current.suddenDeathTieBreak) }
    var fiveRun by remember { mutableStateOf(current.fiveRunFinals) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("House Rules", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HouseRuleRow("Heroic Knight Traits", "Enable special knight abilities (Heavy Charger, Iron Will, Oak Ward, Crowd Favorite).", traits) { traits = it }
                HouseRuleRow("Sudden-Death Tie-Break", "When tied on score & bruises after final run, ride an extra decisive run.", suddenDeath) { suddenDeath = it }
                HouseRuleRow("5-Run Grand Finals", "Extend Tournament Grand Finals from 3 runs to 5 runs.", fiveRun) { fiveRun = it }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(HouseRules(traits, suddenDeath, fiveRun)) }) { Text("Apply") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun HouseRuleRow(title: String, desc: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
