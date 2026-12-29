package com.example.game

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.JoustCloudRepository
import com.example.data.JoustPreferences
import com.example.data.UserPrefs
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class AppScreen {
    HOME,
    JOUST,
    RESULT,
    TOURNAMENT,
    RULES,
    CHRONICLE,
    ONLINE_DUELS,
    MINI_EVENTS,
}

data class ArcheryState(
    val arrowIndex: Int = 0, // 0..2
    val totalArrows: Int = 3,
    val windMod: Int = 0, // -1, 0, +1
    val playerShots: List<Int> = emptyList(),
    val aiShots: List<Int> = emptyList(),
    val lastShotNote: String = "Draw your bow! Wind is calm.",
    val finished: Boolean = false,
) {
    val playerTotal: Int get() = playerShots.sum()
    val aiTotal: Int get() = aiShots.sum()
}

data class FootCombatState(
    val round: Int = 1,
    val maxRounds: Int = 3,
    val playerHp: Int = 3,
    val aiHp: Int = 3,
    val lastPlayerMove: FootMove? = null,
    val lastAiMove: FootMove? = null,
    val lastNote: String = "Steel ready! Choose Slash, Parry, or Feint.",
    val finished: Boolean = false,
)

class JoustViewModel(
    private val app: Application,
    private val prefsRepo: JoustPreferences,
    private val cloudRepo: JoustCloudRepository,
    val soundEngine: JoustSoundEngine = JoustSoundEngine(),
) : ViewModel() {

    private val engine = JoustEngine()
    private val currentUid: String get() = Firebase.auth.currentUser?.uid.orEmpty()

    private fun <T> Flow<T>.safeCloudFlow(fallback: T): Flow<T> = catch { error ->
        if (error is CancellationException) throw error
        _cloudMessage.value = error.localizedMessage ?: "Cloud sync unavailable right now."
        emit(fallback)
    }

    val prefs: StateFlow<UserPrefs> = prefsRepo.prefsFlow
        .onEach { soundEngine.enabled = it.soundEnabled }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPrefs(),
        )

    private val _screen = MutableStateFlow(AppScreen.HOME)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _joustState = MutableStateFlow<JoustState?>(null)
    val joustState: StateFlow<JoustState?> = _joustState.asStateFlow()

    private val _tournament = MutableStateFlow<TournamentState?>(null)
    val tournament: StateFlow<TournamentState?> = _tournament.asStateFlow()

    private val _cloudMessage = MutableStateFlow<String?>(null)
    val cloudMessage: StateFlow<String?> = _cloudMessage.asStateFlow()

    private val _activeDuelId = MutableStateFlow<String?>(null)
    val activeDuelId: StateFlow<String?> = _activeDuelId.asStateFlow()

    private val _duelBusy = MutableStateFlow(false)
    val duelBusy: StateFlow<Boolean> = _duelBusy.asStateFlow()

    private val _archeryState = MutableStateFlow(ArcheryState(windMod = Random.nextInt(-1, 2)))
    val archeryState: StateFlow<ArcheryState> = _archeryState.asStateFlow()

    private val _footCombatState = MutableStateFlow(FootCombatState())
    val footCombatState: StateFlow<FootCombatState> = _footCombatState.asStateFlow()

    private val _activeMiniEvent = MutableStateFlow(MiniEventType.ARCHERY)
    val activeMiniEvent: StateFlow<MiniEventType> = _activeMiniEvent.asStateFlow()

    val cloudProfile: StateFlow<CloudUserProfile?> = cloudRepo.observeProfile()
        .safeCloudFlow(null)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val recentMatches: StateFlow<List<MatchRecord>> = cloudRepo.observeRecentMatches()
        .safeCloudFlow(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val leaderboard: StateFlow<List<LeaderboardEntry>> = cloudRepo.observeLeaderboard()
        .safeCloudFlow(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val openDuels: StateFlow<List<OnlineDuel>> = cloudRepo.observeOpenDuels()
        .safeCloudFlow(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val myDuels: StateFlow<List<OnlineDuel>> = cloudRepo.observeMyDuels()
        .safeCloudFlow(emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeDuel: StateFlow<OnlineDuel?> = _activeDuelId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(null)
            else cloudRepo.observeDuel(id).safeCloudFlow(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private var activeTournamentCoords: Pair<Int, Int>? = null
    private var autoChargeJob: Job? = null
    private var recordedJoustKey: String? = null

    init {
        viewModelScope.launch {
            delay(250)
            cloudRepo.ensureProfileExists(prefs.value)
        }
    }

    fun clearCloudMessage() {
        _cloudMessage.value = null
    }

    fun navigateTo(target: AppScreen) {
        if (target != AppScreen.JOUST) autoChargeJob?.cancel()
        _screen.value = target
    }

    fun navigateBack() {
        when (_screen.value) {
            AppScreen.HOME -> Unit
            AppScreen.JOUST -> {
                autoChargeJob?.cancel()
                val st = _joustState.value
                _screen.value = if (st?.isTournamentMatch == true) AppScreen.TOURNAMENT else AppScreen.HOME
            }
            AppScreen.RESULT -> {
                val st = _joustState.value
                _screen.value = if (st?.isTournamentMatch == true) AppScreen.TOURNAMENT else AppScreen.HOME
            }
            AppScreen.TOURNAMENT,
            AppScreen.RULES,
            AppScreen.CHRONICLE,
            AppScreen.ONLINE_DUELS,
            AppScreen.MINI_EVENTS -> _screen.value = AppScreen.HOME
        }
    }

    // --- Preferences & Customization ---

    fun savePlayerKnight(
        name: String,
        heraldry: KnightHeraldry,
        pattern: ShieldPattern,
        motto: String,
        trait: KnightTrait,
    ) {
        viewModelScope.launch {
            prefsRepo.savePlayerKnight(name, heraldry, pattern, motto, trait)
            cloudRepo.saveKnightCustomization(name, heraldry, pattern, motto, trait)
                .onFailure { _cloudMessage.value = it.localizedMessage }
        }
    }

    fun saveOpponentKnight(name: String, heraldry: KnightHeraldry) {
        viewModelScope.launch { prefsRepo.saveOpponentKnight(name, heraldry) }
    }

    fun setDifficulty(difficulty: AiDifficulty) {
        viewModelScope.launch { prefsRepo.saveDifficulty(difficulty) }
    }

    fun toggleHaptics() {
        viewModelScope.launch { prefsRepo.toggleHaptics(!prefs.value.hapticsEnabled) }
    }

    fun toggleSound() {
        val next = !prefs.value.soundEnabled
        soundEngine.enabled = next
        viewModelScope.launch { prefsRepo.toggleSound(next) }
        if (next) soundEngine.playCardSnap()
    }

    fun toggleVerticalField() {
        viewModelScope.launch { prefsRepo.toggleVerticalField(!prefs.value.verticalFieldMode) }
    }

    fun cycleChargePace() {
        val entries = ChargePace.entries
        val next = entries[(entries.indexOf(prefs.value.chargePace) + 1) % entries.size]
        viewModelScope.launch { prefsRepo.saveChargePace(next) }
        soundEngine.playCardSnap()
    }

    fun setHouseRules(rules: HouseRules) {
        viewModelScope.launch { prefsRepo.saveHouseRules(rules) }
    }

    fun toggleDarkTheme(currentDark: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkThemeOverride(!currentDark) }
    }

    fun saveTournamentSetup(size: Int, humanCount: Int) {
        viewModelScope.launch { prefsRepo.saveTournamentSetup(size, humanCount) }
    }

    // --- Joust Launch ---

    fun startQuickJoustVsAi() {
        val p = prefs.value
        val rivalHeraldry = if (p.opponentHeraldry == p.playerHeraldry) {
            KnightHeraldry.entries.first { it != p.playerHeraldry }
        } else p.opponentHeraldry
        val rivalName = if (p.opponentHeraldry == p.playerHeraldry) rivalHeraldry.defaultName else p.opponentName

        val riderA = KnightProfile(
            id = "player_a",
            name = p.playerName,
            heraldry = p.playerHeraldry,
            isHuman = true,
            pattern = p.playerPattern,
            motto = p.playerMotto,
            trait = p.playerTrait,
        )
        val riderB = KnightProfile(
            id = "ai_b",
            name = rivalName,
            heraldry = rivalHeraldry,
            isHuman = false,
            pattern = ShieldPattern.QUARTERED,
            trait = randomAiTrait(p.houseRules.heroicTraitsEnabled),
        )
        activeTournamentCoords = null
        recordedJoustKey = null
        _joustState.value = engine.newJoust(
            riderA = riderA,
            riderB = riderB,
            mode = GameMode.VS_AI,
            difficulty = p.difficulty,
            maxRuns = JoustEngine.MAX_RUNS,
            houseRules = p.houseRules,
        )
        soundEngine.playFanfare()
        _screen.value = AppScreen.JOUST
    }

    fun startPassAndPlay() {
        val p = prefs.value
        val rivalHeraldry = if (p.opponentHeraldry == p.playerHeraldry) {
            KnightHeraldry.entries.first { it != p.playerHeraldry }
        } else p.opponentHeraldry
        val rivalName = if (p.opponentHeraldry == p.playerHeraldry) rivalHeraldry.defaultName else p.opponentName

        val riderA = KnightProfile(
            id = "p1",
            name = p.playerName,
            heraldry = p.playerHeraldry,
            isHuman = true,
            pattern = p.playerPattern,
            motto = p.playerMotto,
            trait = p.playerTrait,
        )
        val riderB = KnightProfile(
            id = "p2",
            name = rivalName,
            heraldry = rivalHeraldry,
            isHuman = true,
            pattern = ShieldPattern.CHEVRON,
            trait = if (p.houseRules.heroicTraitsEnabled) KnightTrait.IRON_WILL else KnightTrait.NONE,
        )
        activeTournamentCoords = null
        recordedJoustKey = null
        _joustState.value = engine.newJoust(
            riderA = riderA,
            riderB = riderB,
            mode = GameMode.PASS_AND_PLAY,
            difficulty = p.difficulty,
            maxRuns = JoustEngine.MAX_RUNS,
            houseRules = p.houseRules,
        )
        soundEngine.playFanfare()
        _screen.value = AppScreen.JOUST
    }

    fun rematch() {
        val current = _joustState.value ?: return
        if (current.isTournamentMatch) {
            _screen.value = AppScreen.TOURNAMENT
            return
        }
        recordedJoustKey = null
        _joustState.value = engine.newJoust(
            riderA = current.riderA.profile,
            riderB = current.riderB.profile,
            mode = current.mode,
            difficulty = current.difficulty,
            maxRuns = current.maxRuns,
            houseRules = current.houseRules,
        )
        soundEngine.playFanfare()
        _screen.value = AppScreen.JOUST
    }

    // --- Joust Gameplay Actions ---

    fun selectTactic(slot: RiderSlot, tactic: TacticCard) {
        val st = _joustState.value ?: return
        if (slot == RiderSlot.A && st.phase != JoustPhase.SELECT_TACTIC_A) return
        if (slot == RiderSlot.B && st.phase != JoustPhase.SELECT_TACTIC_B) return
        soundEngine.playCardSnap()
        vibrateLight()
        _joustState.value = engine.chooseTactic(st, slot, tactic)
    }

    fun confirmHandoffToB() {
        val st = _joustState.value ?: return
        if (st.phase != JoustPhase.HANDOFF_TO_B) return
        soundEngine.playCardSnap()
        _joustState.value = st.copy(phase = JoustPhase.SELECT_TACTIC_B)
    }

    fun rollKick() {
        val st = _joustState.value ?: return
        if (st.phase != JoustPhase.THE_KICK) return
        soundEngine.playDiceRoll()
        vibrateLight()
        val updated = engine.rollKick(st)
        _joustState.value = updated
        if (updated.phase == JoustPhase.THE_CHARGE) {
            maybeAutoCharge()
        }
    }

    fun rollCharge() {
        val st = _joustState.value ?: return
        if (st.phase != JoustPhase.THE_CHARGE) return
        autoChargeJob?.cancel()
        soundEngine.playHoofbeat()
        vibrateLight()
        val updated = engine.rollCharge(st)
        _joustState.value = updated
        if (updated.phase == JoustPhase.FAILURE_TO_START) {
            soundEngine.playCrowdGasp()
            vibrateHeavy()
        } else if (updated.phase == JoustPhase.REVEAL_TACTICS) {
            soundEngine.playCrowdCheer()
            vibrateMedium()
        } else if (updated.phase == JoustPhase.JOUST_OVER) {
            soundEngine.playCrowdGasp()
            vibrateHeavy()
            handleJoustFinished(updated)
        } else if (updated.phase == JoustPhase.THE_CHARGE) {
            maybeAutoCharge()
        }
    }

    private fun maybeAutoCharge() {
        autoChargeJob?.cancel()
        val pace = prefs.value.chargePace
        if (pace == ChargePace.MANUAL) return
        val st = _joustState.value ?: return
        if (st.phase != JoustPhase.THE_CHARGE) return
        val activeSlot = st.activeChargeRider ?: return
        val isAiTurn = !st.rider(activeSlot).profile.isHuman
        val shouldAuto = isAiTurn || pace == ChargePace.AUTO_FAST
        if (!shouldAuto) return

        autoChargeJob = viewModelScope.launch {
            delay(pace.delayMs)
            val current = _joustState.value
            if (current != null && current.phase == JoustPhase.THE_CHARGE) {
                rollCharge()
            }
        }
    }

    fun restartAfterFailure() {
        val st = _joustState.value ?: return
        if (st.phase != JoustPhase.FAILURE_TO_START) return
        soundEngine.playFanfare()
        _joustState.value = engine.restartAfterFailure(st)
    }

    fun revealTactics() {
        val st = _joustState.value ?: return
        if (st.phase != JoustPhase.REVEAL_TACTICS) return
        soundEngine.playCardSnap()
        vibrateMedium()
        _joustState.value = engine.revealTactics(st)
    }

    fun rollTasteOfTheLance() {
        val st = _joustState.value ?: return
        if (st.phase != JoustPhase.TASTE_OF_THE_LANCE) return
        val needsInjuryBefore = st.riderA.lastStrike?.pendingInjuryRoll == true || st.riderB.lastStrike?.pendingInjuryRoll == true
        if (needsInjuryBefore) {
            resolveInjuries()
            return
        }
        val updated = engine.rollTasteOfTheLance(st)
        _joustState.value = updated

        val a = updated.riderA.lastStrike
        val b = updated.riderB.lastStrike
        val anyBroken = a?.lanceBroken == true || b?.lanceBroken == true
        val anyShield = a?.shieldDowngraded == true || b?.shieldDowngraded == true
        val anyHeavy = a?.finalBlow == BlowType.HEAVY || b?.finalBlow == BlowType.HEAVY

        when {
            anyBroken -> {
                soundEngine.playLanceBreak()
                vibrateHeavy()
            }
            anyHeavy -> {
                soundEngine.playHeavyImpact()
                vibrateHeavy()
            }
            anyShield -> {
                soundEngine.playShieldClang()
                vibrateMedium()
            }
            else -> {
                soundEngine.playDiceRoll()
                vibrateLight()
            }
        }
    }

    fun resolveInjuries() {
        val st = _joustState.value ?: return
        val updated = engine.resolvePendingInjuries(st)
        _joustState.value = updated
        val anyUnhorse = updated.riderA.isUnhorsed || updated.riderB.isUnhorsed
        if (anyUnhorse) {
            soundEngine.playCrowdCheer()
            soundEngine.playHeavyImpact()
            vibrateHeavy()
        } else {
            soundEngine.playCrowdGasp()
            vibrateMedium()
        }
    }

    fun advanceFromRunSummary() {
        val st = _joustState.value ?: return
        if (st.phase != JoustPhase.RUN_SUMMARY) return
        val updated = engine.advanceFromRunSummary(st)
        _joustState.value = updated
        if (updated.phase == JoustPhase.JOUST_OVER) {
            handleJoustFinished(updated)
        } else {
            soundEngine.playFanfare()
        }
    }

    private fun handleJoustFinished(finished: JoustState) {
        autoChargeJob?.cancel()
        val key = "${finished.mode}_${finished.currentRun}_${finished.riderA.score}_${finished.riderB.score}_${finished.result?.reason}"
        val alreadyRecorded = recordedJoustKey == key
        recordedJoustKey = key

        var wonTournament = false
        if (finished.isTournamentMatch && activeTournamentCoords != null) {
            wonTournament = recordTournamentResult(activeTournamentCoords!!, finished)
        }

        if (finished.result?.winner == RiderSlot.A || (finished.isTournamentMatch && wonTournament)) {
            soundEngine.playVictoryFanfare()
            soundEngine.playCrowdCheer()
        } else {
            soundEngine.playCrowdGasp()
        }

        _screen.value = AppScreen.RESULT

        if (!alreadyRecorded && finished.riderA.profile.isHuman) {
            val outcome = when (finished.result?.winner) {
                RiderSlot.A -> "WIN"
                RiderSlot.B -> "LOSS"
                null -> "DRAW"
            }
            val lunges = finished.runHistory.count { it.tacticA == TacticCard.LUNGE }
            val shields = finished.runHistory.count { it.tacticA == TacticCard.SHIELD }
            val counters = finished.runHistory.count { it.tacticA == TacticCard.COUNTER }
            val reasonText = finished.result?.reason?.name?.replace('_', ' ') ?: "POINTS"
            val wasUnhorsing = finished.result?.reason == FinishReason.UNHORSED && finished.result.winner == RiderSlot.A
            val crowdBonus = finished.houseRules.heroicTraitsEnabled && finished.riderA.profile.trait == KnightTrait.CROWD_FAVORITE

            viewModelScope.launch {
                cloudRepo.recordMatchResult(
                    opponentName = finished.riderB.profile.name,
                    opponentHeraldry = finished.riderB.profile.heraldry,
                    mode = finished.mode.name,
                    outcome = outcome,
                    playerScore = finished.riderA.score,
                    opponentScore = finished.riderB.score,
                    brokenLances = finished.riderA.brokenLances,
                    wasUnhorsing = wasUnhorsing,
                    wonTournament = wonTournament,
                    lunges = lunges,
                    shields = shields,
                    counters = counters,
                    reason = reasonText,
                    crowdFavoriteBonus = crowdBonus,
                )
            }
        }
    }

    // --- 4 / 8 / 16-Knight Grand Tournament + Party Pass-and-Play ---

    fun startNewTournament(
        size: Int = prefs.value.tournamentSize,
        humanCount: Int = prefs.value.partyHumanCount,
    ) {
        val validSize = if (size in listOf(4, 8, 16)) size else 4
        val validHumans = humanCount.coerceIn(1, validSize)
        val p = prefs.value

        val rosterNames = listOf(
            "Sir Rowan", "Dame Isolde", "Sir Gareth", "Sir Lionel",
            "Sir Tristan", "Dame Brienne", "Sir Percival", "Sir Gawain",
            "Sir Cedric", "Dame Freya", "Sir Lucan", "Sir Bedivere",
            "Sir Kay", "Dame Clara", "Sir Hector", "Sir Bors",
        )
        val allHeraldries = KnightHeraldry.entries
        val allPatterns = ShieldPattern.entries
        val allTraits = KnightTrait.entries

        val knights = mutableListOf<KnightProfile>()
        for (i in 0 until validSize) {
            if (i == 0) {
                knights.add(
                    KnightProfile(
                        id = "tk_0",
                        name = p.playerName,
                        heraldry = p.playerHeraldry,
                        isHuman = true,
                        pattern = p.playerPattern,
                        motto = p.playerMotto,
                        trait = p.playerTrait,
                    )
                )
            } else {
                val isHuman = i < validHumans
                val name = if (isHuman) "Player ${i + 1}" else rosterNames[(i - 1) % rosterNames.size]
                knights.add(
                    KnightProfile(
                        id = "tk_$i",
                        name = name,
                        heraldry = allHeraldries[i % allHeraldries.size],
                        isHuman = isHuman,
                        pattern = allPatterns[i % allPatterns.size],
                        trait = if (p.houseRules.heroicTraitsEnabled) allTraits[(i % (allTraits.size - 1)) + 1] else KnightTrait.NONE,
                    )
                )
            }
        }
        knights.shuffle()

        val rounds = mutableListOf<List<TournamentMatch>>()
        var matchCount = validSize / 2
        var rIdx = 0
        while (matchCount >= 1) {
            val matches = (0 until matchCount).map { mIdx ->
                val a = if (rIdx == 0) knights[mIdx * 2] else null
                val b = if (rIdx == 0) knights[mIdx * 2 + 1] else null
                TournamentMatch(
                    roundIndex = rIdx,
                    matchIndex = mIdx,
                    title = if (matchCount == 1) "Grand Final" else "Match ${mIdx + 1}",
                    knightA = a,
                    knightB = b,
                )
            }
            rounds.add(matches)
            matchCount /= 2
            rIdx++
        }

        _tournament.value = TournamentState(
            size = validSize,
            humanCount = validHumans,
            rounds = rounds,
            difficulty = p.difficulty,
            houseRules = p.houseRules,
        )
        saveTournamentSetup(validSize, validHumans)
        soundEngine.playFanfare()
        _screen.value = AppScreen.TOURNAMENT
    }

    fun playTournamentMatch(roundIndex: Int, matchIndex: Int) {
        val tourney = _tournament.value ?: return
        val match = tourney.matchAt(roundIndex, matchIndex) ?: return
        val a = match.knightA ?: return
        val b = match.knightB ?: return
        if (match.winner != null) return

        val isFinal = roundIndex == tourney.rounds.lastIndex
        val maxRuns = if (isFinal && tourney.houseRules.fiveRunFinals) 5 else JoustEngine.MAX_RUNS

        activeTournamentCoords = roundIndex to matchIndex
        recordedJoustKey = null
        val mode = if (a.isHuman && b.isHuman) GameMode.PASS_AND_PLAY else GameMode.TOURNAMENT
        val firstRider = if (!a.isHuman && b.isHuman) b else a
        val secondRider = if (!a.isHuman && b.isHuman) a else b

        _joustState.value = engine.newJoust(
            riderA = firstRider,
            riderB = secondRider,
            mode = mode,
            difficulty = tourney.difficulty,
            maxRuns = maxRuns,
            houseRules = tourney.houseRules,
            isTournamentMatch = true,
            tournamentMatchLabel = "${tourney.roundLabel(roundIndex)} · ${match.title}",
        )
        soundEngine.playFanfare()
        _screen.value = AppScreen.JOUST
    }

    fun resolveAiTournamentMatch(roundIndex: Int, matchIndex: Int) {
        val tourney = _tournament.value ?: return
        val match = tourney.matchAt(roundIndex, matchIndex) ?: return
        val a = match.knightA ?: return
        val b = match.knightB ?: return
        if (match.winner != null) return
        val isFinal = roundIndex == tourney.rounds.lastIndex
        val maxRuns = if (isFinal && tourney.houseRules.fiveRunFinals) 5 else JoustEngine.MAX_RUNS
        val sim = engine.simulateBout(a, b, tourney.difficulty, maxRuns, tourney.houseRules)
        recordTournamentResult(roundIndex to matchIndex, sim)
        soundEngine.playLanceBreak()
    }

    private fun recordTournamentResult(coords: Pair<Int, Int>, finished: JoustState): Boolean {
        val tourney = _tournament.value ?: return false
        val (rIdx, mIdx) = coords
        val match = tourney.matchAt(rIdx, mIdx) ?: return false

        val winningProfile = when (finished.result?.winner) {
            RiderSlot.A -> finished.riderA.profile
            RiderSlot.B -> finished.riderB.profile
            null -> {
                if (finished.riderA.brokenLances >= finished.riderB.brokenLances) finished.riderA.profile
                else finished.riderB.profile
            }
        }
        val note = when (finished.result?.reason) {
            FinishReason.UNHORSED -> "Unhorsed!"
            FinishReason.DISQUALIFIED -> "Disqualified"
            FinishReason.TIE_BREAKER_BRUISES -> "Bruise tie-break"
            FinishReason.HONORABLE_DRAW, FinishReason.DOUBLE_UNHORSED -> "Tie (lances)"
            else -> "${finished.riderA.score}–${finished.riderB.score}"
        }

        val mutableRounds = tourney.rounds.map { it.toMutableList() }.toMutableList()
        mutableRounds[rIdx][mIdx] = match.copy(
            winner = winningProfile,
            scoreA = finished.riderA.score,
            scoreB = finished.riderB.score,
            finishNote = note,
        )

        var newChampion: KnightProfile? = tourney.champion
        if (rIdx + 1 < mutableRounds.size) {
            val nextMatchIdx = mIdx / 2
            val nextMatch = mutableRounds[rIdx + 1][nextMatchIdx]
            mutableRounds[rIdx + 1][nextMatchIdx] = if (mIdx % 2 == 0) {
                nextMatch.copy(knightA = winningProfile)
            } else {
                nextMatch.copy(knightB = winningProfile)
            }
        } else {
            newChampion = winningProfile
        }

        _tournament.value = tourney.copy(
            rounds = mutableRounds,
            champion = newChampion,
        )
        return newChampion != null && newChampion.id == "tk_0"
    }

    // --- Head-to-Head Online Duels ---

    fun createOnlineDuel() {
        val p = prefs.value
        viewModelScope.launch {
            _duelBusy.value = true
            cloudRepo.createOnlineDuel(p.playerName, p.playerHeraldry, p.playerPattern, maxRuns = 3)
                .onSuccess { id ->
                    _activeDuelId.value = id
                    soundEngine.playFanfare()
                }
                .onFailure { _cloudMessage.value = it.localizedMessage }
            _duelBusy.value = false
        }
    }

    fun joinOnlineDuel(duelId: String) {
        val p = prefs.value
        viewModelScope.launch {
            _duelBusy.value = true
            cloudRepo.joinOnlineDuel(duelId, p.playerName, p.playerHeraldry, p.playerPattern)
                .onSuccess {
                    _activeDuelId.value = duelId
                    soundEngine.playFanfare()
                }
                .onFailure { _cloudMessage.value = it.localizedMessage }
            _duelBusy.value = false
        }
    }

    fun joinOnlineDuelByCode(code: String) {
        val p = prefs.value
        viewModelScope.launch {
            _duelBusy.value = true
            cloudRepo.joinByCode(code, p.playerName, p.playerHeraldry, p.playerPattern)
                .onSuccess { id ->
                    _activeDuelId.value = id
                    soundEngine.playFanfare()
                }
                .onFailure { _cloudMessage.value = it.localizedMessage }
            _duelBusy.value = false
        }
    }

    fun openExistingDuel(duelId: String) {
        _activeDuelId.value = duelId
    }

    fun closeActiveDuel() {
        _activeDuelId.value = null
    }

    fun cancelWaitingDuel(duelId: String) {
        viewModelScope.launch {
            _duelBusy.value = true
            cloudRepo.cancelWaitingDuel(duelId)
                .onSuccess { _activeDuelId.value = null }
                .onFailure { _cloudMessage.value = it.localizedMessage }
            _duelBusy.value = false
        }
    }

    fun submitOnlineTactic(duel: OnlineDuel, tactic: TacticCard) {
        viewModelScope.launch {
            soundEngine.playCardSnap()
            cloudRepo.submitDuelTactic(duel, tactic)
                .onFailure { _cloudMessage.value = it.localizedMessage }
        }
    }

    fun resolveOnlineRun(duel: OnlineDuel) {
        if (duel.hostUid != currentUid) return
        val hostTactic = TacticCard.entries.firstOrNull { it.name == duel.hostTactic } ?: return
        val guestTactic = TacticCard.entries.firstOrNull { it.name == duel.guestTactic } ?: return

        viewModelScope.launch {
            _duelBusy.value = true
            val pA = KnightProfile("host", duel.hostName, KnightHeraldry.fromId(duel.hostHeraldry), true, ShieldPattern.fromId(duel.hostPattern))
            val pB = KnightProfile("guest", duel.guestName.ifBlank { "Challenger" }, KnightHeraldry.fromId(duel.guestHeraldry), true, ShieldPattern.fromId(duel.guestPattern))

            var st = engine.newJoust(pA, pB, GameMode.PASS_AND_PLAY, AiDifficulty.KNIGHT, maxRuns = duel.maxRuns.toInt())
            st = st.copy(
                currentRun = duel.runNumber.toInt().coerceIn(1, 6),
                riderA = st.riderA.copy(
                    score = duel.scoreA.toInt(),
                    bruises = duel.bruisesA.toInt(),
                    brokenLances = duel.brokenA.toInt(),
                    failuresToStart = duel.failuresA.toInt(),
                    selectedTactic = hostTactic,
                ),
                riderB = st.riderB.copy(
                    score = duel.scoreB.toInt(),
                    bruises = duel.bruisesB.toInt(),
                    brokenLances = duel.brokenB.toInt(),
                    failuresToStart = duel.failuresB.toInt(),
                    selectedTactic = guestTactic,
                ),
                phase = JoustPhase.THE_KICK,
            )

            var guard = 0
            while (guard < 60 && st.phase != JoustPhase.RUN_SUMMARY && st.phase != JoustPhase.FAILURE_TO_START && st.phase != JoustPhase.JOUST_OVER) {
                guard++
                st = when (st.phase) {
                    JoustPhase.THE_KICK -> engine.rollKick(st)
                    JoustPhase.THE_CHARGE -> engine.rollCharge(st)
                    JoustPhase.REVEAL_TACTICS -> engine.revealTactics(st)
                    JoustPhase.TASTE_OF_THE_LANCE -> {
                        val rolled = engine.rollTasteOfTheLance(st)
                        if (rolled.riderA.lastStrike?.pendingInjuryRoll == true || rolled.riderB.lastStrike?.pendingInjuryRoll == true) {
                            engine.resolvePendingInjuries(rolled)
                        } else rolled
                    }
                    else -> break
                }
            }

            val unhorsedA = st.riderA.isUnhorsed
            val unhorsedB = st.riderB.isUnhorsed
            val dqDone = st.phase == JoustPhase.JOUST_OVER
            val outOfRuns = st.currentRun >= duel.maxRuns.toInt() && st.phase == JoustPhase.RUN_SUMMARY
            val isFinished = dqDone || unhorsedA || unhorsedB || outOfRuns

            val finalWinnerUid = if (isFinished) {
                val res = st.result ?: engine.evaluateFinalResult(st)
                when (res.winner) {
                    RiderSlot.A -> duel.hostUid
                    RiderSlot.B -> duel.guestUid
                    null -> ""
                }
            } else ""

            val note = buildString {
                append("Run ${duel.runNumber}: ${hostTactic.displayName} vs ${guestTactic.displayName}. ")
                if (st.phase == JoustPhase.FAILURE_TO_START) {
                    val offName = st.failureOffender?.let { st.rider(it).profile.name } ?: "Knight"
                    append("$offName failed to start! (+1 rival)")
                } else {
                    append("${st.riderA.profile.name} ${st.riderA.lastStrike?.pointsScored ?: 0}pt, ${st.riderB.profile.name} ${st.riderB.lastStrike?.pointsScored ?: 0}pt.")
                }
                if (isFinished) append(" MATCH OVER!")
            }.take(240)

            val nextRun = when {
                isFinished -> duel.runNumber.coerceIn(1L, 6L)
                st.phase == JoustPhase.FAILURE_TO_START -> duel.runNumber.coerceIn(1L, 6L)
                else -> (duel.runNumber + 1L).coerceIn(1L, 6L)
            }

            val updates = mapOf<String, Any>(
                "status" to if (isFinished) "FINISHED" else "SELECT_TACTICS",
                "runNumber" to nextRun,
                "hostTactic" to "",
                "guestTactic" to "",
                "scoreA" to st.riderA.score.coerceIn(0, 100).toLong(),
                "scoreB" to st.riderB.score.coerceIn(0, 100).toLong(),
                "posA" to st.riderA.position.coerceIn(0, 24).toLong(),
                "posB" to st.riderB.position.coerceIn(0, 24).toLong(),
                "bruisesA" to st.riderA.bruises.coerceIn(0, 10).toLong(),
                "bruisesB" to st.riderB.bruises.coerceIn(0, 10).toLong(),
                "brokenA" to st.riderA.brokenLances.coerceIn(0, 20).toLong(),
                "brokenB" to st.riderB.brokenLances.coerceIn(0, 20).toLong(),
                "failuresA" to st.riderA.failuresToStart.coerceIn(0, 2).toLong(),
                "failuresB" to st.riderB.failuresToStart.coerceIn(0, 2).toLong(),
                "winnerUid" to finalWinnerUid,
                "lastNote" to note,
            )
            soundEngine.playLanceBreak()
            cloudRepo.resolveDuelRun(duel.id, updates)
                .onSuccess {
                    if (isFinished) {
                        val outcome = when (finalWinnerUid) {
                            duel.hostUid -> "WIN"
                            duel.guestUid -> "LOSS"
                            else -> "DRAW"
                        }
                        cloudRepo.recordMatchResult(
                            opponentName = duel.guestName.ifBlank { "Challenger" },
                            opponentHeraldry = KnightHeraldry.fromId(duel.guestHeraldry),
                            mode = "ONLINE",
                            outcome = outcome,
                            playerScore = st.riderA.score,
                            opponentScore = st.riderB.score,
                            brokenLances = st.riderA.brokenLances,
                            wasUnhorsing = unhorsedB,
                            wonTournament = false,
                            lunges = if (hostTactic == TacticCard.LUNGE) 1 else 0,
                            shields = if (hostTactic == TacticCard.SHIELD) 1 else 0,
                            counters = if (hostTactic == TacticCard.COUNTER) 1 else 0,
                            reason = "Online Duel",
                        )
                    }
                }
                .onFailure { _cloudMessage.value = it.localizedMessage }
            _duelBusy.value = false
        }
    }

    // --- Companion Mini-Events (Archery & Foot Combat) ---

    fun openMiniEvents(initial: MiniEventType = MiniEventType.ARCHERY) {
        _activeMiniEvent.value = initial
        _screen.value = AppScreen.MINI_EVENTS
    }

    fun selectMiniEvent(type: MiniEventType) {
        _activeMiniEvent.value = type
        soundEngine.playCardSnap()
    }

    fun resetArchery() {
        _archeryState.value = ArcheryState(windMod = Random.nextInt(-1, 2))
        soundEngine.playFanfare()
    }

    fun looseArrow() {
        val cur = _archeryState.value
        if (cur.finished) return
        val pRoll = Random.nextInt(1, 7)
        val pScore = (pRoll + cur.windMod).coerceIn(1, 6)
        val aiRoll = Random.nextInt(1, 7)
        val aiScore = (aiRoll + cur.windMod).coerceIn(1, 6)

        val pShots = cur.playerShots + pScore
        val aiShots = cur.aiShots + aiScore
        val nextIdx = cur.arrowIndex + 1
        val done = nextIdx >= cur.totalArrows
        val note = "Arrow $nextIdx: You hit $pScore (roll $pRoll${windTag(cur.windMod)}) vs Rival $aiScore."

        soundEngine.playCardSnap()
        vibrateLight()

        _archeryState.value = cur.copy(
            arrowIndex = nextIdx,
            windMod = if (done) cur.windMod else Random.nextInt(-1, 2),
            playerShots = pShots,
            aiShots = aiShots,
            lastShotNote = note,
            finished = done,
        )

        if (done) {
            val outcome = when {
                pShots.sum() > aiShots.sum() -> "WIN"
                pShots.sum() < aiShots.sum() -> "LOSS"
                else -> "DRAW"
            }
            if (outcome == "WIN") soundEngine.playVictoryFanfare() else soundEngine.playCrowdGasp()
            viewModelScope.launch {
                cloudRepo.recordMatchResult(
                    opponentName = "Yeoman Rival",
                    opponentHeraldry = KnightHeraldry.GOLD,
                    mode = "ARCHERY",
                    outcome = outcome,
                    playerScore = pShots.sum(),
                    opponentScore = aiShots.sum(),
                    brokenLances = 0,
                    wasUnhorsing = false,
                    wonTournament = false,
                    lunges = 0, shields = 0, counters = 0,
                    reason = "Archery Shootout",
                )
            }
        }
    }

    private fun windTag(mod: Int): String = when {
        mod > 0 -> "+$mod tailwind"
        mod < 0 -> "$mod crosswind"
        else -> ""
    }

    fun resetFootCombat() {
        _footCombatState.value = FootCombatState()
        soundEngine.playFanfare()
    }

    fun playFootMove(move: FootMove) {
        val cur = _footCombatState.value
        if (cur.finished) return
        val aiMove = FootMove.entries[Random.nextInt(3)]
        var pHp = cur.playerHp
        var aHp = cur.aiHp
        val note = when {
            move == aiMove -> {
                soundEngine.playShieldClang()
                "Blades lock! Both chose ${move.label}."
            }
            move.beats(aiMove) -> {
                aHp = (aHp - 1).coerceAtLeast(0)
                soundEngine.playHeavyImpact()
                vibrateMedium()
                "Your ${move.label} beats ${aiMove.label}! Rival takes 1 blow."
            }
            else -> {
                pHp = (pHp - 1).coerceAtLeast(0)
                soundEngine.playCrowdGasp()
                vibrateHeavy()
                "Rival's ${aiMove.label} counters your ${move.label}! You take 1 blow."
            }
        }
        val nextRound = cur.round + 1
        val done = pHp == 0 || aHp == 0 || nextRound > cur.maxRounds
        _footCombatState.value = cur.copy(
            round = if (done) cur.round else nextRound,
            playerHp = pHp,
            aiHp = aHp,
            lastPlayerMove = move,
            lastAiMove = aiMove,
            lastNote = note,
            finished = done,
        )

        if (done) {
            val outcome = when {
                pHp > aHp -> "WIN"
                pHp < aHp -> "LOSS"
                else -> "DRAW"
            }
            if (outcome == "WIN") soundEngine.playVictoryFanfare()
            viewModelScope.launch {
                cloudRepo.recordMatchResult(
                    opponentName = "Sir Gareth",
                    opponentHeraldry = KnightHeraldry.SABLE,
                    mode = "FOOT_COMBAT",
                    outcome = outcome,
                    playerScore = pHp,
                    opponentScore = aHp,
                    brokenLances = 0,
                    wasUnhorsing = false,
                    wonTournament = false,
                    lunges = 0, shields = 0, counters = 0,
                    reason = "Foot Combat",
                )
            }
        }
    }

    private fun randomAiTrait(enabled: Boolean): KnightTrait {
        if (!enabled) return KnightTrait.NONE
        val opts = KnightTrait.entries.filter { it != KnightTrait.NONE }
        return opts[Random.nextInt(opts.size)]
    }

    // --- Haptics ---

    private fun vibrateLight() = vibrate(longArrayOf(0, 22))
    private fun vibrateMedium() = vibrate(longArrayOf(0, 40))
    private fun vibrateHeavy() = vibrate(longArrayOf(0, 50, 35, 70))

    @Suppress("DEPRECATION")
    private fun vibrate(pattern: LongArray) {
        if (!prefs.value.hapticsEnabled) return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = app.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                app.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            vibrator?.let {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    it.vibrate(VibrationEffect.createWaveform(pattern, -1))
                } else {
                    it.vibrate(pattern, -1)
                }
            }
        } catch (_: Exception) {
            // Safe no-op
        }
    }

    companion object {
        fun factory(app: Application): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return JoustViewModel(
                    app = app,
                    prefsRepo = JoustPreferences(app),
                    cloudRepo = JoustCloudRepository(app),
                ) as T
            }
        }
    }
}
