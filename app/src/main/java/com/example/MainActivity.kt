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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.AppScreen
import com.example.game.JoustViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChronicleScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JoustScreen
import com.example.ui.screens.MiniEventsScreen
import com.example.ui.screens.OnlineDuelsScreen
import com.example.ui.screens.ResultScreen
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
    val cloudMessage by viewModel.cloudMessage.collectAsStateWithLifecycle()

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
                            onStartAiJoust = viewModel::startQuickJoustVsAi,
                            onStartPassAndPlay = viewModel::startPassAndPlay,
                            onOpenTournament = { viewModel.navigateTo(AppScreen.TOURNAMENT) },
                            onOpenOnlineDuels = { viewModel.navigateTo(AppScreen.ONLINE_DUELS) },
                            onOpenChronicle = { viewModel.navigateTo(AppScreen.CHRONICLE) },
                            onOpenMiniEvents = viewModel::openMiniEvents,
                            onUpdatePlayerKnight = viewModel::savePlayerKnight,
                            onUpdateDifficulty = viewModel::setDifficulty,
                            onUpdateHouseRules = viewModel::setHouseRules,
                            onOpenRules = { viewModel.navigateTo(AppScreen.RULES) },
                            onToggleHaptics = viewModel::toggleHaptics,
                            onToggleSound = viewModel::toggleSound,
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
                                    onBack = viewModel::navigateBack,
                                    onOpenRules = { viewModel.navigateTo(AppScreen.RULES) },
                                    onToggleVerticalField = viewModel::toggleVerticalField,
                                    onCycleChargePace = viewModel::cycleChargePace,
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
                            onStartNewTournament = viewModel::startNewTournament,
                            onOpenSideEvent = viewModel::openMiniEvents,
                        )

                        AppScreen.RULES -> RulesScreen(onBack = viewModel::navigateBack)

                        AppScreen.CHRONICLE -> ChronicleScreen(
                            profile = cloudProfile,
                            matches = recentMatches,
                            leaderboard = leaderboard,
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
                        )

                        AppScreen.MINI_EVENTS -> MiniEventsScreen(
                            activeEvent = activeMiniEvent,
                            archery = archery,
                            foot = foot,
                            onBack = viewModel::navigateBack,
                            onSelectEvent = viewModel::selectMiniEvent,
                            onLooseArrow = viewModel::looseArrow,
                            onResetArchery = viewModel::resetArchery,
                            onPlayFootMove = viewModel::playFootMove,
                            onResetFoot = viewModel::resetFootCombat,
                        )
                    }
                }
            }
        }
    }
}
