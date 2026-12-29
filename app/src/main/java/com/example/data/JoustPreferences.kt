package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.AiDifficulty
import com.example.game.ChargePace
import com.example.game.HouseRules
import com.example.game.KnightHeraldry
import com.example.game.KnightTrait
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
)

class JoustPreferences(private val context: Context) {
    private object Keys {
        val PLAYER_NAME = stringPreferencesKey("player_name")
        val PLAYER_HERALDRY = stringPreferencesKey("player_heraldry")
        val PLAYER_PATTERN = stringPreferencesKey("player_pattern")
        val PLAYER_MOTTO = stringPreferencesKey("player_motto")
        val PLAYER_TRAIT = stringPreferencesKey("player_trait")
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
        )
    }

    suspend fun savePlayerKnight(
        name: String,
        heraldry: KnightHeraldry,
        pattern: ShieldPattern,
        motto: String,
        trait: KnightTrait,
    ) {
        context.joustDataStore.edit {
            it[Keys.PLAYER_NAME] = name.trim().take(24).ifBlank { heraldry.defaultName }
            it[Keys.PLAYER_HERALDRY] = heraldry.id
            it[Keys.PLAYER_PATTERN] = pattern.id
            it[Keys.PLAYER_MOTTO] = motto.trim().take(48)
            it[Keys.PLAYER_TRAIT] = trait.id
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
}
