package com.example

import com.example.game.AiDifficulty
import com.example.game.BlowType
import com.example.game.DiceRoller
import com.example.game.FinishReason
import com.example.game.GameMode
import com.example.game.InjuryOutcome
import com.example.game.JoustEngine
import com.example.game.JoustPhase
import com.example.game.KnightHeraldry
import com.example.game.KnightProfile
import com.example.game.RiderSlot
import com.example.game.TacticAdvantage
import com.example.game.TacticCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class QueueDice(vararg values: Int) : DiceRoller {
    private val queue = ArrayDeque(values.toList())
    override fun rollD6(): Int = if (queue.isNotEmpty()) queue.removeFirst() else 3
}

class JoustEngineTest {
    private val knightA = KnightProfile("a", "Sir Aldric", KnightHeraldry.CRIMSON, true)
    private val knightB = KnightProfile("b", "Sir Roland", KnightHeraldry.SAPPHIRE, true)

    @Test
    fun tacticsTriangleMatchesPdfRules() {
        val (sA, sB) = JoustEngine.evaluateTactics(TacticCard.SHIELD, TacticCard.LUNGE)
        assertEquals(TacticAdvantage.SHIELD_DEFENSE, sA)
        assertEquals(TacticAdvantage.NONE, sB)

        val (cA, cB) = JoustEngine.evaluateTactics(TacticCard.COUNTER, TacticCard.SHIELD)
        assertEquals(TacticAdvantage.STRIKE_PLUS_ONE, cA)
        assertEquals(TacticAdvantage.NONE, cB)

        val (lA, lB) = JoustEngine.evaluateTactics(TacticCard.LUNGE, TacticCard.COUNTER)
        assertEquals(TacticAdvantage.STRIKE_PLUS_ONE, lA)
        assertEquals(TacticAdvantage.NONE, lB)

        val (tA, tB) = JoustEngine.evaluateTactics(TacticCard.LUNGE, TacticCard.LUNGE)
        assertEquals(TacticAdvantage.NONE, tA)
        assertEquals(TacticAdvantage.NONE, tB)
    }

    @Test
    fun kickTieBreakerDoesNotMoveRiders() {
        val engine = JoustEngine(QueueDice(4, 4, 5, 2))
        var state = engine.newJoust(knightA, knightB, GameMode.PASS_AND_PLAY, AiDifficulty.KNIGHT)
            .copy(phase = JoustPhase.THE_KICK)

        // First roll: tie 4 vs 4 -> each moves D3(4) = 2
        state = engine.rollKick(state)
        assertTrue(state.kickWasTie)
        assertEquals(2, state.riderA.position)
        assertEquals(2, state.riderB.position)
        assertEquals(JoustPhase.THE_KICK, state.phase)

        // Re-roll: 5 vs 2 -> Rider A wins initiative, NO movement added
        state = engine.rollKick(state)
        assertFalse(state.kickWasTie)
        assertEquals(RiderSlot.A, state.kickWinner)
        assertEquals(2, state.riderA.position)
        assertEquals(2, state.riderB.position)
        assertEquals(JoustPhase.THE_CHARGE, state.phase)
    }

    @Test
    fun chargeMinimumMovementIsAlwaysOne() {
        // 1 + 1 - 6 = -4 -> must move forward 1 space
        val engine = JoustEngine(QueueDice(1, 1, 6))
        var state = engine.newJoust(knightA, knightB, GameMode.PASS_AND_PLAY, AiDifficulty.KNIGHT)
            .copy(phase = JoustPhase.THE_CHARGE, activeChargeRider = RiderSlot.A)

        state = engine.rollCharge(state)
        assertEquals(1, state.riderA.position)
        assertEquals(-4, state.lastChargeRoll?.rawTotal)
        assertEquals(1, state.lastChargeRoll?.finalMove)
        assertEquals(RiderSlot.B, state.activeChargeRider)
    }

    @Test
    fun failureToStartTwiceDisqualifiesRider() {
        // Rider A sits at pos 20, Rider B at pos 2 (< 5 = Failure to Start)
        val engine = JoustEngine(QueueDice(6, 6, 1))
        var state = engine.newJoust(knightA, knightB, GameMode.PASS_AND_PLAY, AiDifficulty.KNIGHT)
            .updateRider(RiderSlot.A) { it.copy(position = 18) }
            .updateRider(RiderSlot.B) { it.copy(position = 2) }
            .copy(phase = JoustPhase.THE_CHARGE, activeChargeRider = RiderSlot.A)

        // First failure: contact at 22 + 2 = 24 -> A gets +1 pt, B has 1 failure
        state = engine.rollCharge(state)
        assertEquals(JoustPhase.FAILURE_TO_START, state.phase)
        assertEquals(RiderSlot.B, state.failureOffender)
        assertEquals(1, state.riderA.score)
        assertEquals(1, state.riderB.failuresToStart)

        state = engine.restartAfterFailure(state)
        state = state
            .updateRider(RiderSlot.A) { it.copy(position = 18) }
            .updateRider(RiderSlot.B) { it.copy(position = 4) } // still < 5!
            .copy(phase = JoustPhase.THE_CHARGE, activeChargeRider = RiderSlot.A)

        // Second failure: B is disqualified!
        state = engine.rollCharge(state)
        assertEquals(JoustPhase.JOUST_OVER, state.phase)
        assertEquals(RiderSlot.A, state.result?.winner)
        assertEquals(FinishReason.DISQUALIFIED, state.result?.reason)
    }

    @Test
    fun pdfExampleStrikeMatchesExactScoringAndShieldRule() {
        // From PDF page 4 (p.6): A chooses Lunge, B chooses Shield -> B gets Shield advantage.
        // A rolls W=4, R=6 -> Light (2) + Broken Lance (1) = 3 pts.
        // B rolls W=6, R=2 -> Heavy (3), no broken lance -> rolls injury 5 = Bruised!
        val engine = JoustEngine(QueueDice(4, 6, 6, 2, 5))
        var state = engine.newJoust(knightA, knightB, GameMode.PASS_AND_PLAY, AiDifficulty.KNIGHT)
            .updateRider(RiderSlot.A) { it.copy(position = 12, selectedTactic = TacticCard.LUNGE) }
            .updateRider(RiderSlot.B) { it.copy(position = 12, selectedTactic = TacticCard.SHIELD) }
            .copy(phase = JoustPhase.REVEAL_TACTICS)

        state = engine.revealTactics(state)
        assertEquals(TacticAdvantage.SHIELD_DEFENSE, state.riderB.tacticAdvantage)

        state = engine.rollTasteOfTheLance(state)
        assertEquals(BlowType.LIGHT, state.riderA.lastStrike?.finalBlow)
        assertTrue(state.riderA.lastStrike?.lanceBroken == true)
        assertEquals(3, state.riderA.score)

        assertEquals(BlowType.HEAVY, state.riderB.lastStrike?.finalBlow)
        assertFalse(state.riderB.lastStrike?.lanceBroken == true)
        assertEquals(3, state.riderB.score)
        assertTrue(state.riderB.lastStrike?.pendingInjuryRoll == true)

        state = engine.resolvePendingInjuries(state)
        assertEquals(InjuryOutcome.BRUISED, state.riderB.lastStrike?.injuryOutcome)
        assertEquals(1, state.riderA.bruises)
        assertEquals(1, state.riderB.bruisesInflicted)
    }

    @Test
    fun shieldDowngradesHeavyBlowToLightAndPreventsInjuryRoll() {
        // A has Shield Advantage, B rolls W=6, R=5 -> Raw Heavy downgraded to Light (2 pts) + Broken Lance (1) = 3 pts, NO injury roll
        val engine = JoustEngine(QueueDice(1, 6, 6, 5))
        var state = engine.newJoust(knightA, knightB, GameMode.PASS_AND_PLAY, AiDifficulty.KNIGHT)
            .updateRider(RiderSlot.A) { it.copy(position = 12, selectedTactic = TacticCard.SHIELD) }
            .updateRider(RiderSlot.B) { it.copy(position = 12, selectedTactic = TacticCard.LUNGE) }
            .copy(phase = JoustPhase.REVEAL_TACTICS)

        state = engine.revealTactics(state)
        state = engine.rollTasteOfTheLance(state)

        // A's glancing blow with red die 6 MUST NOT break lance!
        assertEquals(BlowType.GLANCING, state.riderA.lastStrike?.finalBlow)
        assertFalse(state.riderA.lastStrike?.lanceBroken == true)
        assertEquals(0, state.riderA.score)

        // B's heavy blow downgraded to light -> no pending injury roll, still breaks lance on red 5!
        assertEquals(BlowType.HEAVY, state.riderB.lastStrike?.rawBlow)
        assertTrue(state.riderB.lastStrike?.shieldDowngraded == true)
        assertEquals(BlowType.LIGHT, state.riderB.lastStrike?.finalBlow)
        assertTrue(state.riderB.lastStrike?.lanceBroken == true)
        assertEquals(3, state.riderB.score)
        assertFalse(state.riderB.lastStrike?.pendingInjuryRoll == true)
    }

    @Test
    fun unhorsingEndsJoustImmediately() {
        // A rolls W=5, R=4 (Heavy + broken = 4), B rolls W=1, R=1 (Glancing), injury roll = 6 (Unhorsed!)
        val engine = JoustEngine(QueueDice(5, 4, 1, 1, 6))
        var state = engine.newJoust(knightA, knightB, GameMode.PASS_AND_PLAY, AiDifficulty.KNIGHT)
            .updateRider(RiderSlot.A) { it.copy(position = 12, selectedTactic = TacticCard.COUNTER) }
            .updateRider(RiderSlot.B) { it.copy(position = 12, selectedTactic = TacticCard.COUNTER) }
            .copy(phase = JoustPhase.REVEAL_TACTICS)

        state = engine.revealTactics(state)
        state = engine.rollTasteOfTheLance(state)
        state = engine.resolvePendingInjuries(state)

        assertTrue(state.riderB.isUnhorsed)
        assertNotNull(state.result)
        assertEquals(FinishReason.UNHORSED, state.result?.reason)
        assertEquals(RiderSlot.A, state.result?.winner)
    }

    @Test
    fun positionBonusBoundariesMatchFieldDiagram() {
        assertEquals(0, JoustEngine.positionBonus(0))
        assertEquals(0, JoustEngine.positionBonus(12))
        assertEquals(1, JoustEngine.positionBonus(13))
        assertEquals(1, JoustEngine.positionBonus(15))
        assertEquals(2, JoustEngine.positionBonus(16))
        assertEquals(2, JoustEngine.positionBonus(18))
    }

    @Test
    fun fullSimulationCompletesCleanly() {
        val engine = JoustEngine()
        val result = engine.simulateBout(knightA, knightB, AiDifficulty.CHAMPION)
        assertEquals(JoustPhase.JOUST_OVER, result.phase)
        assertNotNull(result.result)
        assertTrue(result.runHistory.isNotEmpty())
        assertNull(result.riderA.lastStrike?.takeIf { it.pendingInjuryRoll })
    }

    @Test
    fun ironWillIgnoresFirstBruisePenalty() {
        val iron = knightA.copy(trait = com.example.game.KnightTrait.IRON_WILL)
        val rules = com.example.game.HouseRules(heroicTraitsEnabled = true)
        val engine = JoustEngine(QueueDice(3, 1, 1, 1))
        val state = engine.newJoust(iron, knightB, GameMode.PASS_AND_PLAY, AiDifficulty.KNIGHT, houseRules = rules)
            .updateRider(RiderSlot.A) { it.copy(position = 12, bruises = 1, selectedTactic = TacticCard.LUNGE) }
            .updateRider(RiderSlot.B) { it.copy(position = 12, selectedTactic = TacticCard.LUNGE) }
            .copy(phase = JoustPhase.REVEAL_TACTICS)

        val revealed = engine.revealTactics(state)
        val struck = engine.rollTasteOfTheLance(revealed)
        // Bruise ignored -> W=3 gives Light (2 pts) instead of Glancing (3-1=2)
        assertEquals(0, struck.riderA.lastStrike?.bruisePenalty)
        assertEquals(BlowType.LIGHT, struck.riderA.lastStrike?.finalBlow)
    }

    @Test
    fun heavyChargerAddsOneSpaceOncePerRun() {
        val charger = knightA.copy(trait = com.example.game.KnightTrait.HEAVY_CHARGER)
        val rules = com.example.game.HouseRules(heroicTraitsEnabled = true)
        val engine = JoustEngine(QueueDice(3, 2, 2, 3, 2, 2, 3, 2, 2))
        var state = engine.newJoust(charger, knightB, GameMode.PASS_AND_PLAY, AiDifficulty.KNIGHT, houseRules = rules)
            .copy(phase = JoustPhase.THE_CHARGE, activeChargeRider = RiderSlot.A)

        // First charge: (3+2)-2 = 3 + 1 trait = 4
        state = engine.rollCharge(state)
        assertTrue(state.lastChargeRoll?.traitBonusApplied == true)
        assertEquals(4, state.riderA.position)

        // Opponent moves 3
        state = engine.rollCharge(state)
        assertFalse(state.lastChargeRoll?.traitBonusApplied == true)

        // Second charge for A: trait already spent this run -> +3 only
        state = engine.rollCharge(state)
        assertFalse(state.lastChargeRoll?.traitBonusApplied == true)
        assertEquals(7, state.riderA.position)
    }

    @Test
    fun masterDefenderOakWardAddsStrikeBonusOnShieldWin() {
        val ward = knightA.copy(trait = com.example.game.KnightTrait.MASTER_DEFENDER)
        val rules = com.example.game.HouseRules(heroicTraitsEnabled = true)
        val engine = JoustEngine(QueueDice(2, 1, 1, 1))
        val state = engine.newJoust(ward, knightB, GameMode.PASS_AND_PLAY, AiDifficulty.KNIGHT, houseRules = rules)
            .updateRider(RiderSlot.A) { it.copy(position = 12, selectedTactic = TacticCard.SHIELD) }
            .updateRider(RiderSlot.B) { it.copy(position = 12, selectedTactic = TacticCard.LUNGE) }
            .copy(phase = JoustPhase.REVEAL_TACTICS)

        val revealed = engine.revealTactics(state)
        val struck = engine.rollTasteOfTheLance(revealed)
        // W=2 + 1 Oak Ward = 3 -> Light Blow (2 pts)
        assertEquals(1, struck.riderA.lastStrike?.tacticBonus)
        assertEquals(BlowType.LIGHT, struck.riderA.lastStrike?.finalBlow)
    }

    @Test
    fun crowdFavoriteGrantsOneExtraPointOnFirstBrokenLance() {
        val fav = knightA.copy(trait = com.example.game.KnightTrait.CROWD_FAVORITE)
        val rules = com.example.game.HouseRules(heroicTraitsEnabled = true)
        val engine = JoustEngine(QueueDice(4, 5, 1, 1))
        val state = engine.newJoust(fav, knightB, GameMode.PASS_AND_PLAY, AiDifficulty.KNIGHT, houseRules = rules)
            .updateRider(RiderSlot.A) { it.copy(position = 12, selectedTactic = TacticCard.LUNGE) }
            .updateRider(RiderSlot.B) { it.copy(position = 12, selectedTactic = TacticCard.LUNGE) }
            .copy(phase = JoustPhase.REVEAL_TACTICS)

        val struck = engine.rollTasteOfTheLance(engine.revealTactics(state))
        // Light (2) + Broken (1) + Crowd Favorite (1) = 4
        assertTrue(struck.riderA.lastStrike?.crowdBonusPoint == true)
        assertEquals(4, struck.riderA.score)
        assertTrue(struck.riderA.crowdBonusUsed)
    }

    @Test
    fun suddenDeathTriggersWhenCompletelyTiedAfterFinalRun() {
        val rules = com.example.game.HouseRules(suddenDeathTieBreak = true)
        val engine = JoustEngine(QueueDice(1, 1, 1, 1))
        val state = engine.newJoust(knightA, knightB, GameMode.PASS_AND_PLAY, AiDifficulty.KNIGHT, maxRuns = 3, houseRules = rules)
            .updateRider(RiderSlot.A) { it.copy(position = 12, score = 4, bruisesInflicted = 0, selectedTactic = TacticCard.LUNGE) }
            .updateRider(RiderSlot.B) { it.copy(position = 12, score = 4, bruisesInflicted = 0, selectedTactic = TacticCard.LUNGE) }
            .copy(currentRun = 3, phase = JoustPhase.REVEAL_TACTICS)

        val afterStrike = engine.rollTasteOfTheLance(engine.revealTactics(state))
        assertTrue(afterStrike.suddenDeathActive)
        assertNull(afterStrike.result)
        assertEquals(JoustPhase.RUN_SUMMARY, afterStrike.phase)

        val nextRun = engine.advanceFromRunSummary(afterStrike)
        assertEquals(4, nextRun.currentRun)
        assertEquals(JoustPhase.SELECT_TACTIC_A, nextRun.phase)
    }

    @Test
    fun strikeOddsMatchExactSixSidedProbabilities() {
        val odds = com.example.game.StrikeOdds.compute(
            positionBonus = 1,
            tacticBonus = 1,
            effectiveBruises = 0,
            opponentHasShield = false,
        )
        // With +2 mod: die 1->3 (Light), 2->4 (Light), 3..6->5..8 (Heavy)
        assertEquals(2, odds.netModifier)
        assertEquals(0, odds.glancingPct)
        assertEquals(33, odds.lightPct)
        assertEquals(67, odds.heavyPct)
        assertEquals("1+", odds.targetLight)
        assertEquals("3+", odds.targetHeavy)
    }

    @Test
    fun coatOfArmsEncodeDecodeRoundTrip() {
        val original = com.example.game.CoatOfArms(
            shape = com.example.game.ShieldShape.TOURNAMENT,
            primary = com.example.game.HeraldicTincture.PURPLE,
            secondary = com.example.game.HeraldicTincture.EMERALD,
            trim = com.example.game.TrimMetal.BRONZE,
            division = com.example.game.FieldDivision.SALTIRE,
            charge = com.example.game.HeraldicCharge.WINGS,
            finish = com.example.game.ShieldFinish.WEATHERED,
        )
        val encoded = original.encode()
        assertTrue(encoded.length <= 96)
        assertEquals(original, com.example.game.CoatOfArms.decode(encoded))
        assertEquals(
            com.example.game.CoatOfArms.defaultFor(KnightHeraldry.SAPPHIRE),
            com.example.game.CoatOfArms.decode("bad_data", KnightHeraldry.SAPPHIRE),
        )
    }
}
