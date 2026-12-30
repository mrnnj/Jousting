package com.example.game

import androidx.compose.ui.graphics.Color
import kotlin.random.Random

/**
 * Purely gameplay-earned currency ("Tourney Florins") unlocks visual medieval equipment.
 * Zero real-money purchases, zero ads.
 */
enum class HorseCoat(
    val id: String,
    val label: String,
    val desc: String,
    val cost: Int,
    val legHex: Long,
    val tailHex: Long,
    val hoofHex: Long = 0xFF1A1410,
) {
    BAY("horse_bay", "Bay Courser", "Classic warm-chestnut warhorse", 0, 0xFF4B3222, 0xFF281A12),
    DAPPLE("horse_dapple", "Dapple Grey", "Swift iron-grey tournament steed", 60, 0xFF8A9199, 0xFF4A5058),
    COAL("horse_coal", "Coal Destrier", "Jet-black midnight heavy charger", 90, 0xFF201E22, 0xFF110F12),
    PALOMINO("horse_palomino", "Palomino Royal", "Golden cream pageant courser", 120, 0xFFB8925A, 0xFFE5CE9A),
    WHITE("horse_white", "White Charger", "Snow-white champion's destrier", 180, 0xFFDAD8D2, 0xFFF5F3ED, 0xFF4F463D);

    val legColor: Color get() = Color(legHex)
    val tailColor: Color get() = Color(tailHex)
    val hoofColor: Color get() = Color(hoofHex)

    companion object {
        fun fromId(raw: String?): HorseCoat =
            entries.firstOrNull { it.id == raw } ?: BAY
    }
}

enum class LanceStyle(
    val id: String,
    val label: String,
    val desc: String,
    val cost: Int,
    val lightHex: Long,
    val midHex: Long,
    val darkHex: Long,
    val striped: Boolean = false,
) {
    ASH("lance_ash", "Ash Tilt Lance", "Standard seasoned hardwood lance", 0, 0xFFD8B07C, 0xFF9C6D3F, 0xFF5D3A1F),
    SPIRAL("lance_spiral", "Barber-Pole Spiral", "Painted tournament festival lance", 70, 0xFFF5ECDB, 0xFFA3262A, 0xFF5B1215, striped = true),
    IRON("lance_iron", "Iron-Banded Pike", "Dark forged bands for heavy runs", 100, 0xFF8C949E, 0xFF4F565E, 0xFF262A2E),
    GILDED("lance_gilded", "Gilded Royal Lance", "Gold-leaf fluted ceremonial shaft", 150, 0xFFFFEA9E, 0xFFD2A33A, 0xFF876214, striped = true),
    DRAGON("lance_dragon", "Dragon-Crest Lance", "Scorched ebony with crimson crest", 220, 0xFFDF5A30, 0xFF3E2220, 0xFF1A0E0E, striped = true);

    val lightColor: Color get() = Color(lightHex)
    val midColor: Color get() = Color(midHex)
    val darkColor: Color get() = Color(darkHex)

    companion object {
        fun fromId(raw: String?): LanceStyle =
            entries.firstOrNull { it.id == raw } ?: ASH
    }
}

enum class HelmPlume(
    val id: String,
    val label: String,
    val desc: String,
    val cost: Int,
    val hex: Long?,
    val thicknessDp: Float = 3.2f,
) {
    TRIM("plume_trim", "Heraldic Trim", "Matches your shield metal trim", 0, null, 3.2f),
    SCARLET("plume_scarlet", "Scarlet Crest", "Bold crimson ostrich panache", 50, 0xFFD62C36, 4.2f),
    AZURE("plume_azure", "Azure Panache", "Royal sapphire sweeping plume", 50, 0xFF2E79D1, 4.2f),
    IMPERIAL("plume_imperial", "Imperial Gold", "Gilded sovereign feather fan", 110, 0xFFFFD154, 4.8f),
    RAVEN("plume_raven", "Raven Wing", "Dramatic obsidian double crest", 140, 0xFF24232A, 4.8f);

    fun resolveColor(trimFallback: Color): Color = hex?.let { Color(it) } ?: trimFallback

    companion object {
        fun fromId(raw: String?): HelmPlume =
            entries.firstOrNull { it.id == raw } ?: TRIM
    }
}

/**
 * Optional pre-joust chivalric vow chosen during the Opening Lists Ceremony for bonus Florins.
 */
enum class TournamentOath(
    val id: String,
    val title: String,
    val goal: String,
    val bonusFlorins: Int,
) {
    NONE("none", "No Oath", "Ride without a wagered vow", 0),
    BROKEN_ASH("broken_ash", "Oath of Broken Ash", "Break at least 1 lance", 40),
    IRON_SEAT("iron_seat", "Oath of the Iron Seat", "Finish with 0 bruises", 50),
    BOLD_CHARGE("bold_charge", "Oath of Bold Charge", "Win The Kick 2+ times", 35),
    CROWD_FAVOR("crowd_favor", "Oath of the Gallery", "Claim Royal Favor (+1)", 45);

    fun isFulfilled(state: JoustState): Boolean = when (this) {
        NONE -> false
        BROKEN_ASH -> state.riderA.brokenLances >= 1
        IRON_SEAT -> state.phase == JoustPhase.JOUST_OVER && state.riderA.bruises == 0 && state.result?.winner == RiderSlot.A
        BOLD_CHARGE -> state.kicksWonA >= 2
        CROWD_FAVOR -> state.royalFavorUsedA
    }

    companion object {
        fun fromId(raw: String?): TournamentOath =
            entries.firstOrNull { it.id == raw } ?: NONE
    }
}

object ArmoryCatalog {
    fun isUnlocked(id: String, cost: Int, unlockedIds: Set<String>): Boolean =
        cost == 0 || id in unlockedIds

    fun joustFlorinReward(
        outcome: String,
        brokenLances: Int,
        wasUnhorsing: Boolean,
        wonTournament: Boolean,
        isDailyChallenge: Boolean,
        circuitBossDefeatedNow: Boolean,
        oathFulfilledBonus: Int,
    ): Int {
        var total = when (outcome) {
            "WIN" -> 30
            "DRAW" -> 15
            else -> 10
        }
        total += brokenLances * 8
        if (wasUnhorsing) total += 25
        if (wonTournament) total += 75
        if (isDailyChallenge && outcome == "WIN") total += 40
        if (circuitBossDefeatedNow) total += 50
        total += oathFulfilledBonus
        return total
    }
}

/**
 * Generates authentic medieval knights, epithets, mottos, and cohesive coats of arms in one tap.
 */
object KnightGenerator {
    private val prefixes = listOf("Sir", "Dame", "Lady", "Lord", "Baron", "Marshal")
    private val names = listOf(
        "Aldric", "Rowan", "Isolde", "Gareth", "Freya", "Cedric", "Brienne",
        "Tristan", "Lucan", "Astrid", "Godfrey", "Clara", "Malrik", "Eleanor",
        "Percival", "Hector", "Vaelen", "Mireille", "Alaric", "Theron",
    )
    private val epithets = listOf(
        "the Bold", "of Dawn", "Ironhelm", "the Swift", "Oakshield",
        "of the North", "the Gilded", "Ashbreaker", "the Steadfast", "Goldmane",
        "Stormlance", "the Fair", "Redcrest", "of Valen",
    )
    private val mottos = listOf(
        "Strike True, Yield Never",
        "Steel Before Crown",
        "By Ash and Honor",
        "No Banner Falls Unavenged",
        "Bold Heart, Steady Lance",
        "Fortune Favors the Gallant",
        "Stand Firm Against the Gale",
        "For Glory and the Lists",
        "Broken Wood, Unbroken Will",
        "From Dust to Sovereign Gold",
    )

    data class GeneratedKnight(
        val name: String,
        val motto: String,
        val heraldry: KnightHeraldry,
        val pattern: ShieldPattern,
        val trait: KnightTrait,
        val coatOfArms: CoatOfArms,
    )

    fun generate(rng: Random = Random.Default): GeneratedKnight {
        val full = "${prefixes.random(rng)} ${names.random(rng)} ${epithets.random(rng)}".take(24)
        val primary = HeraldicTincture.entries.random(rng)
        val secondary = HeraldicTincture.entries.filter { it != primary }.random(rng)
        val trim = TrimMetal.entries.random(rng)
        val shape = ShieldShape.entries.random(rng)
        val division = FieldDivision.entries.random(rng)
        val charge = HeraldicCharge.entries.filter { it != HeraldicCharge.NONE }.random(rng)
        val finish = ShieldFinish.entries.random(rng)
        val arms = CoatOfArms(shape, primary, secondary, trim, division, charge, finish)
        return GeneratedKnight(
            name = full,
            motto = mottos.random(rng),
            heraldry = primary.toBaseHeraldry(),
            pattern = division.toBasePattern(),
            trait = KnightTrait.entries.random(rng),
            coatOfArms = arms,
        )
    }
}
