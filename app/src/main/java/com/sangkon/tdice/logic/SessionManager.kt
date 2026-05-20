package com.sangkon.tdice.logic

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

data class Participant(
    val userId: String,
    val displayName: String,
    val role: String,
    val joinedAt: Long = System.currentTimeMillis()
)

data class SessionState(
    val sessionId: String = "",
    val sessionName: String = "",
    val seed: String = "",
    val myUser: Participant? = null,
    val participants: List<Participant> = emptyList(),
    val nextRollIndex: Long = 0L,
    val isSimulationActive: Boolean = false,
    val isClosed: Boolean = false,
    val currentTurnIndex: Int = 0
)

class SessionManager {
    private val diceRoller = DiceRoller()
    
    private val _sessionState = MutableStateFlow(SessionState())
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    private val _history = MutableStateFlow<List<RollResult>>(emptyList())
    val history: StateFlow<List<RollResult>> = _history.asStateFlow()

    private val scope = CoroutineScope(Dispatchers.Default)
    private var simulationJob: Job? = null

    // 새로운 세션 생성
    fun createSession(sessionName: String, seed: String, myNickname: String) {
        val sessionId = UUID.randomUUID().toString().substring(0, 8).uppercase()
        val myUser = Participant(
            userId = UUID.randomUUID().toString(),
            displayName = myNickname,
            role = "host"
        )
        
        // 가상 플레이어 기본 추가
        val virtualPlayers = listOf(
            Participant(UUID.randomUUID().toString(), "GM Sangkon", "host"),
            Participant(UUID.randomUUID().toString(), "Alice", "player"),
            Participant(UUID.randomUUID().toString(), "Bob", "player")
        )

        _sessionState.value = SessionState(
            sessionId = sessionId,
            sessionName = sessionName,
            seed = seed.ifBlank { "TDICE_DEFAULT_SEED" },
            myUser = myUser,
            participants = listOf(myUser) + virtualPlayers,
            nextRollIndex = 0L,
            isSimulationActive = false,
            currentTurnIndex = 0
        )
        _history.value = emptyList()

        // 턴 기반 진행이므로 봇 시뮬레이션 기본 중지
        // startSimulation()
    }

    // 기존 세션 참가
    fun joinSession(sessionCode: String, myNickname: String) {
        val myUser = Participant(
            userId = UUID.randomUUID().toString(),
            displayName = myNickname,
            role = "player"
        )

        // 가상 세션 정보 생성 (코드 기반 세션 복구 모사)
        val virtualPlayers = listOf(
            Participant(UUID.randomUUID().toString(), "GM Sangkon", "host"),
            Participant(UUID.randomUUID().toString(), "Alice", "player"),
            Participant(UUID.randomUUID().toString(), "Bob", "player")
        )

        // 세션 코드를 활용하여 결정적 시드를 파생해 복구
        val seed = "SEED_$sessionCode"

        _sessionState.value = SessionState(
            sessionId = sessionCode,
            sessionName = "Campaign $sessionCode",
            seed = seed,
            myUser = myUser,
            participants = listOf(myUser) + virtualPlayers,
            nextRollIndex = 0L,
            isSimulationActive = false,
            currentTurnIndex = 0
        )
        _history.value = emptyList()

        // 턴 기반 진행이므로 봇 시뮬레이션 기본 중지
        // startSimulation()
    }

    // 사용자가 직접 주사위 롤을 수행할 때
    fun rollDice(expression: String): RollResult {
        val currentState = _sessionState.value
        val participants = currentState.participants
        val currentShooter = if (participants.isNotEmpty()) participants[currentState.currentTurnIndex % participants.size] else currentState.myUser ?: Participant("unknown", "Guest", "player")

        // 롤 인덱스 단일 락 형태 (서버 권위식 동기화 제어)
        val currentIndex = currentState.nextRollIndex
        
        val rollResult = diceRoller.roll(
            sessionId = currentState.sessionId,
            userId = currentShooter.userId,
            userName = currentShooter.displayName,
            rollIndex = currentIndex,
            expression = expression,
            seed = currentState.seed
        )

        // 상태 업데이트: rollIndex 1 증가 및 히스토리에 추가
        _sessionState.value = currentState.copy(nextRollIndex = currentIndex + 1)
        _history.value = listOf(rollResult) + _history.value

        return rollResult
    }

    // 다음 턴(참가자)으로 이동
    fun nextTurn() {
        val currentState = _sessionState.value
        if (currentState.participants.isNotEmpty()) {
            val nextIndex = (currentState.currentTurnIndex + 1) % currentState.participants.size
            _sessionState.value = currentState.copy(currentTurnIndex = nextIndex)
        }
    }

    // 가상 봇들이 실시간으로 주사위 굴림을 수행하는 시뮬레이터 시작
    private fun startSimulation() {
        simulationJob?.cancel()
        simulationJob = scope.launch {
            val expressions = listOf("1d20", "2d6+3", "4d6kh3", "1d100", "3d10-2", "2d12+1", "1d4")
            
            while (true) {
                delay(Random.nextLong(12000, 20000)) // 12초에서 20초 사이 무작위 지연

                val currentState = _sessionState.value
                if (!currentState.isSimulationActive || currentState.isClosed) continue

                // 본인 유저가 아닌 다른 가상 플레이어 중 무작위 1명 선택
                val virtualPlayers = currentState.participants.filter { it.userId != currentState.myUser?.userId }
                if (virtualPlayers.isEmpty()) continue

                val shooter = virtualPlayers.random()
                val randomExpr = expressions.random()

                val currentIndex = _sessionState.value.nextRollIndex
                val rollResult = diceRoller.roll(
                    sessionId = currentState.sessionId,
                    userId = shooter.userId,
                    userName = shooter.displayName,
                    rollIndex = currentIndex,
                    expression = randomExpr,
                    seed = currentState.seed
                )

                _sessionState.value = _sessionState.value.copy(nextRollIndex = currentIndex + 1)
                _history.value = listOf(rollResult) + _history.value
            }
        }
    }

    // 가상 플레이어 롤링 시뮬레이션 토글
    fun toggleSimulation(active: Boolean) {
        _sessionState.value = _sessionState.value.copy(isSimulationActive = active)
    }

    // 특정 결과 재검증
    fun verifyRoll(result: RollResult): Boolean {
        return diceRoller.verify(result)
    }

    // 세션 종료
    fun closeSession() {
        simulationJob?.cancel()
        _sessionState.value = _sessionState.value.copy(isClosed = true)
    }

    // 세션 이름 및 시드 변경
    fun updateSessionInfo(sessionName: String, seed: String) {
        val current = _sessionState.value
        _sessionState.value = current.copy(
            sessionName = sessionName.ifBlank { current.sessionName },
            seed = seed.ifBlank { current.seed }
        )
    }

    // 특정 참가자의 이름 변경
    fun updateParticipantName(userId: String, newName: String) {
        if (newName.isBlank()) return
        val current = _sessionState.value
        val updatedParticipants = current.participants.map {
            if (it.userId == userId) it.copy(displayName = newName) else it
        }
        val updatedMyUser = if (current.myUser?.userId == userId) {
            current.myUser.copy(displayName = newName)
        } else {
            current.myUser
        }
        _sessionState.value = current.copy(
            participants = updatedParticipants,
            myUser = updatedMyUser
        )
    }
}
