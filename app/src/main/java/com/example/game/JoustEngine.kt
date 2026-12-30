package com.example.game

import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

fun interface DiceRoller {
    fun rollD6(): Int
}

class RandomDiceRoller(private val random: Random = Random.Default) : DiceRoller {
    override fun rollD6(): Int = random.nextInt(1, 7)
}

/**
 * Pure Kotlin implementation of "To Cry a Joust" v2.0 tabletop rules + optional House Rules & Heroic Traits.
 */
class JoustEngine(
    private val dice: DiceRoller = RandomDiceRoller(),
    private val random: Random = Random.Default,
) {
    companion object {
        const val FIELD_LENGTH = 24
        const val FAILURE_TO_START_SPACE = 5
        const val MIDPOINT_SPACE = 12
        const val MAX_RUNS = 3
        const val DISQUALIFY_FAILURES = 2

        fun positionBonus(position: Int): Int = when {
            position >= 16 -> 2
            position >= 13 -> 1
            else -> 0
        }

        fun evaluateTactics(
            tacticA: TacticCard,
            tacticB: TacticCard,
        ): Pair<TacticAdvantage, TacticAdvantage> {
            if (tacticA == tacticB) return TacticAdvantage.NONE to TacticAdvantage.NONE
            return when {
                tacticA.beats(tacticB) -> tacticAdvantageFor(tacticA) to TacticAdvantage.NONE
                else -> TacticAdvantage.NONE to tacticAdvantageFor(tacticB)
            }
        }

        private fun tacticAdvantageFor(card: TacticCard): TacticAdvantage = when (card) {
            TacticCard.LUNGE -> TacticAdvantage.STRIKE_PLUS_ONE
            TacticCard.COUNTER -> TacticAdvantage.STRIKE_PLUS_ONE
            TacticCard.SHIELD -> TacticAdvantage.SHIELD_DEFENSE
        }

        fun resolveBlowType(modifiedTotal: Int): BlowType = when {
            modifiedTotal <= 2 -> BlowType.GLANCING
            modifiedTotal <= 4 -> BlowType.LIGHT
            else -> BlowType.HEAVY
        }

        fun effectiveBruisesFor(rider: RiderState, traitsEnabled: Boolean): Int {
            return if (traitsEnabled && rider.profile.trait == KnightTrait.IRON_WILL && rider.bruises > 0) {
                rider.bruises - 1
            } else {
                rider.bruises
            }
        }
    }

    fun newJoust(
        riderA: KnightProfile,
        riderB: KnightProfile,
        mode: GameMode,
        difficulty: AiDifficulty,
        maxRuns: Int = MAX_RUNS,
        houseRules: HouseRules = HouseRules(),
        isTournamentMatch: Boolean = false,
        tournamentMatchLabel: String? = null,
        circuitBossId: String? = null,
        isDailyChallenge: Boolean = false,
        isPentathlonBout: Boolean = false,
        rivalRosterId: String? = null,
    ): JoustState {
        return JoustState(
            mode = mode,
            difficulty = difficulty,
            maxRuns = maxRuns,
            currentRun = 1,
            phase = JoustPhase.SELECT_TACTIC_A,
            riderA = RiderState(riderA),
            riderB = RiderState(riderB),
            isTournamentMatch = isTournamentMatch,
            tournamentMatchLabel = tournamentMatchLabel,
            houseRules = houseRules,
            circuitBossId = circuitBossId,
            isDailyChallenge = isDailyChallenge,
            isPentathlonBout = isPentathlonBout,
            rivalRosterId = rivalRosterId,
            crowdHeat = 20,
            heraldCallout = JoustHerald.joustStart(1),
        ).appendLog("Run 1 begins! Riders to the line.", isHighlight = true)
    }

    fun claimRoyalFavor(state: JoustState): JoustState {
        if (state.crowdHeat < 60 || state.royalFavorUsedA || state.royalFavorActiveA) return state
        return state.copy(
            royalFavorActiveA = true,
            royalFavorUsedA = true,
            heraldCallout = "The gallery erupts! ${state.riderA.profile.name} claims Royal Favor (+1 Strike)!",
        ).appendLog("Royal Favor claimed! ${state.riderA.profile.name} gains +1 Strike on their next clash.", isHighlight = true)
    }

    fun selectAiTactic(
        self: RiderState,
        opponent: RiderState,
        difficulty: AiDifficulty,
        history: List<RunRecord>,
        aiSlot: RiderSlot,
    ): TacticCard {
        val all = TacticCard.entries
        return when (difficulty) {
            AiDifficulty.SQUIRE -> all[random.nextInt(all.size)]
            AiDifficulty.KNIGHT -> {
                val weights = mutableListOf(TacticCard.LUNGE, TacticCard.SHIELD, TacticCard.COUNTER)
                if (self.bruises > 0) weights.add(TacticCard.SHIELD)
                if (self.score < opponent.score) weights.add(TacticCard.LUNGE)
                weights[random.nextInt(weights.size)]
            }
            AiDifficulty.CHAMPION -> {
                val lastOpponentTactic = history.lastOrNull()?.let {
                    if (aiSlot == RiderSlot.A) it.tacticB else it.tacticA
                }
                if (lastOpponentTactic != null && random.nextFloat() < 0.65f) {
                    all.first { it.beats(lastOpponentTactic) }
                } else if (self.bruises >= 1 && random.nextFloat() < 0.55f) {
                    TacticCard.SHIELD
                } else {
                    all[random.nextInt(all.size)]
                }
            }
        }
    }

    fun chooseTactic(state: JoustState, slot: RiderSlot, tactic: TacticCard): JoustState {
        val updated = state.updateRider(slot) { it.copy(selectedTactic = tactic) }
        val twoHumans = updated.riderA.profile.isHuman && updated.riderB.profile.isHuman
        return if (twoHumans) {
            if (slot == RiderSlot.A) {
                updated.copy(
                    phase = JoustPhase.HANDOFF_TO_B,
                    heraldCallout = "${updated.riderA.profile.name} locks a card in secret!",
                ).appendLog("${updated.riderA.profile.name} placed a tactic face down.")
            } else {
                updated.copy(
                    phase = JoustPhase.THE_KICK,
                    heraldCallout = "Both tactics set! Kick for initiative!",
                )
                    .appendLog("${updated.riderB.profile.name} placed a tactic face down.")
                    .appendLog("Both riders set! Time for The Kick.", isHighlight = true)
            }
        } else {
            if (slot == RiderSlot.A) {
                val aiTactic = selectAiTactic(
                    self = updated.riderB,
                    opponent = updated.riderA,
                    difficulty = updated.difficulty,
                    history = updated.runHistory,
                    aiSlot = RiderSlot.B,
                )
                updated.updateRider(RiderSlot.B) { it.copy(selectedTactic = aiTactic) }
                    .copy(
                        phase = JoustPhase.THE_KICK,
                        heraldCallout = "Tactics sealed face down! Roll The Kick!",
                    )
                    .appendLog("Both riders placed their tactic cards face down.")
                    .appendLog("Time for The Kick!", isHighlight = true)
            } else {
                updated
            }
        }
    }

    fun rollKick(state: JoustState): JoustState {
        val isTieBreakRoll = state.kickWasTie
        val rawA = dice.rollD6()
        val rawB = dice.rollD6()
        val effBruisesA = effectiveBruisesFor(state.riderA, state.houseRules.heroicTraitsEnabled)
        val effBruisesB = effectiveBruisesFor(state.riderB, state.houseRules.heroicTraitsEnabled)
        val penaltyA = if (effBruisesA > 0) 1 else 0
        val penaltyB = if (effBruisesB > 0) 1 else 0
        val effA = rawA - penaltyA
        val effB = rawB - penaltyB

        val moveA = if (isTieBreakRoll) 0 else (max(1, effA) + 1) / 2
        val moveB = if (isTieBreakRoll) 0 else (max(1, effB) + 1) / 2

        val kickA = KickRollResult(rawA, penaltyA, effA, moveA)
        val kickB = KickRollResult(rawB, penaltyB, effB, moveB)

        val newPosA = min(FIELD_LENGTH, state.riderA.position + moveA)
        val newPosB = min(FIELD_LENGTH, state.riderB.position + moveB)

        var next = state
            .updateRider(RiderSlot.A) { it.copy(lastKick = kickA, position = newPosA) }
            .updateRider(RiderSlot.B) { it.copy(lastKick = kickB, position = newPosB) }
            .copy(diceRollToken = state.diceRollToken + 1)

        next = next
            .appendLog(formatKickLog(state.riderA.profile.name, kickA, isTieBreakRoll))
            .appendLog(formatKickLog(state.riderB.profile.name, kickB, isTieBreakRoll))

        return if (effA == effB) {
            next.copy(
                kickWinner = null,
                kickWasTie = true,
                phase = JoustPhase.THE_KICK,
                heraldCallout = JoustHerald.kickTie(),
            ).appendLog("Tie on the Kick ($effA vs $effB)! Re-roll for initiative (no movement).", isHighlight = true)
        } else {
            val winner = if (effA > effB) RiderSlot.A else RiderSlot.B
            val winnerName = next.rider(winner).profile.name
            next.copy(
                kickWinner = winner,
                kickWasTie = false,
                activeChargeRider = winner,
                phase = JoustPhase.THE_CHARGE,
                kicksWonA = if (winner == RiderSlot.A) next.kicksWonA + 1 else next.kicksWonA,
                heraldCallout = "$winnerName wins the kick and spurs ahead!",
            ).appendLog("$winnerName wins the Kick and charges first!", isHighlight = true)
        }
    }

    private fun formatKickLog(name: String, roll: KickRollResult, isTieBreak: Boolean): String {
        val penText = if (roll.penalty > 0) " (${roll.rawDie}-${roll.penalty} bruised = ${roll.effectiveValue})" else " (${roll.effectiveValue})"
        return if (isTieBreak) "$name tie-break kick: rolled ${roll.rawDie}$penText"
        else "$name kicks off: rolled ${roll.rawDie}$penText → +${roll.spacesMoved} spaces"
    }

    fun rollCharge(state: JoustState): JoustState {
        val active = state.activeChargeRider ?: RiderSlot.A
        val other = active.other
        val activeRider = state.rider(active)
        val otherRider = state.rider(other)

        val w1 = dice.rollD6()
        val w2 = dice.rollD6()
        val r = dice.rollD6()
        val rawTotal = (w1 + w2) - r
        val baseMove = max(1, rawTotal)

        val applyHeavyCharger = state.houseRules.heroicTraitsEnabled &&
            activeRider.profile.trait == KnightTrait.HEAVY_CHARGER &&
            !activeRider.chargeTraitUsedThisRun
        val finalMove = baseMove + if (applyHeavyCharger) 1 else 0

        val maxAllowed = max(0, FIELD_LENGTH - otherRider.position)
        val tentativePos = activeRider.position + finalMove
        val reachedContact = tentativePos >= maxAllowed
        val newPos = min(tentativePos, maxAllowed)
        val actualMoved = newPos - activeRider.position

        val chargeResult = ChargeRollResult(
            rider = active,
            whiteDie1 = w1,
            whiteDie2 = w2,
            redDie = r,
            rawTotal = rawTotal,
            finalMove = finalMove,
            actualMoved = actualMoved,
            reachedContact = reachedContact,
            traitBonusApplied = applyHeavyCharger,
        )

        var next = state
            .updateRider(active) {
                it.copy(
                    position = newPos,
                    lastCharge = chargeResult,
                    chargeTraitUsedThisRun = it.chargeTraitUsedThisRun || applyHeavyCharger,
                )
            }
            .copy(
                lastChargeRoll = chargeResult,
                diceRollToken = state.diceRollToken + 1,
                crowdHeat = min(100, state.crowdHeat + if (reachedContact) 10 else if (actualMoved >= 7) 6 else 0),
            )

        val clampNote = if (rawTotal <= 0) " (min 1)" else ""
        val traitNote = if (applyHeavyCharger) " +1 Heavy Charger" else ""
        next = next.appendLog(
            "${activeRider.profile.name} charges: ($w1+$w2)-$r = $rawTotal$clampNote$traitNote → moved $actualMoved (space $newPos)."
        )

        if (!reachedContact) {
            val comment = JoustHerald.chargeComment(actualMoved)
            return next.copy(
                activeChargeRider = other,
                heraldCallout = comment.ifBlank { "${next.rider(other).profile.name}, answer the charge!" },
            )
        }

        val failA = next.riderA.position < FAILURE_TO_START_SPACE
        val failB = next.riderB.position < FAILURE_TO_START_SPACE
        val offender = when {
            failA -> RiderSlot.A
            failB -> RiderSlot.B
            else -> null
        }

        if (offender != null) {
            val opponent = offender.other
            val offenderFailures = next.rider(offender).failuresToStart + 1
            val dq = offenderFailures >= DISQUALIFY_FAILURES

            next = next
                .updateRider(offender) {
                    it.copy(failuresToStart = offenderFailures, isDisqualified = dq)
                }
                .updateRider(opponent) {
                    it.copy(score = it.score + 1)
                }
                .copy(
                    failureOffender = offender,
                    impactFlashToken = next.impactFlashToken + 1,
                    heraldCallout = JoustHerald.failureToStart(),
                )

            val offName = next.rider(offender).profile.name
            val oppName = next.rider(opponent).profile.name
            next = next.appendLog(
                "Failure to Start! $offName stopped before X (space ${next.rider(offender).position}/5). $oppName gains +1 bonus point!",
                isHighlight = true,
            )

            return if (dq) {
                val res = JoustResult(
                    winner = opponent,
                    reason = FinishReason.DISQUALIFIED,
                    summaryText = "$offName failed to start twice and retires in humiliation. $oppName wins the joust!",
                )
                next.copy(
                    phase = JoustPhase.JOUST_OVER,
                    result = res,
                    runHistory = next.runHistory + RunRecord(
                        runNumber = next.currentRun,
                        tacticA = next.riderA.selectedTactic,
                        tacticB = next.riderB.selectedTactic,
                        advantageA = TacticAdvantage.NONE,
                        advantageB = TacticAdvantage.NONE,
                        posA = next.riderA.position,
                        posB = next.riderB.position,
                        strikeA = null,
                        strikeB = null,
                        failureBy = offender,
                    ),
                ).appendLog("$offName is DISQUALIFIED!", isHighlight = true)
            } else {
                next.copy(phase = JoustPhase.FAILURE_TO_START)
            }
        }

        return next.copy(
            phase = JoustPhase.REVEAL_TACTICS,
            impactFlashToken = next.impactFlashToken + 1,
            heraldCallout = "Point of Contact! Reveal your tactics!",
        ).appendLog(
            "Point of Contact! (${next.riderA.profile.name} at ${next.riderA.position}, ${next.riderB.profile.name} at ${next.riderB.position})",
            isHighlight = true,
        )
    }

    fun restartAfterFailure(state: JoustState): JoustState {
        return state
            .updateRider(RiderSlot.A) {
                it.copy(
                    position = 0, selectedTactic = null, tacticAdvantage = TacticAdvantage.NONE,
                    lastKick = null, lastCharge = null, lastStrike = null, chargeTraitUsedThisRun = false,
                )
            }
            .updateRider(RiderSlot.B) {
                it.copy(
                    position = 0, selectedTactic = null, tacticAdvantage = TacticAdvantage.NONE,
                    lastKick = null, lastCharge = null, lastStrike = null, chargeTraitUsedThisRun = false,
                )
            }
            .copy(
                phase = JoustPhase.SELECT_TACTIC_A,
                kickWinner = null,
                kickWasTie = false,
                activeChargeRider = null,
                failureOffender = null,
                lastChargeRoll = null,
                heraldCallout = "Run ${state.currentRun} restarts! Riders back to the line.",
            )
            .appendLog("Run ${state.currentRun} restarts! Riders return to the line.", isHighlight = true)
    }

    fun revealTactics(state: JoustState): JoustState {
        val tacA = state.riderA.selectedTactic ?: TacticCard.LUNGE
        val tacB = state.riderB.selectedTactic ?: TacticCard.LUNGE
        val (advA, advB) = evaluateTactics(tacA, tacB)

        val next = state
            .updateRider(RiderSlot.A) { it.copy(tacticAdvantage = advA) }
            .updateRider(RiderSlot.B) { it.copy(tacticAdvantage = advB) }
            .copy(phase = JoustPhase.TASTE_OF_THE_LANCE)

        val msg = when {
            advA != TacticAdvantage.NONE -> "${next.riderA.profile.name}'s ${tacA.displayName} beats ${tacB.displayName}! (${advA.label})"
            advB != TacticAdvantage.NONE -> "${next.riderB.profile.name}'s ${tacB.displayName} beats ${tacA.displayName}! (${advB.label})"
            else -> "Both knights chose ${tacA.displayName}! Advantages cancel out."
        }
        return next.copy(heraldCallout = msg)
            .appendLog("Tactics Revealed: $msg", isHighlight = true)
    }

    fun rollTasteOfTheLance(state: JoustState): JoustState {
        val favorBonusA = if (state.royalFavorActiveA) 1 else 0
        val resA = computeStrike(RiderSlot.A, state.riderA, state.riderB, state.houseRules.heroicTraitsEnabled, favorBonusA)
        val resB = computeStrike(RiderSlot.B, state.riderB, state.riderA, state.houseRules.heroicTraitsEnabled, 0)

        val anyBroken = resA.lanceBroken || resB.lanceBroken
        val anyHeavy = resA.finalBlow == BlowType.HEAVY || resB.finalBlow == BlowType.HEAVY
        val anyShielded = resA.shieldDowngraded || resB.shieldDowngraded
        val heatGain = (if (anyBroken) 24 else 0) + (if (anyHeavy) 18 else 0) + (if (anyShielded) 10 else 0) + 8

        var next = state
            .updateRider(RiderSlot.A) {
                it.copy(
                    score = it.score + resA.pointsScored,
                    brokenLances = it.brokenLances + if (resA.lanceBroken) 1 else 0,
                    lastStrike = resA,
                    crowdBonusUsed = it.crowdBonusUsed || resA.crowdBonusPoint,
                )
            }
            .updateRider(RiderSlot.B) {
                it.copy(
                    score = it.score + resB.pointsScored,
                    brokenLances = it.brokenLances + if (resB.lanceBroken) 1 else 0,
                    lastStrike = resB,
                    crowdBonusUsed = it.crowdBonusUsed || resB.crowdBonusPoint,
                )
            }
            .copy(
                diceRollToken = state.diceRollToken + 1,
                impactFlashToken = state.impactFlashToken + 1,
                splinterBurstToken = if (anyBroken) state.splinterBurstToken + 1 else state.splinterBurstToken,
                heavyShakeToken = if (anyHeavy) state.heavyShakeToken + 1 else state.heavyShakeToken,
                crowdHeat = min(100, state.crowdHeat + heatGain),
                royalFavorActiveA = false,
                heraldCallout = JoustHerald.strikeComment(resA, resB),
            )

        next = next
            .appendLog(formatStrikeLog(next.riderA.profile.name, resA, favorBonusA))
            .appendLog(formatStrikeLog(next.riderB.profile.name, resB, 0))

        val needsInjury = resA.pendingInjuryRoll || resB.pendingInjuryRoll
        return if (needsInjury) next else finalizeRun(next)
    }

    private fun computeStrike(
        attacker: RiderSlot,
        attState: RiderState,
        defState: RiderState,
        traitsEnabled: Boolean,
        royalFavorBonus: Int = 0,
    ): LanceStrikeResult {
        val whiteDie = dice.rollD6()
        val redDie = dice.rollD6()
        val posBonus = positionBonus(attState.position)
        val baseTacticBonus = if (attState.tacticAdvantage == TacticAdvantage.STRIKE_PLUS_ONE) 1 else 0
        val oakWardBonus = if (traitsEnabled &&
            attState.profile.trait == KnightTrait.MASTER_DEFENDER &&
            attState.tacticAdvantage == TacticAdvantage.SHIELD_DEFENSE
        ) 1 else 0
        val tacticBonus = baseTacticBonus + oakWardBonus

        val bruisePenalty = effectiveBruisesFor(attState, traitsEnabled)
        val modifiedTotal = whiteDie + posBonus + tacticBonus + royalFavorBonus - bruisePenalty

        val rawBlow = resolveBlowType(modifiedTotal)
        val shieldDowngraded = rawBlow == BlowType.HEAVY && defState.tacticAdvantage == TacticAdvantage.SHIELD_DEFENSE
        val finalBlow = if (shieldDowngraded) BlowType.LIGHT else rawBlow

        val lanceBroken = finalBlow != BlowType.GLANCING && redDie >= 4
        val crowdBonus = traitsEnabled &&
            attState.profile.trait == KnightTrait.CROWD_FAVORITE &&
            lanceBroken && !attState.crowdBonusUsed

        val points = finalBlow.basePoints + (if (lanceBroken) 1 else 0) + (if (crowdBonus) 1 else 0)

        return LanceStrikeResult(
            attacker = attacker,
            whiteDie = whiteDie,
            redDie = redDie,
            positionBonus = posBonus,
            tacticBonus = tacticBonus,
            bruisePenalty = bruisePenalty,
            modifiedTotal = modifiedTotal,
            rawBlow = rawBlow,
            shieldDowngraded = shieldDowngraded,
            finalBlow = finalBlow,
            lanceBroken = lanceBroken,
            pointsScored = points,
            pendingInjuryRoll = finalBlow == BlowType.HEAVY,
            crowdBonusPoint = crowdBonus,
        )
    }

    fun resolvePendingInjuries(state: JoustState): JoustState {
        var next = state.copy(diceRollToken = state.diceRollToken + 1)

        if (next.riderA.lastStrike?.pendingInjuryRoll == true) {
            val roll = dice.rollD6()
            val outcome = when {
                roll == 6 -> InjuryOutcome.UNHORSED
                roll >= 4 -> InjuryOutcome.BRUISED
                else -> InjuryOutcome.NONE
            }
            val updatedStrike = next.riderA.lastStrike!!.copy(
                injuryRoll = roll,
                injuryOutcome = outcome,
                pendingInjuryRoll = false,
            )
            next = next
                .updateRider(RiderSlot.A) {
                    it.copy(
                        lastStrike = updatedStrike,
                        bruisesInflicted = it.bruisesInflicted + if (outcome == InjuryOutcome.BRUISED) 1 else 0,
                    )
                }
                .updateRider(RiderSlot.B) {
                    it.copy(
                        bruises = it.bruises + if (outcome == InjuryOutcome.BRUISED) 1 else 0,
                        isUnhorsed = it.isUnhorsed || outcome == InjuryOutcome.UNHORSED,
                    )
                }
                .copy(
                    heavyShakeToken = if (outcome == InjuryOutcome.UNHORSED) next.heavyShakeToken + 1 else next.heavyShakeToken,
                )
                .appendLog(
                    "${next.riderA.profile.name} Heavy Impact roll ($roll): ${outcome.label}",
                    isHighlight = outcome != InjuryOutcome.NONE,
                )
        }

        if (next.riderB.lastStrike?.pendingInjuryRoll == true) {
            val roll = dice.rollD6()
            val outcome = when {
                roll == 6 -> InjuryOutcome.UNHORSED
                roll >= 4 -> InjuryOutcome.BRUISED
                else -> InjuryOutcome.NONE
            }
            val updatedStrike = next.riderB.lastStrike!!.copy(
                injuryRoll = roll,
                injuryOutcome = outcome,
                pendingInjuryRoll = false,
            )
            next = next
                .updateRider(RiderSlot.B) {
                    it.copy(
                        lastStrike = updatedStrike,
                        bruisesInflicted = it.bruisesInflicted + if (outcome == InjuryOutcome.BRUISED) 1 else 0,
                    )
                }
                .updateRider(RiderSlot.A) {
                    it.copy(
                        bruises = it.bruises + if (outcome == InjuryOutcome.BRUISED) 1 else 0,
                        isUnhorsed = it.isUnhorsed || outcome == InjuryOutcome.UNHORSED,
                    )
                }
                .copy(
                    heavyShakeToken = if (outcome == InjuryOutcome.UNHORSED) next.heavyShakeToken + 1 else next.heavyShakeToken,
                )
                .appendLog(
                    "${next.riderB.profile.name} Heavy Impact roll ($roll): ${outcome.label}",
                    isHighlight = outcome != InjuryOutcome.NONE,
                )
        }

        next = next.copy(heraldCallout = JoustHerald.strikeComment(next.riderA.lastStrike, next.riderB.lastStrike))
        return finalizeRun(next)
    }

    private fun finalizeRun(state: JoustState): JoustState {
        val record = RunRecord(
            runNumber = state.currentRun,
            tacticA = state.riderA.selectedTactic,
            tacticB = state.riderB.selectedTactic,
            advantageA = state.riderA.tacticAdvantage,
            advantageB = state.riderB.tacticAdvantage,
            posA = state.riderA.position,
            posB = state.riderB.position,
            strikeA = state.riderA.lastStrike,
            strikeB = state.riderB.lastStrike,
        )
        val withRecord = state.copy(runHistory = state.runHistory + record)

        val unhorsedA = withRecord.riderA.isUnhorsed
        val unhorsedB = withRecord.riderB.isUnhorsed
        if (unhorsedA || unhorsedB) {
            val res = evaluateFinalResult(withRecord)
            return withRecord.copy(
                phase = JoustPhase.RUN_SUMMARY,
                result = res,
                heraldCallout = JoustHerald.matchFinish(res),
            )
        }

        if (withRecord.currentRun >= withRecord.maxRuns) {
            // Sudden-Death tie-break run if enabled and scores & bruises are completely tied!
            val tiedCompletely = withRecord.riderA.score == withRecord.riderB.score &&
                withRecord.riderA.bruisesInflicted == withRecord.riderB.bruisesInflicted
            if (withRecord.houseRules.suddenDeathTieBreak && tiedCompletely && withRecord.currentRun < 6) {
                return withRecord.copy(
                    phase = JoustPhase.RUN_SUMMARY,
                    suddenDeathActive = true,
                    heraldCallout = "DEAD HEAT! Sudden-Death Run ordered by the Marshal!",
                ).appendLog("Tied! Sudden-Death Run triggered!", isHighlight = true)
            }
            val res = evaluateFinalResult(withRecord)
            return withRecord.copy(
                phase = JoustPhase.RUN_SUMMARY,
                result = res,
                heraldCallout = JoustHerald.matchFinish(res),
            )
        }

        return withRecord.copy(phase = JoustPhase.RUN_SUMMARY)
    }

    fun advanceFromRunSummary(state: JoustState): JoustState {
        if (state.result != null) {
            return state.copy(phase = JoustPhase.JOUST_OVER)
        }
        val nextRun = state.currentRun + 1
        return state
            .updateRider(RiderSlot.A) {
                it.copy(
                    position = 0, selectedTactic = null, tacticAdvantage = TacticAdvantage.NONE,
                    lastKick = null, lastCharge = null, lastStrike = null, chargeTraitUsedThisRun = false,
                )
            }
            .updateRider(RiderSlot.B) {
                it.copy(
                    position = 0, selectedTactic = null, tacticAdvantage = TacticAdvantage.NONE,
                    lastKick = null, lastCharge = null, lastStrike = null, chargeTraitUsedThisRun = false,
                )
            }
            .copy(
                currentRun = nextRun,
                phase = JoustPhase.SELECT_TACTIC_A,
                kickWinner = null,
                kickWasTie = false,
                activeChargeRider = null,
                failureOffender = null,
                lastChargeRoll = null,
                heraldCallout = if (state.suddenDeathActive) "SUDDEN DEATH! One decisive run settles honor!" else JoustHerald.joustStart(nextRun),
            )
            .appendLog(
                if (state.suddenDeathActive) "SUDDEN-DEATH Run $nextRun begins!"
                else "Run $nextRun begins! Riders to the line.",
                isHighlight = true,
            )
    }

    fun evaluateFinalResult(state: JoustState): JoustResult {
        val a = state.riderA
        val b = state.riderB
        val nameA = a.profile.name
        val nameB = b.profile.name

        if (a.isDisqualified) return JoustResult(RiderSlot.B, FinishReason.DISQUALIFIED, "$nameA was disqualified. $nameB wins the joust!")
        if (b.isDisqualified) return JoustResult(RiderSlot.A, FinishReason.DISQUALIFIED, "$nameB was disqualified. $nameA wins the joust!")
        if (a.isUnhorsed && b.isUnhorsed) return JoustResult(null, FinishReason.DOUBLE_UNHORSED, "Both knights unhorsed one another in a legendary clash! An honorable draw.")
        if (b.isUnhorsed) return JoustResult(RiderSlot.A, FinishReason.UNHORSED, "$nameA unhorsed $nameB! Victory by thunderous blow.")
        if (a.isUnhorsed) return JoustResult(RiderSlot.B, FinishReason.UNHORSED, "$nameB unhorsed $nameA! Victory by thunderous blow.")
        if (a.score > b.score) return JoustResult(RiderSlot.A, FinishReason.POINTS, "$nameA prevails ${a.score} to ${b.score}!")
        if (b.score > a.score) return JoustResult(RiderSlot.B, FinishReason.POINTS, "$nameB prevails ${b.score} to ${a.score}!")
        if (a.bruisesInflicted > b.bruisesInflicted) {
            return JoustResult(RiderSlot.A, FinishReason.TIE_BREAKER_BRUISES, "Tied ${a.score}–${b.score}! $nameA wins on bruises inflicted (${a.bruisesInflicted} vs ${b.bruisesInflicted}).")
        }
        if (b.bruisesInflicted > a.bruisesInflicted) {
            return JoustResult(RiderSlot.B, FinishReason.TIE_BREAKER_BRUISES, "Tied ${a.score}–${b.score}! $nameB wins on bruises inflicted (${b.bruisesInflicted} vs ${a.bruisesInflicted}).")
        }
        return JoustResult(null, FinishReason.HONORABLE_DRAW, "Both knights scored ${a.score} with equal bruises. They retire with honor intact!")
    }

    fun simulateBout(
        knightA: KnightProfile,
        knightB: KnightProfile,
        difficulty: AiDifficulty,
        maxRuns: Int = MAX_RUNS,
        houseRules: HouseRules = HouseRules(),
    ): JoustState {
        var state = newJoust(knightA, knightB, GameMode.TOURNAMENT, difficulty, maxRuns, houseRules)
        var guard = 0
        while (state.phase != JoustPhase.JOUST_OVER && guard < 180) {
            guard++
            state = when (state.phase) {
                JoustPhase.SELECT_TACTIC_A -> {
                    val tA = selectAiTactic(state.riderA, state.riderB, difficulty, state.runHistory, RiderSlot.A)
                    val tB = selectAiTactic(state.riderB, state.riderA, difficulty, state.runHistory, RiderSlot.B)
                    state.updateRider(RiderSlot.A) { it.copy(selectedTactic = tA) }
                        .updateRider(RiderSlot.B) { it.copy(selectedTactic = tB) }
                        .copy(phase = JoustPhase.THE_KICK)
                }
                JoustPhase.THE_KICK -> rollKick(state)
                JoustPhase.THE_CHARGE -> rollCharge(state)
                JoustPhase.FAILURE_TO_START -> restartAfterFailure(state)
                JoustPhase.REVEAL_TACTICS -> revealTactics(state)
                JoustPhase.TASTE_OF_THE_LANCE -> {
                    val rolled = rollTasteOfTheLance(state)
                    if (rolled.riderA.lastStrike?.pendingInjuryRoll == true || rolled.riderB.lastStrike?.pendingInjuryRoll == true) {
                        resolvePendingInjuries(rolled)
                    } else rolled
                }
                JoustPhase.RUN_SUMMARY -> advanceFromRunSummary(state)
                else -> break
            }
        }
        return state
    }

    private fun formatStrikeLog(name: String, res: LanceStrikeResult, favorBonus: Int = 0): String {
        val parts = mutableListOf("W:${res.whiteDie}")
        if (res.positionBonus > 0) parts += "+${res.positionBonus} pos"
        if (res.tacticBonus > 0) parts += "+${res.tacticBonus} tac"
        if (favorBonus > 0) parts += "+$favorBonus favor"
        if (res.bruisePenalty > 0) parts += "-${res.bruisePenalty} bruise"
        val shieldNote = if (res.shieldDowngraded) " [Shielded→Light]" else ""
        val brokenNote = if (res.lanceBroken) " + Broken Lance (+1)!" else ""
        val crowdNote = if (res.crowdBonusPoint) " + Crowd (+1)!" else ""
        return "$name strikes (${parts.joinToString(" ")}=${res.modifiedTotal}): ${res.finalBlow.label}$shieldNote$brokenNote$crowdNote → ${res.pointsScored} pts"
    }
}
