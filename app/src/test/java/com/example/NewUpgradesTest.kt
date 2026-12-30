package com.example

import com.example.game.AiDifficulty
import com.example.game.ArenaTheme
import com.example.game.ClashEffect
import com.example.game.DailyChallengeGenerator
import com.example.game.DiceRoller
import com.example.game.DuelEmote
import com.example.game.FootWeapon
import com.example.game.GameMode
import com.example.game.JoustEngine
import com.example.game.KnightHeraldry
import com.example.game.KnightProfile
import com.example.game.PentathlonState
import com.example.game.RoyalCircuitCatalog
import com.example.game.TacticCard
import com.example.game.Unlockables
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class NewUpgradesTest {

    @Test
    fun royalCircuitCatalogHasSixEscalatingBosses() {
        val bosses = RoyalCircuitCatalog.bosses
        assertEquals(6, bosses.size)
        assertEquals(listOf(1, 2, 3, 4, 5, 6), bosses.map { it.order })
        assertNotNull(RoyalCircuitCatalog.byId("champion_godfrey"))
        assertEquals(ArenaTheme.IMPERIAL_PAVILION, RoyalCircuitCatalog.byId("champion_godfrey")?.arenaTheme)
    }

    @Test
    fun dailyChallengeIsDeterministicPerDate() {
        val sampleMillis = 1_798_651_200_000L
        val a = DailyChallengeGenerator.forToday(sampleMillis)
        val b = DailyChallengeGenerator.forToday(sampleMillis)
        assertEquals(a.dateKey, b.dateKey)
        assertEquals(a.title, b.title)
        assertEquals(a.rivalName, b.rivalName)
        assertEquals(a.arenaTheme, b.arenaTheme)
        assertEquals(a.twistDescription, b.twistDescription)
    }

    @Test
    fun unlockablesGateImperialPavilionAndClashTrails() {
        assertTrue(Unlockables.isArenaUnlocked(ArenaTheme.ROYAL_LISTS, 0, emptySet()))
        assertFalse(Unlockables.isArenaUnlocked(ArenaTheme.IMPERIAL_PAVILION, 0, emptySet()))
        assertTrue(Unlockables.isArenaUnlocked(ArenaTheme.IMPERIAL_PAVILION, 12, emptySet()))
        assertTrue(Unlockables.isArenaUnlocked(ArenaTheme.IMPERIAL_PAVILION, 0, setOf("champion_godfrey")))

        assertTrue(ClashEffect.CLASSIC_WOOD.isUnlocked(0, emptySet()))
        assertFalse(ClashEffect.FROST_SHARDS.isUnlocked(0, emptySet()))
        assertTrue(ClashEffect.FROST_SHARDS.isUnlocked(0, setOf("baroness_isolde")))
        assertFalse(ClashEffect.ROYAL_FLAME.isUnlocked(0, emptySet()))
        assertTrue(ClashEffect.ROYAL_FLAME.isUnlocked(0, setOf("black_boar")))
    }

    @Test
    fun pentathlonAggregatesScoresAndCompletion() {
        val partial = PentathlonState(
            active = true,
            archeryPlayerPts = 14,
            archeryRivalPts = 11,
            joustPlayerPts = 10,
            joustRivalPts = 8,
        )
        assertEquals(24, partial.playerTotal)
        assertEquals(19, partial.rivalTotal)
        assertEquals(2, partial.completedCount)
        assertFalse(partial.allFinished)

        val done = partial.copy(footPlayerPts = 9, footRivalPts = 5)
        assertEquals(33, done.playerTotal)
        assertEquals(24, done.rivalTotal)
        assertTrue(done.allFinished)
    }

    @Test
    fun royalFavorRequiresHeatAndAddsStrikeBonusOnce() {
        val seq = ArrayDeque(listOf(6, 5, 1, 2, 2, 1))
        val engine = JoustEngine(dice = DiceRoller { if (seq.isNotEmpty()) seq.removeFirst() else 3 })
        val pA = KnightProfile("a", "Sir A", KnightHeraldry.CRIMSON, true)
        val pB = KnightProfile("b", "Sir B", KnightHeraldry.SAPPHIRE, false)
        var st = engine.newJoust(pA, pB, GameMode.VS_AI, AiDifficulty.SQUIRE)

        // Cannot claim at default 20 heat
        assertFalse(engine.claimRoyalFavor(st).royalFavorActiveA)

        // Boost heat to threshold and claim
        st = st.copy(crowdHeat = 65)
        st = engine.claimRoyalFavor(st)
        assertTrue(st.royalFavorActiveA)
        assertTrue(st.royalFavorUsedA)

        // Roll clash — consumes royalFavorActiveA and grants +1 strike total
        st = st.updateRider(com.example.game.RiderSlot.A) {
            it.copy(position = 10, selectedTactic = TacticCard.LUNGE)
        }.updateRider(com.example.game.RiderSlot.B) {
            it.copy(position = 14, selectedTactic = TacticCard.LUNGE)
        }
        val after = engine.rollTasteOfTheLance(st)
        assertFalse(after.royalFavorActiveA)
        // First die was 6, +0 pos, +0 tac, +1 royal favor = 7
        assertEquals(7, after.riderA.lastStrike?.modifiedTotal)
    }

    @Test
    fun footWeaponAndDuelEmoteRoundTrip() {
        assertEquals(FootWeapon.MACE, FootWeapon.fromId("mace"))
        assertEquals(FootWeapon.HALBERD, FootWeapon.fromId("halberd"))
        assertEquals(FootWeapon.LONGSWORD, FootWeapon.fromId("unknown"))
        assertEquals(DuelEmote.WELL_STRUCK, DuelEmote.fromId("WELL_STRUCK"))
        assertEquals(DuelEmote.REMATCH, DuelEmote.fromId("REMATCH"))
        assertEquals(null, DuelEmote.fromId(""))
    }
}
