package com.sangkon.tdice.logic

import kotlin.random.Random

object DeterministicRng {

    // FNV-1a 64-bit 해시 함수 구현
    fun hashStringToLong(input: String): Long {
        var hash = -0x340d631b7bdddcdbL // FNV offset basis
        for (i in 0 until input.length) {
            hash = hash xor input[i].code.toLong()
            hash *= 0x100000001b3L // FNV prime
        }
        return hash
    }

    // 글로벌 시드와 롤 인덱스, 식으로부터 고유 파생 시드 계산
    fun getDerivedSeed(globalSeed: String, rollIndex: Long, expression: String): Long {
        val seedHash = hashStringToLong(globalSeed)
        val uniqueKey = "$seedHash-$rollIndex-$expression"
        return hashStringToLong(uniqueKey)
    }

    // 결정적 롤링 수행
    fun roll(
        globalSeed: String,
        rollIndex: Long,
        expressionStr: String
    ): DeterministicRollOutcome {
        val expr = DiceExpressionParser.parse(expressionStr) ?: DiceExpression(1, 20, null, null, 0)
        val derivedSeed = getDerivedSeed(globalSeed, rollIndex, expressionStr)
        val random = Random(derivedSeed)

        val rawDice = mutableListOf<Int>()
        for (i in 0 until expr.count) {
            val rollValue = random.nextInt(1, expr.sides + 1)
            rawDice.add(rollValue)
        }

        // Keep High / Keep Low 처리
        val keptIndices = BooleanArray(rawDice.size) { true }
        if (expr.keepType != null && expr.keepCount != null && expr.keepCount < rawDice.size) {
            // 인덱스와 값을 함께 페어링하여 정렬
            val indexedValues = rawDice.mapIndexed { index, value -> index to value }
            val sorted = when (expr.keepType) {
                KeepType.KEEP_HIGH -> indexedValues.sortedByDescending { it.second }
                KeepType.KEEP_LOW -> indexedValues.sortedBy { it.second }
            }
            // 유지하지 않을 나머지 값들의 인덱스는 false로 설정
            val keepNum = expr.keepCount
            val discardIndices = sorted.drop(keepNum).map { it.first }.toSet()
            for (index in keptIndices.indices) {
                if (discardIndices.contains(index)) {
                    keptIndices[index] = false
                }
            }
        }

        var sum = 0
        for (i in rawDice.indices) {
            if (keptIndices[i]) {
                sum += rawDice[i]
            }
        }
        val total = sum + expr.modifier

        return DeterministicRollOutcome(
            rawDice = rawDice,
            keptIndices = keptIndices.toList(),
            total = total,
            derivedSeed = derivedSeed
        )
    }
}

data class DeterministicRollOutcome(
    val rawDice: List<Int>,
    val keptIndices: List<Boolean>,
    val total: Int,
    val derivedSeed: Long
)
