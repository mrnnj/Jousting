package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.AiDifficulty
import com.example.game.ArenaTheme
import com.example.game.ChargePace
import com.example.game.ClashEffect
import com.example.game.CoatOfArms
import com.example.game.HelmPlume
import com.example.game.HorseCoat
import com.example.game.HouseRules
import com.example.game.KnightHeraldry
import com.example.game.KnightTrait
import com.example.game.LanceStyle
import com.example.game.LocalAchievementStats
import com.example.game.SavedLocalKnight
import com.example.game.ShieldPattern
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.joustDataStore by preferencesDataStore(name = "joust_preferences")

data class UserPrefs(
    val playerName: String = KnightHeraldry.CRIMSON.defaultName,
    val playerHeraldry: KnightHeraldry = KnightHeraldry.CRIMSON,
    val playerPattern: ShieldPattern = ShieldPattern.STRIPE,
    val playerMotto: String = "Honor Above All",
    val playerTrait: KnightTrait = KnightTrait.NONE,
    val playerCoatOfArms: CoatOfArms = CoatOfArms.defaultFor(KnightHeraldry.CRIMSON, ShieldPattern.STRIPE),
    val opponentHeraldry: KnightHeraldry = KnightHeraldry.SAPPHIRE,
    val opponentName: String = KnightHeraldry.SAPPHIRE.defaultName,
    val difficulty: AiDifficulty = AiDifficulty.KNIGHT,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val darkThemeOverride: Boolean? = null,
    val verticalFieldMode: Boolean = false,
    val chargePace: ChargePace = ChargePace.AUTO_FAST,
    val houseRules: HouseRules = HouseRules(),
    val tournamentSize: Int = 4,
    val partyHumanCount: Int = 1,
    val arenaTheme: ArenaTheme = ArenaTheme.ROYAL_LISTS,
    val localRoster: List<SavedLocalKnight> = emptyList(),
    val archeryWins: Int = 0,
    val footCombatWins: Int = 0,
    val achievementStats: LocalAchievementStats = LocalAchievementStats(),
    val defeatedBossIds: Set<String> = emptySet(),
    val clashEffect: ClashEffect = ClashEffect.CLASSIC_WOOD,
    val ambientEnabled: Boolean = false,
    val dailyCompletedDate: String = "",
    val dailyStreak: Int = 0,
    val florins: Int = 75,
    val unlockedGearIds: Set<String> = emptySet(),
    val horseCoat: HorseCoat = HorseCoat.BAY,
    val lanceStyle: LanceStyle = LanceStyle.ASH,
    val helmPlume: HelmPlume = HelmPlume.TRIM,
)

class JoustPreferences(private val context: Context) {
    private object Keys {
        val PLAYER_NAME = stringPreferencesKey("player_name")
        val PLAYER_HERALDRY = stringPreferencesKey("player_heraldry")
        val PLAYER_PATTERN = stringPreferencesKey("player_pattern")
        val PLAYER_MOTTO = stringPreferencesKey("player_motto")
        val PLAYER_TRAIT = stringPreferencesKey("player_trait")
        val PLAYER_COAT_OF_ARMS = stringPreferencesKey("player_coat_of_arms")
        val OPPONENT_NAME = stringPreferencesKey("opponent_name")
        val OPPONENT_HERALDRY = stringPreferencesKey("opponent_heraldry")
        val DIFFICULTY = stringPreferencesKey("difficulty")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val SOUND = booleanPreferencesKey("sound_enabled")
        val DARK_THEME = stringPreferencesKey("dark_theme_mode")
        val VERTICAL_FIELD = booleanPreferencesKey("vertical_field_mode")
        val CHARGE_PACE = stringPreferencesKey("charge_pace")
        val HEROIC_TRAITS = booleanPreferencesKey("heroic_traits")
        val SUDDEN_DEATH = booleanPreferencesKey("sudden_death")
        val FIVE_RUN_FINALS = booleanPreferencesKey("five_run_finals")
        val TOURNEY_SIZE = intPreferencesKey("tourney_size")
        val PARTY_HUMANS = intPreferencesKey("party_humans")
        val ARENA_THEME = stringPreferencesKey("arena_theme")
        val LOCAL_ROSTER = stringPreferencesKey("local_roster")
        val ARCHERY_WINS = intPreferencesKey("archery_wins")
        val FOOT_WINS = intPreferencesKey("foot_combat_wins")
        val ACH_WINS = intPreferencesKey("ach_local_wins")
        val ACH_BROKEN = intPreferencesKey("ach_local_broken")
        val ACH_UNHORSED = intPreferencesKey("ach_local_unhorsed")
        val ACH_BEST_STREAK = intPreferencesKey("ach_best_streak")
        val ACH_CUR_STREAK = intPreferencesKey("ach_cur_streak")
        val ACH_TOURNEYS = intPreferencesKey("ach_local_tourneys")
        val ACH_TACTICS = intPreferencesKey("ach_local_tactics")
        val ACH_CLEAN_SWEEPS = intPreferencesKey("ach_clean_sweeps")
        val ACH_GOLD_AIMS = intPreferencesKey("ach_gold_aims")
        val ACH_ARENAS = stringPreferencesKey("ach_arenas_played")
        val ACH_UNLOCKED = stringPreferencesKey("ach_unlocked_ids")
        val DEFEATED_BOSSES = stringPreferencesKey("circuit_defeated_bosses")
        val CLASH_EFFECT = stringPreferencesKey("clash_effect")
        val AMBIENT_ENABLED = booleanPreferencesKey("ambient_enabled")
        val DAILY_DATE = stringPreferencesKey("daily_completed_date")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
        val FLORINS = intPreferencesKey("armory_florins")
        val UNLOCKED_GEAR = stringPreferencesKey("armory_unlocked_gear")
        val HORSE_COAT = stringPreferencesKey("armory_horse_coat")
        val LANCE_STYLE = stringPreferencesKey("armory_lance_style")
        val HELM_PLUME = stringPreferencesKey("armory_helm_plume")
    }

    val prefsFlow: Flow<UserPrefs> = context.joustDataStore.data.map { p ->
        val pHeraldry = KnightHeraldry.fromId(p[Keys.PLAYER_HERALDRY])
        val oHeraldry = KnightHeraldry.fromId(p[Keys.OPPONENT_HERALDRY])
        val diff = AiDifficulty.entries.find { it.name == p[Keys.DIFFICULTY] } ?: AiDifficulty.KNIGHT
        val pace = ChargePace.entries.find { it.name == p[Keys.CHARGE_PACE] } ?: ChargePace.AUTO_FAST
        val darkMode = when (p[Keys.DARK_THEME]) {
            "light" -> false
            "dark" -> true
            else -> null
        }
        UserPrefs(
            playerName = p[Keys.PLAYER_NAME]?.takeIf { it.isNotBlank() } ?: pHeraldry.defaultName,
            playerHeraldry = pHeraldry,
            playerPattern = ShieldPattern.fromId(p[Keys.PLAYER_PATTERN]),
            playerMotto = p[Keys.PLAYER_MOTTO] ?: "Honor Above All",
            playerTrait = KnightTrait.fromId(p[Keys.PLAYER_TRAIT]),
            playerCoatOfArms = CoatOfArms.decode(p[Keys.PLAYER_COAT_OF_ARMS], pHeraldry, ShieldPattern.fromId(p[Keys.PLAYER_PATTERN])),
            opponentName = p[Keys.OPPONENT_NAME]?.takeIf { it.isNotBlank() } ?: oHeraldry.defaultName,
            opponentHeraldry = oHeraldry,
            difficulty = diff,
            hapticsEnabled = p[Keys.HAPTICS] ?: true,
            soundEnabled = p[Keys.SOUND] ?: true,
            darkThemeOverride = darkMode,
            verticalFieldMode = p[Keys.VERTICAL_FIELD] ?: false,
            chargePace = pace,
            houseRules = HouseRules(
                heroicTraitsEnabled = p[Keys.HEROIC_TRAITS] ?: false,
                suddenDeathTieBreak = p[Keys.SUDDEN_DEATH] ?: true,
                fiveRunFinals = p[Keys.FIVE_RUN_FINALS] ?: false,
            ),
            tournamentSize = (p[Keys.TOURNEY_SIZE] ?: 4).let { if (it in listOf(4, 8, 16)) it else 4 },
            partyHumanCount = (p[Keys.PARTY_HUMANS] ?: 1).coerceIn(1, 8),
            arenaTheme = ArenaTheme.fromId(p[Keys.ARENA_THEME]),
            localRoster = SavedLocalKnight.decodeList(p[Keys.LOCAL_ROSTER]),
            archeryWins = p[Keys.ARCHERY_WINS] ?: 0,
            footCombatWins = p[Keys.FOOT_WINS] ?: 0,
            achievementStats = LocalAchievementStats(
                localWins = p[Keys.ACH_WINS] ?: 0,
                localBrokenLances = p[Keys.ACH_BROKEN] ?: 0,
                localUnhorsings = p[Keys.ACH_UNHORSED] ?: 0,
                localBestStreak = p[Keys.ACH_BEST_STREAK] ?: 0,
                localCurrentStreak = p[Keys.ACH_CUR_STREAK] ?: 0,
                localTournamentsWon = p[Keys.ACH_TOURNEYS] ?: 0,
                localTacticRuns = p[Keys.ACH_TACTICS] ?: 0,
                cleanSweeps = p[Keys.ACH_CLEAN_SWEEPS] ?: 0,
                goldAims = p[Keys.ACH_GOLD_AIMS] ?: 0,
                arenasPlayed = LocalAchievementStats.decodeSet(p[Keys.ACH_ARENAS]),
                unlockedBadgeIds = LocalAchievementStats.decodeSet(p[Keys.ACH_UNLOCKED]),
            ),
            defeatedBossIds = LocalAchievementStats.decodeSet(p[Keys.DEFEATED_BOSSES]),
            clashEffect = ClashEffect.fromId(p[Keys.CLASH_EFFECT]),
            ambientEnabled = p[Keys.AMBIENT_ENABLED] ?: false,
            dailyCompletedDate = p[Keys.DAILY_DATE] ?: "",
            dailyStreak = p[Keys.DAILY_STREAK] ?: 0,
            florins = p[Keys.FLORINS] ?: 75,
            unlockedGearIds = LocalAchievementStats.decodeSet(p[Keys.UNLOCKED_GEAR]),
            horseCoat = HorseCoat.fromId(p[Keys.HORSE_COAT]),
            lanceStyle = LanceStyle.fromId(p[Keys.LANCE_STYLE]),
            helmPlume = HelmPlume.fromId(p[Keys.HELM_PLUME]),
        )
    }

    suspend fun savePlayerKnight(
        name: String,
        heraldry: KnightHeraldry,
        pattern: ShieldPattern,
        motto: String,
        trait: KnightTrait,
        coatOfArms: CoatOfArms? = null,
    ) {
        val resolvedArms = coatOfArms ?: CoatOfArms.defaultFor(heraldry, pattern)
        context.joustDataStore.edit {
            it[Keys.PLAYER_NAME] = name.trim().take(24).ifBlank { heraldry.defaultName }
            it[Keys.PLAYER_HERALDRY] = heraldry.id
            it[Keys.PLAYER_PATTERN] = pattern.id
            it[Keys.PLAYER_MOTTO] = motto.trim().take(48)
            it[Keys.PLAYER_TRAIT] = trait.id
            it[Keys.PLAYER_COAT_OF_ARMS] = resolvedArms.encode()
        }
    }

    suspend fun saveOpponentKnight(name: String, heraldry: KnightHeraldry) {
        context.joustDataStore.edit {
            it[Keys.OPPONENT_NAME] = name.trim().ifBlank { heraldry.defaultName }
            it[Keys.OPPONENT_HERALDRY] = heraldry.id
        }
    }

    suspend fun saveDifficulty(difficulty: AiDifficulty) {
        context.joustDataStore.edit { it[Keys.DIFFICULTY] = difficulty.name }
    }

    suspend fun toggleHaptics(enabled: Boolean) {
        context.joustDataStore.edit { it[Keys.HAPTICS] = enabled }
    }

    suspend fun toggleSound(enabled: Boolean) {
        context.joustDataStore.edit { it[Keys.SOUND] = enabled }
    }

    suspend fun toggleVerticalField(enabled: Boolean) {
        context.joustDataStore.edit { it[Keys.VERTICAL_FIELD] = enabled }
    }

    suspend fun saveChargePace(pace: ChargePace) {
        context.joustDataStore.edit { it[Keys.CHARGE_PACE] = pace.name }
    }

    suspend fun saveHouseRules(rules: HouseRules) {
        context.joustDataStore.edit {
            it[Keys.HEROIC_TRAITS] = rules.heroicTraitsEnabled
            it[Keys.SUDDEN_DEATH] = rules.suddenDeathTieBreak
            it[Keys.FIVE_RUN_FINALS] = rules.fiveRunFinals
        }
    }

    suspend fun saveTournamentSetup(size: Int, humanCount: Int) {
        context.joustDataStore.edit {
            it[Keys.TOURNEY_SIZE] = if (size in listOf(4, 8, 16)) size else 4
            it[Keys.PARTY_HUMANS] = humanCount.coerceIn(1, size)
        }
    }

    suspend fun setDarkThemeOverride(dark: Boolean?) {
        context.joustDataStore.edit {
            it[Keys.DARK_THEME] = when (dark) {
                true -> "dark"
                false -> "light"
                null -> "system"
            }
        }
    }

    suspend fun saveArenaTheme(theme: ArenaTheme) {
        context.joustDataStore.edit { it[Keys.ARENA_THEME] = theme.id }
    }

    suspend fun saveLocalRoster(roster: List<SavedLocalKnight>) {
        context.joustDataStore.edit { it[Keys.LOCAL_ROSTER] = SavedLocalKnight.encodeList(roster) }
    }

    suspend fun incrementMiniEventWin(isArchery: Boolean) {
        context.joustDataStore.edit {
            if (isArchery) it[Keys.ARCHERY_WINS] = (it[Keys.ARCHERY_WINS] ?: 0) + 1
            else it[Keys.FOOT_WINS] = (it[Keys.FOOT_WINS] ?: 0) + 1
        }
    }

    suspend fun saveAchievementStats(stats: LocalAchievementStats) {
        context.joustDataStore.edit {
            it[Keys.ACH_WINS] = stats.localWins
            it[Keys.ACH_BROKEN] = stats.localBrokenLances
            it[Keys.ACH_UNHORSED] = stats.localUnhorsings
            it[Keys.ACH_BEST_STREAK] = stats.localBestStreak
            it[Keys.ACH_CUR_STREAK] = stats.localCurrentStreak
            it[Keys.ACH_TOURNEYS] = stats.localTournamentsWon
            it[Keys.ACH_TACTICS] = stats.localTacticRuns
            it[Keys.ACH_CLEAN_SWEEPS] = stats.cleanSweeps
            it[Keys.ACH_GOLD_AIMS] = stats.goldAims
            it[Keys.ACH_ARENAS] = LocalAchievementStats.encodeSet(stats.arenasPlayed)
            it[Keys.ACH_UNLOCKED] = LocalAchievementStats.encodeSet(stats.unlockedBadgeIds)
        }
    }

    suspend fun saveDefeatedBossIds(ids: Set<String>) {
        context.joustDataStore.edit { it[Keys.DEFEATED_BOSSES] = LocalAchievementStats.encodeSet(ids) }
    }

    suspend fun saveClashEffect(effect: ClashEffect) {
        context.joustDataStore.edit { it[Keys.CLASH_EFFECT] = effect.id }
    }

    suspend fun toggleAmbient(enabled: Boolean) {
        context.joustDataStore.edit { it[Keys.AMBIENT_ENABLED] = enabled }
    }

    suspend fun saveDailyCompletion(dateKey: String, streak: Int) {
        context.joustDataStore.edit {
            it[Keys.DAILY_DATE] = dateKey
            it[Keys.DAILY_STREAK] = streak
        }
    }

    suspend fun saveArmoryState(
        florins: Int,
        unlockedGearIds: Set<String>,
        horseCoat: HorseCoat,
        lanceStyle: LanceStyle,
        helmPlume: HelmPlume,
    ) {
        context.joustDataStore.edit {
            it[Keys.FLORINS] = florins.coerceAtLeast(0)
            it[Keys.UNLOCKED_GEAR] = LocalAchievementStats.encodeSet(unlockedGearIds)
            it[Keys.HORSE_COAT] = horseCoat.id
            it[Keys.LANCE_STYLE] = lanceStyle.id
            it[Keys.HELM_PLUME] = helmPlume.id
        }
    }

    suspend fun saveFlorins(florins: Int) {
        context.joustDataStore.edit { it[Keys.FLORINS] = florins.coerceAtLeast(0) }
    }
}
