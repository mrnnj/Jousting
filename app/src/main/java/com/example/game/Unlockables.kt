package com.example.game

import androidx.compose.ui.graphics.Color

/**
 * Unlockable lance clash spark & splinter trails earned via Badges and Royal Circuit victories.
 */
enum class ClashEffect(
    val id: String,
    val label: String,
    val unlockHint: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val requiredBadges: Int = 0,
    val requiredBossId: String? = null,
) {
    CLASSIC_WOOD("wood", "Ash Wood", "Starter", 0xFFFFF5CC, 0xFFD2A679, requiredBadges = 0),
    GOLDEN_SPARKS("gold", "Golden Sparks", "Earn 3 Badges", 0xFFFFF0A6, 0xFFD4A024, requiredBadges = 3),
    FROST_SHARDS("frost", "Frost Shards", "Earn 6 Badges or beat Isolde", 0xFFE3F5FF, 0xFF7BC8F0, requiredBadges = 6, requiredBossId = "baroness_isolde"),
    THUNDER_STREAKS("thunder", "Storm Bolt", "Earn 10 Badges", 0xFFFFFFE0, 0xFF6EA8FF, requiredBadges = 10),
    ROYAL_FLAME("flame", "Royal Flame", "Beat Black Boar or 12 Badges", 0xFFFFD166, 0xFFE63946, requiredBadges = 12, requiredBossId = "black_boar");

    val primaryColor: Color get() = Color(primaryHex)
    val secondaryColor: Color get() = Color(secondaryHex)

    fun isUnlocked(unlockedBadgeCount: Int, defeatedBossIds: Set<String>): Boolean =
        unlockedBadgeCount >= requiredBadges || (requiredBossId != null && requiredBossId in defeatedBossIds)

    companion object {
        fun fromId(raw: String?): ClashEffect =
            entries.firstOrNull { it.id == raw } ?: CLASSIC_WOOD
    }
}

/**
 * Secret arena unlock helper tied to Badges & Royal Circuit.
 */
object Unlockables {
    fun isArenaUnlocked(theme: ArenaTheme, unlockedBadgeCount: Int, defeatedBossIds: Set<String>): Boolean =
        when (theme) {
            ArenaTheme.IMPERIAL_PAVILION ->
                unlockedBadgeCount >= 4 || "champion_godfrey" in defeatedBossIds
            else -> true
        }

    fun isChargeBonusUnlocked(charge: HeraldicCharge, unlockedBadgeCount: Int, defeatedBossIds: Set<String>): Boolean =
        when (charge) {
            HeraldicCharge.CROWN -> true // Always available for classic crests
            else -> true
        }
}
