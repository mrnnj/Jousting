package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.AppScreen
import com.example.game.JoustViewModel
import com.example.ui.components.AchievementUnlockBanner
import com.example.ui.screens.ArmoryScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChronicleScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JoustScreen
import com.example.ui.screens.MiniEventsScreen
import com.example.ui.screens.OnlineDuelsScreen
import com.example.ui.screens.PentathlonScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.RoyalCircuitScreen
import com.example.ui.screens.RulesScreen
import com.example.ui.screens.TournamentScreen
import com.example.ui.screens.signOutKnight
import com.example.ui.theme.ToCryAJoustTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ToCryAJoustRoot()
        }
    }
}

@Composable
fun ToCryAJoustRoot() {
    val auth = remember { Firebase.auth }
    var currentUser by remember { mutableStateOf(auth.currentUser) }
    val systemDark = isSystemInDarkTheme()

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        ToCryAJoustTheme(darkTheme = systemDark) {
            AuthScreen(onSignedIn = { currentUser = auth.currentUser })
        }
    } else {
        key(user.uid) {
            val app = LocalContext.current.applicationContext as Application
            val vm: JoustViewModel = viewModel(
                key = user.uid,
                factory = JoustViewModel.factory(app),
            )
            ToCryAJoustApp(viewModel = vm, currentUid = user.uid)
        }
    }
}

@Composable
fun ToCryAJoustApp(
    viewModel: JoustViewModel,
    currentUid: String,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val joustState by viewModel.joustState.collectAsStateWithLifecycle()
    val tournament by viewModel.tournament.collectAsStateWithLifecycle()
    val cloudProfile by viewModel.cloudProfile.collectAsStateWithLifecycle()
    val recentMatches by viewModel.recentMatches.collectAsStateWithLifecycle()
    val leaderboard by viewModel.leaderboard.collectAsStateWithLifecycle()
    val openDuels by viewModel.openDuels.collectAsStateWithLifecycle()
    val myDuels by viewModel.myDuels.collectAsStateWithLifecycle()
    val activeDuel by viewModel.activeDuel.collectAsStateWithLifecycle()
    val duelBusy by viewModel.duelBusy.collectAsStateWithLifecycle()
    val archery by viewModel.archeryState.collectAsStateWithLifecycle()
    val foot by viewModel.footCombatState.collectAsStateWithLifecycle()
    val activeMiniEvent by viewModel.activeMiniEvent.collectAsStateWithLifecycle()
    val pentathlon by viewModel.pentathlonState.collectAsStateWithLifecycle()
    val cloudMessage by viewModel.cloudMessage.collectAsStateWithLifecycle()
    val badgeProgress by viewModel.badgeProgress.collectAsStateWithLifecycle()
    val chronicleInitialTab by viewModel.chronicleInitialTab.collectAsStateWithLifecycle()
    val unlockToast by viewModel.unlockToast.collectAsStateWithLifecycle()
    val lastMatchUnlockedBadges by viewModel.lastMatchUnlockedBadges.collectAsStateWithLifecycle()
    val earnedBadgesCount = remember(badgeProgress) { badgeProgress.count { it.unlocked } }

    LaunchedEffect(cloudMessage) {
        val msg = cloudMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearCloudMessage()
        }
    }

    val isDark = prefs.darkThemeOverride ?: isSystemInDarkTheme()

    ToCryAJoustTheme(darkTheme = isDark) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                AnimatedContent(
                    targetState = screen,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "screen_nav",
                ) { target ->
                    when (target) {
                        AppScreen.HOME -> HomeScreen(
                            prefs = prefs,
                            cloudProfile = cloudProfile,
                            isDark = isDark,
                            hasActiveTournament = tournament != null && tournament?.champion == null,
                            earnedBadgesCount = earnedBadgesCount,
                            totalBadgesCount = badgeProgress.size,
                            onStartAiJoust = viewModel::startQuickJoustVsAi,
                            onStartPassAndPlay = viewModel::startPassAndPlay,
                            onOpenTournament = { viewModel.navigateTo(AppScreen.TOURNAMENT) },
                            onOpenOnlineDuels = { viewModel.navigateTo(AppScreen.ONLINE_DUELS) },
                            onOpenChronicle = { viewModel.openChronicle(0) },
                            onOpenBadges = { viewModel.openChronicle(1) },
                            onOpenMiniEvents = viewModel::openMiniEvents,
                            onOpenRoyalCircuit = { viewModel.navigateTo(AppScreen.ROYAL_CIRCUIT) },
                            onStartDailyChallenge = viewModel::startDailyChallenge,
                            onOpenPentathlon = viewModel::startOrOpenPentathlon,
                            onOpenArmory = { viewModel.navigateTo(AppScreen.ARMORY) },
                            onUpdatePlayerKnight = viewModel::savePlayerKnight,
                            onUpdateClashEffect = viewModel::setClashEffect,
                            onUpdateDifficulty = viewModel::setDifficulty,
                            onUpdateArenaTheme = viewModel::setArenaTheme,
                            onUpdateHouseRules = viewModel::setHouseRules,
                            onSaveCurrentToRoster = viewModel::saveCurrentToRoster,
                            onEquipRosterKnight = viewModel::equipRosterKnight,
                            onDuelRosterKnight = viewModel::startPassAndPlayWithRosterKnight,
                            onDeleteRosterKnight = viewModel::deleteRosterKnight,
                            onOpenRules = { viewModel.navigateTo(AppScreen.RULES) },
                            onToggleHaptics = viewModel::toggleHaptics,
                            onToggleSound = viewModel::toggleSound,
                            onToggleAmbient = viewModel::toggleAmbient,
                            onToggleTheme = { viewModel.toggleDarkTheme(isDark) },
                        )

                        AppScreen.JOUST -> {
                            val current = joustState
                            if (current != null) {
                                JoustScreen(
                                    state = current,
                                    isDark = isDark,
                                    hapticsEnabled = prefs.hapticsEnabled,
                                    verticalFieldMode = prefs.verticalFieldMode,
                                    chargePace = prefs.chargePace,
                                    arenaTheme = prefs.arenaTheme,
                                    clashEffect = prefs.clashEffect,
                                    horseCoatA = prefs.horseCoat,
                                    lanceStyleA = prefs.lanceStyle,
                                    helmPlumeA = prefs.helmPlume,
                                    ambientEnabled = prefs.ambientEnabled && prefs.soundEnabled,
                                    onBack = viewModel::navigateBack,
                                    onOpenRules = { viewModel.navigateTo(AppScreen.RULES) },
                                    onToggleVerticalField = viewModel::toggleVerticalField,
                                    onCycleChargePace = viewModel::cycleChargePace,
                                    onCycleArenaTheme = viewModel::cycleArenaTheme,
                                    onToggleAmbient = viewModel::toggleAmbient,
                                    onClaimRoyalFavor = viewModel::claimRoyalFavor,
                                    onSelectOath = viewModel::selectOath,
                                    onDismissCeremony = viewModel::dismissCeremony,
                                    onSelectTactic = viewModel::selectTactic,
                                    onConfirmHandoff = viewModel::confirmHandoffToB,
                                    onRollKick = viewModel::rollKick,
                                    onRollCharge = viewModel::rollCharge,
                                    onRestartAfterFailure = viewModel::restartAfterFailure,
                                    onRevealTactics = viewModel::revealTactics,
                                    onRollTasteOfTheLance = viewModel::rollTasteOfTheLance,
                                    onRollInjury = viewModel::resolveInjuries,
                                    onAdvanceRunSummary = viewModel::advanceFromRunSummary,
                                )
                            }
                        }

                        AppScreen.RESULT -> {
                            val current = joustState
                            if (current != null) {
                                ResultScreen(
                                    state = current,
                                    newlyUnlockedBadges = lastMatchUnlockedBadges,
                                    onOpenBadges = { viewModel.openChronicle(1) },
                                    onRematch = viewModel::rematch,
                                    onReturnHome = { viewModel.navigateTo(AppScreen.HOME) },
                                    onReturnBracket = { viewModel.navigateTo(AppScreen.TOURNAMENT) },
                                )
                            }
                        }

                        AppScreen.TOURNAMENT -> TournamentScreen(
                            tournament = tournament,
                            defaultSize = prefs.tournamentSize,
                            defaultHumans = prefs.partyHumanCount,
                            onBack = viewModel::navigateBack,
                            onPlayMatch = viewModel::playTournamentMatch,
                            onResolveAiMatch = viewModel::resolveAiTournamentMatch,
                            onSimulateAllAi = viewModel::simulateAllReadyAiBouts,
                            onStartNewTournament = viewModel::startNewTournament,
                            onOpenSideEvent = viewModel::openMiniEvents,
                        )

                        AppScreen.RULES -> RulesScreen(onBack = viewModel::navigateBack)

                        AppScreen.CHRONICLE -> ChronicleScreen(
                            profile = cloudProfile,
                            matches = recentMatches,
                            leaderboard = leaderboard,
                            badgeProgress = badgeProgress,
                            initialTab = chronicleInitialTab,
                            currentUid = currentUid,
                            onBack = viewModel::navigateBack,
                            onSignOut = { scope.launch { signOutKnight(context) } },
                        )

                        AppScreen.ONLINE_DUELS -> OnlineDuelsScreen(
                            currentUid = currentUid,
                            openDuels = openDuels,
                            myDuels = myDuels,
                            activeDuel = activeDuel,
                            busy = duelBusy,
                            onBack = viewModel::navigateBack,
                            onCreateDuel = viewModel::createOnlineDuel,
                            onJoinDuel = viewModel::joinOnlineDuel,
                            onJoinByCode = viewModel::joinOnlineDuelByCode,
                            onOpenDuel = viewModel::openExistingDuel,
                            onCloseDuel = viewModel::closeActiveDuel,
                            onCancelDuel = viewModel::cancelWaitingDuel,
                            onSubmitTactic = viewModel::submitOnlineTactic,
                            onResolveRun = viewModel::resolveOnlineRun,
                            onSendEmote = viewModel::sendDuelEmote,
                        )

                        AppScreen.MINI_EVENTS -> MiniEventsScreen(
                            activeEvent = activeMiniEvent,
                            archery = archery,
                            foot = foot,
                            playerArms = prefs.playerCoatOfArms,
                            archeryWins = prefs.archeryWins,
                            footWins = prefs.footCombatWins,
                            onBack = viewModel::navigateBack,
                            onSelectEvent = viewModel::selectMiniEvent,
                            onLooseArrow = viewModel::looseArrow,
                            onResetArchery = viewModel::resetArchery,
                            onToggleMovingTarget = viewModel::toggleMovingTarget,
                            onToggleArcheryTwoPlayer = viewModel::toggleArcheryTwoPlayer,
                            onPlayFootMove = viewModel::playFootMove,
                            onResetFoot = viewModel::resetFootCombat,
                            onSelectFootWeapon = viewModel::selectFootWeapon,
                            onToggleFootBestOfFive = viewModel::toggleFootBestOfFive,
                        )

                        AppScreen.ROYAL_CIRCUIT -> RoyalCircuitScreen(
                            defeatedBossIds = prefs.defeatedBossIds,
                            onBack = viewModel::navigateBack,
                            onChallengeBoss = viewModel::startCircuitBoss,
                        )

                        AppScreen.PENTATHLON -> PentathlonScreen(
                            state = pentathlon,
                            onBack = viewModel::navigateBack,
                            onLaunchEvent = viewModel::launchPentathlonEvent,
                            onRestart = viewModel::restartPentathlon,
                        )

                        AppScreen.ARMORY -> ArmoryScreen(
                            prefs = prefs,
                            onBack = viewModel::navigateBack,
                            onSelectOrBuyHorse = viewModel::selectOrBuyHorse,
                            onSelectOrBuyLance = viewModel::selectOrBuyLance,
                            onSelectOrBuyPlume = viewModel::selectOrBuyPlume,
                        )
                    }
                }

                // Floating celebratory Badge Unlocked toast ribbon
                AchievementUnlockBanner(
                    badge = unlockToast?.first,
                    extraCount = unlockToast?.second ?: 0,
                    onTap = {
                        viewModel.clearUnlockToast()
                        viewModel.openChronicle(1)
                    },
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
        }
    }
}
