package com.example.game

/**
 * Grand Tourney Weekend (Pentathlon Mode) combining Archery, Jousting, and Foot Combat
 * into one unified multi-event festival with an overall Champion of the Realm podium.
 */
enum class PentathlonEvent(val label: String, val stepNumber: Int) {
    ARCHERY("Archery Butts", 1),
    JOUST("The Royal Lists", 2),
    FOOT_COMBAT("Barrier Melee", 3),
}

data class PentathlonState(
    val active: Boolean = false,
    val playerName: String = "Sir Aldric",
    val rivalName: String = "Sir Gareth",
    val archeryPlayerPts: Int? = null,
    val archeryRivalPts: Int? = null,
    val joustPlayerPts: Int? = null,
    val joustRivalPts: Int? = null,
    val footPlayerPts: Int? = null,
    val footRivalPts: Int? = null,
) {
    val playerTotal: Int get() = (archeryPlayerPts ?: 0) + (joustPlayerPts ?: 0) + (footPlayerPts ?: 0)
    val rivalTotal: Int get() = (archeryRivalPts ?: 0) + (joustRivalPts ?: 0) + (footRivalPts ?: 0)
    val completedCount: Int
        get() = (if (archeryPlayerPts != null) 1 else 0) +
            (if (joustPlayerPts != null) 1 else 0) +
            (if (footPlayerPts != null) 1 else 0)
    val allFinished: Boolean get() = completedCount == 3
}
