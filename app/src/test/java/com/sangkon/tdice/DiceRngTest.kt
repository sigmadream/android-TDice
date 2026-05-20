package com.sangkon.tdice

import com.sangkon.tdice.logic.DiceExpressionParser
import com.sangkon.tdice.logic.DeterministicRng
import com.sangkon.tdice.logic.KeepType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class DiceRngTest {

    @Test
    fun testDiceExpressionParser() {
        // 기본 굴림 테스트
        val expr1 = DiceExpressionParser.parse("2d6")
        assertNotNull(expr1)
        assertEquals(2, expr1!!.count)
        assertEquals(6, expr1.sides)
        assertNull(expr1.keepType)
        assertEquals(0, expr1.modifier)

        // 가산치 테스트
        val expr2 = DiceExpressionParser.parse("1d20+5")
        assertNotNull(expr2)
        assertEquals(1, expr2!!.count)
        assertEquals(20, expr2.sides)
        assertEquals(5, expr2.modifier)

        // 감산치 및 공백 제거 테스트
        val expr3 = DiceExpressionParser.parse(" 3d10 - 2 ")
        assertNotNull(expr3)
        assertEquals(3, expr3!!.count)
        assertEquals(10, expr3.sides)
        assertEquals(-2, expr3.modifier)

        // Keep High 테스트
        val expr4 = DiceExpressionParser.parse("4d6kh3")
        assertNotNull(expr4)
        assertEquals(4, expr4!!.count)
        assertEquals(6, expr4.sides)
        assertEquals(KeepType.KEEP_HIGH, expr4.keepType)
        assertEquals(3, expr4.keepCount)
        assertEquals(0, expr4.modifier)

        // Keep Low 테스트 및 가산치 복합 테스트
        val expr5 = DiceExpressionParser.parse("2d10kl1+3")
        assertNotNull(expr5)
        assertEquals(2, expr5!!.count)
        assertEquals(10, expr5.sides)
        assertEquals(KeepType.KEEP_LOW, expr5.keepType)
        assertEquals(1, expr5.keepCount)
        assertEquals(3, expr5.modifier)

        // 잘못된 식 테스트
        assertNull(DiceExpressionParser.parse("invalid"))
        assertNull(DiceExpressionParser.parse("2d"))
        assertNull(DiceExpressionParser.parse("d"))
        assertNull(DiceExpressionParser.parse("4d6kh5")) // 주사위 개수보다 많은 수 유지 불가
    }

    @Test
    fun testDeterministicRngReproducibility() {
        val globalSeed = "ADVENTURE_2026"
        val rollIndex = 42L
        val expression = "4d6kh3+2"

        // 첫 번째 실행
        val outcome1 = DeterministicRng.roll(globalSeed, rollIndex, expression)

        // 두 번째 실행 (완전히 새로운 연산이지만 동일 조건)
        val outcome2 = DeterministicRng.roll(globalSeed, rollIndex, expression)

        // 세 번째 실행 (다른 시드)
        val outcomeDifferentSeed = DeterministicRng.roll("DIFFERENT_SEED", rollIndex, expression)

        // 네 번째 실행 (다른 롤 인덱스)
        val outcomeDifferentIndex = DeterministicRng.roll(globalSeed, 99L, expression)

        // 결과 비교 - 동일 조건 시 재현성 검증
        assertEquals(outcome1.rawDice, outcome2.rawDice)
        assertEquals(outcome1.keptIndices, outcome2.keptIndices)
        assertEquals(outcome1.total, outcome2.total)
        assertEquals(outcome1.derivedSeed, outcome2.derivedSeed)

        // 다른 조건 시 다른 결과가 나오는지 검증 (확률적으로 매우 다름)
        assertNotEquals(outcome1.derivedSeed, outcomeDifferentSeed.derivedSeed)
        assertNotEquals(outcome1.derivedSeed, outcomeDifferentIndex.derivedSeed)
    }
}
