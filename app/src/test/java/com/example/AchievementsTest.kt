package com.example

import com.example.game.AchievementCatalog
import com.example.game.AchievementSnapshot
import com.example.game.CloudUserProfile
import com.example.game.LocalAchievementStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AchievementsTest {

    @Test
    fun catalogHasUniqueIdsAndTwentyBadges() {
        val ids = AchievementCatalog.all.map { it.id }
        assertEquals(20, ids.size)
        assertEquals(20, ids.toSet().size)
    }

    @Test
    fun evaluatesUnlocksAndPentathleteCorrectly() {
        val snap = AchievementSnapshot(
            wins = 1,
            brokenLances = 3,
            unhorsings = 1,
            bestStreak = 3,
            cleanSweeps = 1,
            archeryWins = 1,
            footCombatWins = 1,
            goldAims = 1,
            rosterCount = 1,
            arenasPlayedCount = 5,
        )
        val evaluated = AchievementCatalog.evaluate(snap, emptySet())
        val unlockedIds = evaluated.filter { it.unlocked }.map { it.badge.id }.toSet()

        assertTrue("first_blood" in unlockedIds)
        assertTrue("splinter_bearer" in unlockedIds)
        assertTrue("saddle_breaker" in unlockedIds)
        assertTrue("unbeaten_streak" in unlockedIds)
        assertTrue("clean_sweep" in unlockedIds)
        assertTrue("royal_archer" in unlockedIds)
        assertTrue("pit_champion" in unlockedIds)
        assertTrue("golden_aim" in unlockedIds)
        assertTrue("royal_pentathlete" in unlockedIds)
        assertTrue("heraldic_artisan" in unlockedIds)
        assertTrue("world_traveler" in unlockedIds)
        assertFalse("grand_champion" in unlockedIds)
        assertFalse("invincible" in unlockedIds)

        val points = AchievementCatalog.honorPoints(evaluated)
        assertTrue(points >= 300)
    }

    @Test
    fun newlyUnlockedExcludesAlreadyPersistedBadges() {
        val snap = AchievementSnapshot(wins = 5, brokenLances = 3)
        val fresh = AchievementCatalog.newlyUnlocked(snap, setOf("first_blood"))
        val freshIds = fresh.map { it.id }.toSet()
        assertFalse("first_blood" in freshIds)
        assertTrue("lists_veteran" in freshIds)
        assertTrue("splinter_bearer" in freshIds)
    }

    @Test
    fun buildSnapshotTakesMaxOfLocalAndCloudStats() {
        val local = LocalAchievementStats(localWins = 2, localBrokenLances = 10, localBestStreak = 4)
        val cloud = CloudUserProfile(wins = 7L, brokenLances = 4L, bestStreak = 2L, unhorsings = 3L, lungeCount = 10L, shieldCount = 6L)
        val snap = AchievementCatalog.buildSnapshot(
            local = local,
            cloud = cloud,
            archeryWins = 2,
            footCombatWins = 1,
            rosterCount = 3,
        )
        assertEquals(7, snap.wins)
        assertEquals(10, snap.brokenLances)
        assertEquals(4, snap.bestStreak)
        assertEquals(3, snap.unhorsings)
        assertEquals(16, snap.totalTacticRuns)
    }

    @Test
    fun localStatsSetEncodeDecodeRoundTrips() {
        val original = setOf("royal_lists", "winter_frost", "sunset_keep")
        val encoded = LocalAchievementStats.encodeSet(original)
        val decoded = LocalAchievementStats.decodeSet(encoded)
        assertEquals(original, decoded)
    }
}
