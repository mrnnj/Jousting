package com.example.game

import java.util.Calendar
import kotlin.math.abs

/**
 * Deterministic daily royal twist bout — every player gets the same challenge each day.
 */
data class DailyChallenge(
    val dateKey: String,
    val title: String,
    val twistDescription: String,
    val arenaTheme: ArenaTheme,
    val difficulty: AiDifficulty,
    val maxRuns: Int,
    val houseRules: HouseRules,
    val rivalName: String,
    val rivalCoatOfArms: CoatOfArms,
    val lockedTactic: TacticCard? = null,
    val bonusRenown: Int = 100,
) {
    fun toRivalProfile(): KnightProfile = KnightProfile(
        id = "daily_$dateKey",
        name = rivalName,
        heraldry = rivalCoatOfArms.primary.toBaseHeraldry(),
        isHuman = false,
        pattern = rivalCoatOfArms.division.toBasePattern(),
        motto = title,
        trait = KnightTrait.CROWD_FAVORITE,
        coatOfArms = rivalCoatOfArms,
    )
}

object DailyChallengeGenerator {
    private val templates = listOf(
        Triple("Iron Storm Tilt", "5-run Highland rain duel with Heroic Traits active!", ArenaTheme.HIGHLAND_RAIN),
        Triple("Crimson Blitz", "High-stakes 3-run Sunset Keep bout — Sudden Death on!", ArenaTheme.SUNSET_KEEP),
        Triple("Frostbite Finals", "Champion-level Winter Frost clash with all Traits on.", ArenaTheme.WINTER_FROST),
        Triple("Harvest Reckoning", "Autumn Tourney 5-run endurance bout!", ArenaTheme.AUTUMN_TOURNEY),
        Triple("Sovereign's Test", "Take down a Gilded Champion in the Royal Lists.", ArenaTheme.ROYAL_LISTS),
        Triple("Lunge Only Brawl", "No retreat! Lunge vs an aggressive rival (3 runs).", ArenaTheme.SUNSET_KEEP),
        Triple("Gallery's Gamble", "5-run sudden-death spectacle for huge renown!", ArenaTheme.ROYAL_LISTS),
    )

    private val rivalNames = listOf(
        "Sir Cedric the Swift", "Dame Lyra", "Sir Torin Ironhelm",
        "Lady Vesper", "Sir Bram of the Ridge", "Sir Alistair", "Dame Astrid",
    )

    fun todayKey(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(y, m, d)
    }

    fun forToday(nowMillis: Long = System.currentTimeMillis()): DailyChallenge {
        val key = todayKey(nowMillis)
        val seed = abs(key.hashCode())
        val tpl = templates[seed % templates.size]
        val rivalName = rivalNames[(seed / 7) % rivalNames.size]
        val maxRuns = if (tpl.first.contains("5-run", ignoreCase = true) || seed % 3 == 0) 5 else 3
        val diff = if (tpl.first.contains("Champion", ignoreCase = true) || seed % 2 == 0) AiDifficulty.CHAMPION else AiDifficulty.KNIGHT
        val primary = HeraldicTincture.entries[seed % HeraldicTincture.entries.size]
        val sec = HeraldicTincture.entries[(seed + 3) % HeraldicTincture.entries.size]
        return DailyChallenge(
            dateKey = key,
            title = tpl.first,
            twistDescription = tpl.second,
            arenaTheme = tpl.third,
            difficulty = diff,
            maxRuns = maxRuns,
            houseRules = HouseRules(
                heroicTraitsEnabled = true,
                suddenDeathTieBreak = true,
                fiveRunFinals = maxRuns == 5,
            ),
            rivalName = rivalName,
            rivalCoatOfArms = CoatOfArms(
                shape = ShieldShape.entries[seed % ShieldShape.entries.size],
                primary = primary,
                secondary = sec,
                trim = TrimMetal.entries[(seed / 3) % TrimMetal.entries.size],
                division = FieldDivision.entries[(seed / 5) % FieldDivision.entries.size],
                charge = HeraldicCharge.entries[(seed % (HeraldicCharge.entries.size - 1)) + 1],
                finish = ShieldFinish.GILDED,
            ),
            bonusRenown = if (diff == AiDifficulty.CHAMPION) 140 else 100,
        )
    }
}
