package com.sangkon.tdice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.sangkon.tdice.logic.SessionManager
import com.sangkon.tdice.logic.RollResult
import com.sangkon.tdice.ui.HistoryDetailBottomSheet
import com.sangkon.tdice.ui.HistoryScreen
import com.sangkon.tdice.ui.SessionHomeScreen
import com.sangkon.tdice.ui.SessionJoinScreen
import com.sangkon.tdice.ui.SettingsScreen
import com.sangkon.tdice.ui.theme.TDiceTheme

enum class AppScreen {
    JOIN_SESSION,
    HOME,
    HISTORY,
    SETTINGS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TDiceTheme {
                DiceApp()
            }
        }
    }
}

@Composable
fun DiceApp() {
    val sessionManager = remember { SessionManager() }
    val sessionState by sessionManager.sessionState.collectAsState()
    val history by sessionManager.history.collectAsState()

    var currentScreen by remember { mutableStateOf(AppScreen.HOME) }
    var selectedRollForDetail by remember { mutableStateOf<RollResult?>(null) }

    // 빠른 시작(Quick Start)을 위한 자동 세션 초기화
    LaunchedEffect(Unit) {
        if (sessionManager.sessionState.value.sessionId.isBlank()) {
            sessionManager.createSession("로컬 캠페인", "TDICE_DEFAULT_SEED", "Player")
        }
    }

    // 안드로이드 물리 뒤로가기 버튼 처리
    BackHandler(enabled = currentScreen != AppScreen.HOME) {
        when (currentScreen) {
            AppScreen.HISTORY, AppScreen.SETTINGS, AppScreen.JOIN_SESSION -> {
                currentScreen = AppScreen.HOME
            }
            else -> {}
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
            when (screen) {
                AppScreen.JOIN_SESSION -> {
                    SessionJoinScreen(
                        onCreateSession = { name, seed, nickname ->
                            sessionManager.createSession(name, seed, nickname)
                            currentScreen = AppScreen.HOME
                        },
                        onJoinSession = { code, nickname ->
                            sessionManager.joinSession(code, nickname)
                            currentScreen = AppScreen.HOME
                        }
                    )
                }
                AppScreen.HOME -> {
                    SessionHomeScreen(
                        sessionState = sessionState,
                        history = history,
                        onRollDice = { expression ->
                            sessionManager.rollDice(expression)
                        },
                        onToggleSimulation = { active ->
                            sessionManager.toggleSimulation(active)
                        },
                        onNavigateToHistory = {
                            currentScreen = AppScreen.HISTORY
                        },
                        onNavigateToSettings = {
                            currentScreen = AppScreen.SETTINGS
                        },
                        onSelectRollDetail = { roll ->
                            selectedRollForDetail = roll
                        },
                        onNextTurn = {
                            sessionManager.nextTurn()
                        }
                    )
                }
                AppScreen.HISTORY -> {
                    val participantNames = remember(sessionState.participants) {
                        sessionState.participants.map { it.displayName }
                    }
                    HistoryScreen(
                        history = history,
                        participants = participantNames,
                        onNavigateBack = {
                            currentScreen = AppScreen.HOME
                        },
                        onSelectRoll = { roll ->
                            selectedRollForDetail = roll
                        }
                    )
                }
                AppScreen.SETTINGS -> {
                    SettingsScreen(
                        sessionState = sessionState,
                        onToggleSimulation = { active ->
                            sessionManager.toggleSimulation(active)
                        },
                        onNavigateBack = {
                            currentScreen = AppScreen.HOME
                        },
                        onUpdateSessionInfo = { name, seed ->
                            sessionManager.updateSessionInfo(name, seed)
                        },
                        onUpdateParticipantName = { userId, newName ->
                            sessionManager.updateParticipantName(userId, newName)
                        }
                    )
                }
            }
        }

        // 특정 주사위 롤 상세 바텀 시트
        selectedRollForDetail?.let { roll ->
            HistoryDetailBottomSheet(
                roll = roll,
                onDismiss = { selectedRollForDetail = null }
            )
        }
    }
}
