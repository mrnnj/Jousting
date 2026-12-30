package com.example

import com.example.game.AiDifficulty
import com.example.game.ArmoryCatalog
import com.example.game.DiceRoller
import com.example.game.FinishReason
import com.example.game.GameMode
import com.example.game.HelmPlume
import com.example.game.HorseCoat
import com.example.game.JoustEngine
import com.example.game.JoustPhase
import com.example.game.JoustResult
import com.example.game.KnightGenerator
import com.example.game.KnightHeraldry
import com.example.game.KnightProfile
import com.example.game.LanceStyle
import com.example.game.RiderSlot
import com.example.game.TournamentOath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ArmoryAndOathTest {

    private val riderA = KnightProfile("a", "Sir Test", KnightHeraldry.CRIMSON, true)
    private val riderB = KnightProfile("b", "Sir Rival", KnightHeraldry.SAPPHIRE, false)

    @Test
    fun armoryFreeItemsAreAlwaysUnlockedAndPaidRequireOwnership() {
        assertTrue(ArmoryCatalog.isUnlocked(HorseCoat.BAY.id, HorseCoat.BAY.cost, emptySet()))
        assertTrue(ArmoryCatalog.isUnlocked(LanceStyle.ASH.id, LanceStyle.ASH.cost, emptySet()))
        assertTrue(ArmoryCatalog.isUnlocked(HelmPlume.TRIM.id, HelmPlume.TRIM.cost, emptySet()))

        assertFalse(ArmoryCatalog.isUnlocked(HorseCoat.WHITE.id, HorseCoat.WHITE.cost, emptySet()))
        assertTrue(ArmoryCatalog.isUnlocked(HorseCoat.WHITE.id, HorseCoat.WHITE.cost, setOf(HorseCoat.WHITE.id)))
    }

    @Test
    fun florinRewardsCombineVictoryUnhorsingTournamentDailyBossAndOath() {
        val reward = ArmoryCatalog.joustFlorinReward(
            outcome = "WIN",
            brokenLances = 2,
            wasUnhorsing = true,
            wonTournament = true,
            isDailyChallenge = true,
            circuitBossDefeatedNow = true,
            oathFulfilledBonus = 40,
        )
        // 30 (win) + 16 (2 broken) + 25 (unhorse) + 75 (tourney) + 40 (daily) + 50 (boss) + 40 (oath)
        assertEquals(276, reward)
    }

    @Test
    fun oathEvaluatesFulfillmentProperly() {
        val engine = JoustEngine(DiceRoller { 6 })
        val base = engine.newJoust(riderA, riderB, GameMode.VS_AI, AiDifficulty.KNIGHT)

        assertFalse(TournamentOath.BROKEN_ASH.isFulfilled(base))
        assertTrue(TournamentOath.BROKEN_ASH.isFulfilled(base.updateRider(RiderSlot.A) { it.copy(brokenLances = 1) }))

        assertFalse(TournamentOath.BOLD_CHARGE.isFulfilled(base.copy(kicksWonA = 1)))
        assertTrue(TournamentOath.BOLD_CHARGE.isFulfilled(base.copy(kicksWonA = 2)))

        assertFalse(TournamentOath.CROWD_FAVOR.isFulfilled(base))
        assertTrue(TournamentOath.CROWD_FAVOR.isFulfilled(base.copy(royalFavorUsedA = true)))

        val cleanWin = base.copy(
            phase = JoustPhase.JOUST_OVER,
            result = JoustResult(RiderSlot.A, FinishReason.POINTS, "Won cleanly"),
        )
        assertTrue(TournamentOath.IRON_SEAT.isFulfilled(cleanWin))
        assertFalse(TournamentOath.IRON_SEAT.isFulfilled(cleanWin.updateRider(RiderSlot.A) { it.copy(bruises = 1) }))
    }

    @Test
    fun kickRollIncrementsKicksWonAWhenRiderAWinsInitiative() {
        val rolls = ArrayDeque(listOf(6, 2))
        val engine = JoustEngine(DiceRoller { rolls.removeFirst() })
        val start = engine.newJoust(riderA, riderB, GameMode.VS_AI, AiDifficulty.KNIGHT)
            .copy(phase = JoustPhase.THE_KICK)
        val after = engine.rollKick(start)
        assertEquals(RiderSlot.A, after.kickWinner)
        assertEquals(1, after.kicksWonA)
    }

    @Test
    fun knightGeneratorCreatesDistinctValidPersona() {
        val rng = Random(42)
        val k = KnightGenerator.generate(rng)
        assertTrue(k.name.isNotBlank() && k.name.length <= 24)
        assertTrue(k.motto.isNotBlank())
        assertNotEquals(k.coatOfArms.primary, k.coatOfArms.secondary)
    }
}
