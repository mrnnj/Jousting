package com.example.game

import kotlin.random.Random

/**
 * Dynamic medieval Herald announcer generating punchy, rotating play-by-play lines.
 */
object JoustHerald {
    private val rng = Random.Default

    private val startLines = listOf(
        "Sound the trumpets! Let the tilt shake the earth!",
        "Hush falls over the stands—couched lances at the ready!",
        "By royal decree, the Lists are open! Cry a joust!",
        "Pennants snap in the wind as two champions glare across the oak!",
    )

    private val kickTieLines = listOf(
        "Hooves strike in unison—a dead heat! Kick again!",
        "Neck and neck from the line! Roll once more for initiative!",
        "The horses rear together—no edge earned yet!",
    )

    private val fastChargeLines = listOf(
        "Thunderous galloping! Dust plumes rise behind the saddle!",
        "Like a bolt from a crossbow down the tilt!",
        "Spurs bite deep—a blistering surge!",
    )

    private val slowChargeLines = listOf(
        "A hesitant step along the rail—steady the reins!",
        "The crowd murmurs as the warhorse snorts and sidesteps.",
    )

    private val failLines = listOf(
        "Shame! A hesitation before the X draws jeers from the pavilion!",
        "The marshal raises the crimson flag—Failure to Start!",
        "Short of the mark! The opponent claims a point of honor!",
    )

    private val shieldBlockLines = listOf(
        "CLANG! Painted wood skids harmlessly off braced steel!",
        "A masterful ward—a crushing blow turned aside into a light tap!",
        "The heater shield holds firm in a shower of sparks!",
    )

    private val brokenLanceLines = listOf(
        "CRACK! Ash splinters rain across the lists!",
        "A splintered lance! The gallery erupts!",
        "By the Saints—broken clean to the vamplate!",
    )

    private val unhorseLines = listOf(
        "OUT OF THE SADDLE! A roar shakes the royal pavilion!",
        "DOWN HE GOES in a cloud of turf and clattering plate!",
        "An unforgettable unhorsing! Scribes will sing of this run!",
    )

    private val bruisedLines = listOf(
        "Oof! A rib-rattling impact that leaves a heavy bruise!",
        "A grim bell-ringer! That knight will feel the sting next kick!",
    )

    private val victoryLines = listOf(
        "Throw your favors! The champion salutes the royal box!",
        "Long live the victor of the lists!",
    )

    private val drawLines = listOf(
        "Equal valor, equal steel—both knights retire with honor unblemished!",
        "The heralds declare a dead heat; applause rings for both banners!",
    )

    fun joustStart(runNumber: Int): String =
        if (runNumber == 1) startLines.random(rng)
        else "Run $runNumber awaits! Reset your lances and watch the breeze!"

    fun kickTie(): String = kickTieLines.random(rng)

    fun chargeComment(actualMoved: Int): String = when {
        actualMoved >= 7 -> fastChargeLines.random(rng)
        actualMoved <= 1 -> slowChargeLines.random(rng)
        else -> ""
    }

    fun failureToStart(): String = failLines.random(rng)

    fun strikeComment(
        strikeA: LanceStrikeResult?,
        strikeB: LanceStrikeResult?,
    ): String {
        val list = listOfNotNull(strikeA, strikeB)
        return when {
            list.any { it.injuryOutcome == InjuryOutcome.UNHORSED } -> unhorseLines.random(rng)
            list.any { it.shieldDowngraded } -> shieldBlockLines.random(rng)
            list.any { it.injuryOutcome == InjuryOutcome.BRUISED } -> bruisedLines.random(rng)
            list.any { it.lanceBroken } -> brokenLanceLines.random(rng)
            else -> "Steel meets timber at the heart of the tilt!"
        }
    }

    fun matchFinish(result: JoustResult?): String = when (result?.reason) {
        FinishReason.UNHORSED -> unhorseLines.random(rng)
        FinishReason.HONORABLE_DRAW, FinishReason.DOUBLE_UNHORSED -> drawLines.random(rng)
        else -> victoryLines.random(rng)
    }
}
