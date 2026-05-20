package com.sangkon.tdice.logic

import java.util.UUID

enum class DiceType(val sides: Int, val displayName: String) {
    D4(4, "d4"),
    D6(6, "d6"),
    D8(8, "d8"),
    D10(10, "d10"),
    D12(12, "d12"),
    D20(20, "d20"),
    D100(100, "d100")
}

data class RollResult(
    val rollId: String,
    val sessionId: String,
    val userId: String,
    val userName: String,
    val rollIndex: Long,
    val expression: String,
    val rawDice: List<Int>,
    val keptIndices: List<Boolean>,
    val modifier: Int,
    val total: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val seed: String,
    val verificationHash: String
)

class DiceRoller {

    // 식(expression)을 받아 시드와 롤 인덱스에 따라 결정적 주사위를 굴립니다.
    fun roll(
        sessionId: String,
        userId: String,
        userName: String,
        rollIndex: Long,
        expression: String,
        seed: String
    ): RollResult {
        val outcome = DeterministicRng.roll(seed, rollIndex, expression)
        val verificationHash = DeterministicRng.getDerivedSeed(seed, rollIndex, expression).toString()

        return RollResult(
            rollId = UUID.randomUUID().toString(),
            sessionId = sessionId,
            userId = userId,
            userName = userName,
            rollIndex = rollIndex,
            expression = expression,
            rawDice = outcome.rawDice,
            keptIndices = outcome.keptIndices,
            modifier = DiceExpressionParser.parse(expression)?.modifier ?: 0,
            total = outcome.total,
            timestamp = System.currentTimeMillis(),
            seed = seed,
            verificationHash = verificationHash
        )
    }

    // 주어진 결과를 재검증(Verify)하여 원본과 동일한지 여부를 리턴합니다.
    fun verify(result: RollResult): Boolean {
        val outcome = DeterministicRng.roll(result.seed, result.rollIndex, result.expression)
        
        // 총합, 개별 주사위 눈값 및 유지 여부가 정확히 일치하는지 비교
        return outcome.total == result.total &&
                outcome.rawDice == result.rawDice &&
                outcome.keptIndices == result.keptIndices
    }
}
