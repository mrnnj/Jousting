package com.example.game

enum class KnightHeraldry(
    val id: String,
    val defaultName: String,
    val title: String,
    val monogram: String,
) {
    CRIMSON("crimson", "Sir Aldric", "the Scarlet", "F"),
    SAPPHIRE("sapphire", "Sir Roland", "of Azure", "R"),
    GOLD("gold", "Sir Godfrey", "the Gilded", "G"),
    SABLE("sable", "Sir Malrik", "the Black", "M");

    val fullTitle: String get() = "$defaultName $title"

    companion object {
        fun fromId(raw: String?): KnightHeraldry =
            entries.firstOrNull { it.id == raw } ?: CRIMSON
    }
}

enum class GameMode {
    VS_AI,
    PASS_AND_PLAY,
    TOURNAMENT,
}

enum class AiDifficulty(val label: String) {
    SQUIRE("Squire"),
    KNIGHT("Knight"),
    CHAMPION("Champion"),
}

enum class TacticCard(val displayName: String, val shortRule: String) {
    LUNGE("Lunge", "Beats Counter · +1 Strike"),
    SHIELD("Shield", "Beats Lunge · Heavy → Light"),
    COUNTER("Counter", "Beats Shield · +1 Strike");

    fun beats(other: TacticCard): Boolean = when (this) {
        LUNGE -> other == COUNTER
        SHIELD -> other == LUNGE
        COUNTER -> other == SHIELD
    }
}

enum class TacticAdvantage(val label: String) {
    NONE("No Advantage"),
    STRIKE_PLUS_ONE("+1 Strike"),
    SHIELD_DEFENSE("Heavy → Light"),
}

enum class RiderSlot {
    A, B;
    val other: RiderSlot get() = if (this == A) B else A
}

enum class JoustPhase {
    SELECT_TACTIC_A,
    HANDOFF_TO_B,
    SELECT_TACTIC_B,
    THE_KICK,
    THE_CHARGE,
    FAILURE_TO_START,
    REVEAL_TACTICS,
    TASTE_OF_THE_LANCE,
    RUN_SUMMARY,
    JOUST_OVER,
}

enum class BlowType(val label: String, val basePoints: Int) {
    GLANCING("Glancing Blow", 0),
    LIGHT("Light Blow", 2),
    HEAVY("Heavy Blow", 3),
}

enum class InjuryOutcome(val label: String) {
    NONE("No Effect"),
    BRUISED("Bruised!"),
    UNHORSED("Unhorsed!"),
}

enum class FinishReason {
    POINTS,
    TIE_BREAKER_BRUISES,
    HONORABLE_DRAW,
    UNHORSED,
    DOUBLE_UNHORSED,
    DISQUALIFIED,
}

data class KnightProfile(
    val id: String,
    val name: String,
    val heraldry: KnightHeraldry,
    val isHuman: Boolean,
    val pattern: ShieldPattern = ShieldPattern.STRIPE,
    val motto: String = "",
    val trait: KnightTrait = KnightTrait.NONE,
    val coatOfArms: CoatOfArms? = null,
) {
    val resolvedCoatOfArms: CoatOfArms
        get() = coatOfArms ?: CoatOfArms.defaultFor(heraldry, pattern)
}

data class KickRollResult(
    val rawDie: Int,
    val penalty: Int,
    val effectiveValue: Int,
    val spacesMoved: Int,
)

data class ChargeRollResult(
    val rider: RiderSlot,
    val whiteDie1: Int,
    val whiteDie2: Int,
    val redDie: Int,
    val rawTotal: Int,
    val finalMove: Int,
    val actualMoved: Int,
    val reachedContact: Boolean,
    val traitBonusApplied: Boolean = false,
)

data class LanceStrikeResult(
    val attacker: RiderSlot,
    val whiteDie: Int,
    val redDie: Int,
    val positionBonus: Int,
    val tacticBonus: Int,
    val bruisePenalty: Int,
    val modifiedTotal: Int,
    val rawBlow: BlowType,
    val shieldDowngraded: Boolean,
    val finalBlow: BlowType,
    val lanceBroken: Boolean,
    val pointsScored: Int,
    val injuryRoll: Int? = null,
    val injuryOutcome: InjuryOutcome = InjuryOutcome.NONE,
    val pendingInjuryRoll: Boolean = false,
    val crowdBonusPoint: Boolean = false,
)

data class RunRecord(
    val runNumber: Int,
    val tacticA: TacticCard?,
    val tacticB: TacticCard?,
    val advantageA: TacticAdvantage,
    val advantageB: TacticAdvantage,
    val posA: Int,
    val posB: Int,
    val strikeA: LanceStrikeResult?,
    val strikeB: LanceStrikeResult?,
    val failureBy: RiderSlot? = null,
)

data class RiderState(
    val profile: KnightProfile,
    val position: Int = 0,
    val score: Int = 0,
    val bruises: Int = 0,
    val bruisesInflicted: Int = 0,
    val brokenLances: Int = 0,
    val failuresToStart: Int = 0,
    val isUnhorsed: Boolean = false,
    val isDisqualified: Boolean = false,
    val selectedTactic: TacticCard? = null,
    val tacticAdvantage: TacticAdvantage = TacticAdvantage.NONE,
    val lastKick: KickRollResult? = null,
    val lastCharge: ChargeRollResult? = null,
    val lastStrike: LanceStrikeResult? = null,
    val chargeTraitUsedThisRun: Boolean = false,
    val crowdBonusUsed: Boolean = false,
)

data class LogEntry(
    val id: Long,
    val runNumber: Int,
    val text: String,
    val isHighlight: Boolean = false,
)

data class JoustResult(
    val winner: RiderSlot?,
    val reason: FinishReason,
    val summaryText: String,
)

data class JoustState(
    val mode: GameMode,
    val difficulty: AiDifficulty,
    val maxRuns: Int = 3,
    val currentRun: Int = 1,
    val phase: JoustPhase = JoustPhase.SELECT_TACTIC_A,
    val riderA: RiderState,
    val riderB: RiderState,
    val kickWinner: RiderSlot? = null,
    val kickWasTie: Boolean = false,
    val activeChargeRider: RiderSlot? = null,
    val failureOffender: RiderSlot? = null,
    val lastChargeRoll: ChargeRollResult? = null,
    val runHistory: List<RunRecord> = emptyList(),
    val logs: List<LogEntry> = emptyList(),
    val result: JoustResult? = null,
    val isTournamentMatch: Boolean = false,
    val tournamentMatchLabel: String? = null,
    val nextLogId: Long = 1L,
    val impactFlashToken: Int = 0,
    val diceRollToken: Int = 0,
    val splinterBurstToken: Int = 0,
    val heavyShakeToken: Int = 0,
    val heraldCallout: String = "",
    val houseRules: HouseRules = HouseRules(),
    val suddenDeathActive: Boolean = false,
    val crowdHeat: Int = 20,
    val royalFavorActiveA: Boolean = false,
    val royalFavorUsedA: Boolean = false,
    val circuitBossId: String? = null,
    val isDailyChallenge: Boolean = false,
    val isPentathlonBout: Boolean = false,
    val rivalRosterId: String? = null,
    val activeOath: TournamentOath = TournamentOath.NONE,
    val kicksWonA: Int = 0,
    val lastFlorinsEarned: Int = 0,
    val ceremonyDone: Boolean = false,
) {
    fun rider(slot: RiderSlot): RiderState = if (slot == RiderSlot.A) riderA else riderB

    fun updateRider(slot: RiderSlot, transform: (RiderState) -> RiderState): JoustState =
        if (slot == RiderSlot.A) copy(riderA = transform(riderA))
        else copy(riderB = transform(riderB))

    fun appendLog(text: String, isHighlight: Boolean = false): JoustState = copy(
        logs = (logs + LogEntry(nextLogId, currentRun, text, isHighlight)).takeLast(80),
        nextLogId = nextLogId + 1L,
    )
}

data class TournamentMatch(
    val roundIndex: Int,
    val matchIndex: Int,
    val title: String,
    val knightA: KnightProfile?,
    val knightB: KnightProfile?,
    val winner: KnightProfile? = null,
    val scoreA: Int = 0,
    val scoreB: Int = 0,
    val finishNote: String? = null,
) {
    val idKey: String get() = "r${roundIndex}_m${matchIndex}"
    val isReady: Boolean get() = knightA != null && knightB != null && winner == null
    val involvesHuman: Boolean get() = (knightA?.isHuman == true || knightB?.isHuman == true)
    val bothHuman: Boolean get() = (knightA?.isHuman == true && knightB?.isHuman == true)
}

data class TournamentState(
    val size: Int,
    val humanCount: Int,
    val rounds: List<List<TournamentMatch>>,
    val champion: KnightProfile? = null,
    val difficulty: AiDifficulty = AiDifficulty.KNIGHT,
    val houseRules: HouseRules = HouseRules(),
    val storylineFeed: List<String> = emptyList(),
) {
    fun matchAt(roundIndex: Int, matchIndex: Int): TournamentMatch? =
        rounds.getOrNull(roundIndex)?.getOrNull(matchIndex)

    fun roundLabel(roundIndex: Int): String = when (rounds.size - roundIndex) {
        1 -> "Grand Final"
        2 -> "Semifinals"
        3 -> "Quarterfinals"
        else -> "Round of ${1 shl (rounds.size - roundIndex)}"
    }
}
