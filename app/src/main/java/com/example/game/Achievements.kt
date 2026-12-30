package com.example.game

import kotlin.math.min

enum class BadgeTier(val label: String, val points: Int, val order: Int) {
    BRONZE("Bronze", 10, 0),
    SILVER("Silver", 25, 1),
    GOLD("Gold", 50, 2),
    ROYAL("Royal", 100, 3),
}

enum class BadgeCategory(val label: String) {
    JOUST("Joust"),
    TACTICS("Tactics"),
    TOURNEY("Tourney"),
    GLORY("Glory"),
}

enum class BadgeGlyph {
    SWORD,
    SHIELD,
    LANCE,
    CROWN,
    HORSE,
    FLAME,
    TARGET,
    STAR,
    COMPASS,
    PALETTE,
    TROPHY,
    MEDAL,
}

data class BadgeDefinition(
    val id: String,
    val title: String,
    val description: String,
    val flavor: String,
    val tier: BadgeTier,
    val category: BadgeCategory,
    val glyph: BadgeGlyph,
    val target: Int,
    val progressOf: (AchievementSnapshot) -> Int,
) {
    fun progressFor(snapshot: AchievementSnapshot): Int = progressOf(snapshot).coerceIn(0, target)
    fun isSatisfiedBy(snapshot: AchievementSnapshot): Boolean = progressOf(snapshot) >= target
}

data class BadgeProgress(
    val badge: BadgeDefinition,
    val current: Int,
    val unlocked: Boolean,
) {
    val fraction: Float
        get() = if (badge.target <= 0) 1f else (current.toFloat() / badge.target.toFloat()).coerceIn(0f, 1f)
}

/**
 * Unified snapshot combining local DataStore counters and cloud Chronicle career totals
 * so badges unlock instantly offline, in pass-and-play, and honor historical cloud stats.
 */
data class AchievementSnapshot(
    val wins: Int = 0,
    val brokenLances: Int = 0,
    val unhorsings: Int = 0,
    val bestStreak: Int = 0,
    val tournamentsWon: Int = 0,
    val totalTacticRuns: Int = 0,
    val cleanSweeps: Int = 0,
    val archeryWins: Int = 0,
    val footCombatWins: Int = 0,
    val goldAims: Int = 0,
    val rosterCount: Int = 0,
    val arenasPlayedCount: Int = 0,
    val renownedPoints: Int = 0,
) {
    val pentathlonKindsWon: Int
        get() = (if (wins >= 1) 1 else 0) +
            (if (archeryWins >= 1) 1 else 0) +
            (if (footCombatWins >= 1) 1 else 0)
}

data class LocalAchievementStats(
    val localWins: Int = 0,
    val localBrokenLances: Int = 0,
    val localUnhorsings: Int = 0,
    val localBestStreak: Int = 0,
    val localCurrentStreak: Int = 0,
    val localTournamentsWon: Int = 0,
    val localTacticRuns: Int = 0,
    val cleanSweeps: Int = 0,
    val goldAims: Int = 0,
    val arenasPlayed: Set<String> = emptySet(),
    val unlockedBadgeIds: Set<String> = emptySet(),
) {
    companion object {
        fun encodeSet(values: Set<String>): String =
            values.filter { it.isNotBlank() }.sorted().joinToString(",")

        fun decodeSet(raw: String?): Set<String> =
            raw.orEmpty()
                .split(',')
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .toSet()
    }
}

object AchievementCatalog {
    val all: List<BadgeDefinition> = listOf(
        // --- JOUST ---
        BadgeDefinition(
            id = "first_blood",
            title = "First Blood",
            description = "Win your first joust",
            flavor = "The herald calls your name for the very first time.",
            tier = BadgeTier.BRONZE,
            category = BadgeCategory.JOUST,
            glyph = BadgeGlyph.SWORD,
            target = 1,
            progressOf = { it.wins },
        ),
        BadgeDefinition(
            id = "lists_veteran",
            title = "Lists Veteran",
            description = "Win 5 jousts",
            flavor = "Splintered ash and thunderous hooves know you well.",
            tier = BadgeTier.SILVER,
            category = BadgeCategory.JOUST,
            glyph = BadgeGlyph.SHIELD,
            target = 5,
            progressOf = { it.wins },
        ),
        BadgeDefinition(
            id = "realm_legend",
            title = "Realm Legend",
            description = "Win 15 jousts",
            flavor = "Bards compose songs before you even lower your visor.",
            tier = BadgeTier.GOLD,
            category = BadgeCategory.JOUST,
            glyph = BadgeGlyph.CROWN,
            target = 15,
            progressOf = { it.wins },
        ),
        BadgeDefinition(
            id = "splinter_bearer",
            title = "Splinter-Bearer",
            description = "Shatter 3 lances",
            flavor = "A fair strike makes the crowd leap from the stands.",
            tier = BadgeTier.BRONZE,
            category = BadgeCategory.JOUST,
            glyph = BadgeGlyph.LANCE,
            target = 3,
            progressOf = { it.brokenLances },
        ),
        BadgeDefinition(
            id = "splinter_king",
            title = "Splinter-King",
            description = "Shatter 15 lances",
            flavor = "The carpenters keep an extra cart of ash just for you.",
            tier = BadgeTier.GOLD,
            category = BadgeCategory.JOUST,
            glyph = BadgeGlyph.LANCE,
            target = 15,
            progressOf = { it.brokenLances },
        ),
        BadgeDefinition(
            id = "saddle_breaker",
            title = "Saddle-Breaker",
            description = "Unhorse a rival knight",
            flavor = "One mighty blow sends steel ringing into the dust.",
            tier = BadgeTier.SILVER,
            category = BadgeCategory.JOUST,
            glyph = BadgeGlyph.HORSE,
            target = 1,
            progressOf = { it.unhorsings },
        ),
        BadgeDefinition(
            id = "ironbreaker",
            title = "Ironbreaker",
            description = "Unhorse 5 rival knights",
            flavor = "Squires brace themselves whenever you take the tilt.",
            tier = BadgeTier.ROYAL,
            category = BadgeCategory.JOUST,
            glyph = BadgeGlyph.HORSE,
            target = 5,
            progressOf = { it.unhorsings },
        ),
        BadgeDefinition(
            id = "unbeaten_streak",
            title = "Unbeaten Streak",
            description = "Win 3 jousts in a row",
            flavor = "Momentum rides at your right stirrup.",
            tier = BadgeTier.SILVER,
            category = BadgeCategory.JOUST,
            glyph = BadgeGlyph.FLAME,
            target = 3,
            progressOf = { it.bestStreak },
        ),
        BadgeDefinition(
            id = "invincible",
            title = "Invincible",
            description = "Win 5 jousts in a row",
            flavor = "Not a helm in the realm can withstand your charge.",
            tier = BadgeTier.ROYAL,
            category = BadgeCategory.JOUST,
            glyph = BadgeGlyph.FLAME,
            target = 5,
            progressOf = { it.bestStreak },
        ),

        // --- TACTICS ---
        BadgeDefinition(
            id = "clean_sweep",
            title = "Unblemished",
            description = "Win a joust taking 0 bruises",
            flavor = "Victory without a single dent upon your heraldic plate.",
            tier = BadgeTier.GOLD,
            category = BadgeCategory.TACTICS,
            glyph = BadgeGlyph.SHIELD,
            target = 1,
            progressOf = { it.cleanSweeps },
        ),
        BadgeDefinition(
            id = "master_tactician",
            title = "Master Tactician",
            description = "Play 15 tactic runs",
            flavor = "You read the tilt rail like an open parchment.",
            tier = BadgeTier.SILVER,
            category = BadgeCategory.TACTICS,
            glyph = BadgeGlyph.MEDAL,
            target = 15,
            progressOf = { it.totalTacticRuns },
        ),
        BadgeDefinition(
            id = "golden_aim",
            title = "Golden Aim",
            description = "Hit a Gold Sweet-Spot shot in Archery",
            flavor = "Still breath, steady draw, true fletching.",
            tier = BadgeTier.SILVER,
            category = BadgeCategory.TACTICS,
            glyph = BadgeGlyph.TARGET,
            target = 1,
            progressOf = { it.goldAims },
        ),

        // --- TOURNEY & SIDE EVENTS ---
        BadgeDefinition(
            id = "royal_archer",
            title = "Royal Archer",
            description = "Win an Archery shootout",
            flavor = "The gallery erupts as your shaft splits the straw.",
            tier = BadgeTier.BRONZE,
            category = BadgeCategory.TOURNEY,
            glyph = BadgeGlyph.TARGET,
            target = 1,
            progressOf = { it.archeryWins },
        ),
        BadgeDefinition(
            id = "robins_heir",
            title = "Robin's Heir",
            description = "Win 5 Archery shootouts",
            flavor = "Crosswind or gale, your arrows obey only you.",
            tier = BadgeTier.GOLD,
            category = BadgeCategory.TOURNEY,
            glyph = BadgeGlyph.TARGET,
            target = 5,
            progressOf = { it.archeryWins },
        ),
        BadgeDefinition(
            id = "pit_champion",
            title = "Pit Champion",
            description = "Win a Foot Combat melee",
            flavor = "When the lance shatters, steel finishes the tale.",
            tier = BadgeTier.BRONZE,
            category = BadgeCategory.TOURNEY,
            glyph = BadgeGlyph.SWORD,
            target = 1,
            progressOf = { it.footCombatWins },
        ),
        BadgeDefinition(
            id = "steel_tempest",
            title = "Steel Tempest",
            description = "Win 5 Foot Combat melees",
            flavor = "Sparks dance around your blade inside the sandpit ropes.",
            tier = BadgeTier.GOLD,
            category = BadgeCategory.TOURNEY,
            glyph = BadgeGlyph.SWORD,
            target = 5,
            progressOf = { it.footCombatWins },
        ),
        BadgeDefinition(
            id = "royal_pentathlete",
            title = "Royal Pentathlete",
            description = "Win Joust, Archery & Foot Combat",
            flavor = "Complete mastery of horse, bow, and longsword.",
            tier = BadgeTier.ROYAL,
            category = BadgeCategory.TOURNEY,
            glyph = BadgeGlyph.TROPHY,
            target = 3,
            progressOf = { it.pentathlonKindsWon },
        ),
        BadgeDefinition(
            id = "grand_champion",
            title = "Grand Champion",
            description = "Claim a Tournament crown",
            flavor = "The royal garland rests proudly upon your helm.",
            tier = BadgeTier.ROYAL,
            category = BadgeCategory.TOURNEY,
            glyph = BadgeGlyph.CROWN,
            target = 1,
            progressOf = { it.tournamentsWon },
        ),

        // --- GLORY ---
        BadgeDefinition(
            id = "heraldic_artisan",
            title = "Heraldic Artisan",
            description = "Save a knight to your Local Roster",
            flavor = "Your family crest is etched into tournament lore.",
            tier = BadgeTier.BRONZE,
            category = BadgeCategory.GLORY,
            glyph = BadgeGlyph.PALETTE,
            target = 1,
            progressOf = { it.rosterCount },
        ),
        BadgeDefinition(
            id = "world_traveler",
            title = "World Traveler",
            description = "Joust in all 5 Arena Themes",
            flavor = "From sunlit keeps to Highland rain, every field remembers you.",
            tier = BadgeTier.SILVER,
            category = BadgeCategory.GLORY,
            glyph = BadgeGlyph.COMPASS,
            target = 5,
            progressOf = { it.arenasPlayedCount },
        ),
    )

    fun byId(id: String): BadgeDefinition? = all.firstOrNull { it.id == id }

    fun buildSnapshot(
        local: LocalAchievementStats,
        cloud: CloudUserProfile?,
        archeryWins: Int,
        footCombatWins: Int,
        rosterCount: Int,
    ): AchievementSnapshot {
        val cWins = cloud?.wins?.toInt() ?: 0
        val cBroken = cloud?.brokenLances?.toInt() ?: 0
        val cUnhorsed = cloud?.unhorsings?.toInt() ?: 0
        val cBestStreak = cloud?.bestStreak?.toInt() ?: 0
        val cTourneys = cloud?.tournamentsWon?.toInt() ?: 0
        val cTactics = ((cloud?.lungeCount ?: 0L) + (cloud?.shieldCount ?: 0L) + (cloud?.counterCount ?: 0L)).toInt()
        val cRenown = cloud?.renown?.toInt() ?: 0

        return AchievementSnapshot(
            wins = maxOf(local.localWins, cWins),
            brokenLances = maxOf(local.localBrokenLances, cBroken),
            unhorsings = maxOf(local.localUnhorsings, cUnhorsed),
            bestStreak = maxOf(local.localBestStreak, cBestStreak),
            tournamentsWon = maxOf(local.localTournamentsWon, cTourneys),
            totalTacticRuns = maxOf(local.localTacticRuns, cTactics),
            cleanSweeps = local.cleanSweeps,
            archeryWins = archeryWins,
            footCombatWins = footCombatWins,
            goldAims = local.goldAims,
            rosterCount = rosterCount,
            arenasPlayedCount = min(ArenaTheme.entries.size, local.arenasPlayed.size),
            renownedPoints = cRenown,
        )
    }

    fun evaluate(
        snapshot: AchievementSnapshot,
        persistedUnlockedIds: Set<String>,
    ): List<BadgeProgress> = all.map { def ->
        val progress = def.progressFor(snapshot)
        val unlocked = def.id in persistedUnlockedIds || def.isSatisfiedBy(snapshot)
        BadgeProgress(
            badge = def,
            current = if (unlocked) def.target else progress,
            unlocked = unlocked,
        )
    }

    fun newlyUnlocked(
        snapshot: AchievementSnapshot,
        alreadyUnlockedIds: Set<String>,
    ): List<BadgeDefinition> = all.filter { def ->
        def.id !in alreadyUnlockedIds && def.isSatisfiedBy(snapshot)
    }

    fun honorPoints(progressList: List<BadgeProgress>): Int =
        progressList.filter { it.unlocked }.sumOf { it.badge.tier.points }

    fun honorRank(points: Int): String = when {
        points >= 650 -> "Sovereign of the Lists"
        points >= 450 -> "High Lord"
        points >= 300 -> "Knight-Errant"
        points >= 175 -> "Banneret"
        points >= 75 -> "Sworn Squire"
        else -> "Royal Page"
    }
}
