package com.example.game

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ShieldPattern(val id: String, val label: String) {
    STRIPE("stripe", "Pale Stripe"),
    QUARTERED("quartered", "Quartered"),
    CHEVRON("chevron", "Chevron"),
    CROSS("cross", "Cross"),
    HALVED("halved", "Party Per Pale");

    companion object {
        fun fromId(raw: String?): ShieldPattern =
            entries.firstOrNull { it.id == raw } ?: STRIPE
    }
}

enum class KnightTrait(val id: String, val label: String, val shortDesc: String) {
    NONE("none", "Classic", "Pure v2.0 tabletop rules"),
    HEAVY_CHARGER("heavy_charger", "Heavy Charger", "+1 space on Charges (max 1/run)"),
    IRON_WILL("iron_will", "Iron Will", "Ignores the first bruise penalty"),
    MASTER_DEFENDER("master_defender", "Oak Ward", "Shield also adds +1 to your strike"),
    CROWD_FAVORITE("crowd_favorite", "Crowd Favorite", "+25% Renown & +1 broken lance bonus");

    companion object {
        fun fromId(raw: String?): KnightTrait =
            entries.firstOrNull { it.id == raw } ?: NONE
    }
}

enum class ChargePace(val label: String, val delayMs: Long) {
    MANUAL("Step", 0L),
    AUTO_FAST("Fast", 340L),
    SUSPENSE("Drama", 950L),
}

data class HouseRules(
    val heroicTraitsEnabled: Boolean = false,
    val suddenDeathTieBreak: Boolean = true,
    val fiveRunFinals: Boolean = false,
)

data class StrikeOdds(
    val netModifier: Int,
    val glancingPct: Int,
    val lightPct: Int,
    val heavyPct: Int,
    val brokenPct: Int,
    val unhorsePct: Int,
    val targetLight: String,
    val targetHeavy: String,
) {
    companion object {
        fun compute(
            positionBonus: Int,
            tacticBonus: Int,
            effectiveBruises: Int,
            opponentHasShield: Boolean,
        ): StrikeOdds {
            val mod = positionBonus + tacticBonus - effectiveBruises
            var glancing = 0
            var light = 0
            var heavy = 0
            var lightMin: Int? = null
            var heavyMin: Int? = null

            for (die in 1..6) {
                val total = die + mod
                val raw = JoustEngine.resolveBlowType(total)
                val finalBlow = if (raw == BlowType.HEAVY && opponentHasShield) BlowType.LIGHT else raw
                when (finalBlow) {
                    BlowType.GLANCING -> glancing++
                    BlowType.LIGHT -> {
                        light++
                        if (lightMin == null) lightMin = die
                    }
                    BlowType.HEAVY -> {
                        heavy++
                        if (heavyMin == null) heavyMin = die
                    }
                }
            }
            val landCount = light + heavy
            val brokenPct = ((landCount / 6.0) * 0.5 * 100).toInt()
            val unhorsePct = ((heavy / 6.0) * (1.0 / 6.0) * 100).toInt()
            return StrikeOdds(
                netModifier = mod,
                glancingPct = (glancing * 100 + 3) / 6,
                lightPct = (light * 100 + 3) / 6,
                heavyPct = (heavy * 100 + 3) / 6,
                brokenPct = brokenPct,
                unhorsePct = unhorsePct,
                targetLight = lightMin?.let { "$it+" } ?: "—",
                targetHeavy = heavyMin?.let { "$it+" } ?: if (opponentHasShield) "Blocked" else "—",
            )
        }
    }
}

data class KnightTitle(
    val title: String,
    val requirement: String,
    val unlocked: Boolean,
)

object TitleCatalog {
    fun evaluateTitles(profile: CloudUserProfile): List<KnightTitle> = listOf(
        KnightTitle("Novice Rider", "Enter the Lists", true),
        KnightTitle("Sworn Squire", "Win 1 Joust", profile.wins >= 1),
        KnightTitle("Splinter-King", "Break 5 Lances", profile.brokenLances >= 5),
        KnightTitle("Ironbreaker", "Unhorse 3 Rivals", profile.unhorsings >= 3),
        KnightTitle("Unbeaten", "Reach a 3-Win Streak", profile.bestStreak >= 3),
        KnightTitle("Grand Champion", "Win a Tournament", profile.tournamentsWon >= 1),
        KnightTitle("Master Tactician", "Play 15 Runs of Tactics", (profile.lungeCount + profile.shieldCount + profile.counterCount) >= 15),
        KnightTitle("Lord of the Lists", "Earn 1,000 Renown", profile.renown >= 1000),
    )

    fun highestUnlockedTitle(profile: CloudUserProfile): String =
        evaluateTitles(profile).lastOrNull { it.unlocked }?.title ?: "Novice Rider"
}

// --- Firestore-aligned @Keep Models ---

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    val userId: String = "",
    val knightName: String = KnightHeraldry.CRIMSON.defaultName,
    val heraldryId: String = KnightHeraldry.CRIMSON.id,
    val shieldPattern: String = ShieldPattern.STRIPE.id,
    val motto: String = "Honor Above All",
    val traitId: String = KnightTrait.NONE.id,
    val wins: Long = 0L,
    val losses: Long = 0L,
    val draws: Long = 0L,
    val joustsPlayed: Long = 0L,
    val unhorsings: Long = 0L,
    val brokenLances: Long = 0L,
    val currentStreak: Long = 0L,
    val bestStreak: Long = 0L,
    val lungeCount: Long = 0L,
    val shieldCount: Long = 0L,
    val counterCount: Long = 0L,
    val tournamentsWon: Long = 0L,
    val renown: Long = 0L,
    val activeTitle: String = "Novice Rider",
    val coatOfArms: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    val userId: String = "",
    val knightName: String = "",
    val heraldryId: String = KnightHeraldry.CRIMSON.id,
    val shieldPattern: String = ShieldPattern.STRIPE.id,
    val coatOfArms: String = "",
    val activeTitle: String = "Novice Rider",
    val wins: Long = 0L,
    val joustsPlayed: Long = 0L,
    val unhorsings: Long = 0L,
    val brokenLances: Long = 0L,
    val tournamentsWon: Long = 0L,
    val renown: Long = 0L,
    val publicEntry: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MatchRecord(
    @DocumentId val id: String = "",
    val opponentName: String = "",
    val opponentHeraldry: String = KnightHeraldry.SAPPHIRE.id,
    val mode: String = "VS_AI",
    val outcome: String = "WIN",
    val playerScore: Long = 0L,
    val opponentScore: Long = 0L,
    val brokenLances: Long = 0L,
    val reason: String = "Points",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class OnlineDuel(
    @DocumentId val id: String = "",
    val joinCode: String = "",
    val hostUid: String = "",
    val hostName: String = "",
    val hostHeraldry: String = KnightHeraldry.CRIMSON.id,
    val hostPattern: String = ShieldPattern.STRIPE.id,
    val guestUid: String = "",
    val guestName: String = "",
    val guestHeraldry: String = KnightHeraldry.SAPPHIRE.id,
    val guestPattern: String = ShieldPattern.STRIPE.id,
    val memberUids: List<String> = emptyList(),
    val status: String = "WAITING",
    val runNumber: Long = 1L,
    val maxRuns: Long = 3L,
    val hostTactic: String = "",
    val guestTactic: String = "",
    val scoreA: Long = 0L,
    val scoreB: Long = 0L,
    val posA: Long = 0L,
    val posB: Long = 0L,
    val bruisesA: Long = 0L,
    val bruisesB: Long = 0L,
    val brokenA: Long = 0L,
    val brokenB: Long = 0L,
    val failuresA: Long = 0L,
    val failuresB: Long = 0L,
    val winnerUid: String = "",
    val lastNote: String = "",
    val hostEmote: String = "",
    val guestEmote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

// --- Companion Mini-Events ---

enum class MiniEventType { ARCHERY, FOOT_COMBAT }

enum class FootMove(val label: String, val rule: String) {
    SLASH("Slash", "Beats Feint"),
    PARRY("Parry", "Beats Slash"),
    FEINT("Feint", "Beats Parry");

    fun beats(other: FootMove): Boolean = when (this) {
        SLASH -> other == FEINT
        PARRY -> other == SLASH
        FEINT -> other == PARRY
    }
}

enum class FootWeapon(val id: String, val label: String, val perk: String) {
    LONGSWORD("longsword", "Longsword", "Balanced · Classic dueling steel"),
    MACE("mace", "War Mace", "Crushes Parry · +1 dmg on Slash vs Parry"),
    HALBERD("halberd", "Halberd", "Long Reach · +1 bonus clash on tiebreaker");

    companion object {
        fun fromId(raw: String?): FootWeapon =
            entries.firstOrNull { it.id == raw } ?: LONGSWORD
    }
}

enum class DuelEmote(val id: String, val label: String) {
    WELL_STRUCK("WELL_STRUCK", "Well struck!"),
    TO_THE_TILT("TO_THE_TILT", "To the tilt!"),
    FAIR_BOUT("FAIR_BOUT", "Fair bout!"),
    REMATCH("REMATCH", "Rematch?");

    companion object {
        fun fromId(raw: String?): DuelEmote? =
            entries.firstOrNull { it.id == raw }
    }
}

