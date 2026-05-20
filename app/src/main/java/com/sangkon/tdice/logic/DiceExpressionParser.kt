package com.sangkon.tdice.logic

import java.util.regex.Pattern

enum class KeepType {
    KEEP_HIGH,
    KEEP_LOW
}

data class DiceExpression(
    val count: Int,
    val sides: Int,
    val keepType: KeepType?,
    val keepCount: Int?,
    val modifier: Int
)

object DiceExpressionParser {
    private val pattern = Pattern.compile("^(\\d+)?d(\\d+)(?:(kh|kl)(\\d+))?(?:([+-]\\d+))?$", Pattern.CASE_INSENSITIVE)

    fun parse(expr: String): DiceExpression? {
        val cleaned = expr.replace("\\s+".toRegex(), "")
        val matcher = pattern.matcher(cleaned)
        
        if (!matcher.matches()) {
            return null
        }

        try {
            val countStr = matcher.group(1)
            val count = if (countStr.isNullOrEmpty()) 1 else countStr.toInt()

            val sidesStr = matcher.group(2)
            val sides = sidesStr!!.toInt()

            val keepStr = matcher.group(3)
            val keepCountStr = matcher.group(4)
            val keepType = when {
                keepStr.equals("kh", ignoreCase = true) -> KeepType.KEEP_HIGH
                keepStr.equals("kl", ignoreCase = true) -> KeepType.KEEP_LOW
                else -> null
            }
            val keepCount = keepCountStr?.toInt()

            val modifierStr = matcher.group(5)
            val modifier = if (modifierStr.isNullOrEmpty()) 0 else modifierStr.toInt()

            // 주사위 개수나 면 수가 0 이하인 경우는 파싱 실패 처리
            if (count <= 0 || sides <= 0) {
                return null
            }

            // 유지 개수가 존재할 때, 주사위 개수보다 많은 경우는 파싱 실패 또는 보정 처리
            if (keepCount != null && (keepCount <= 0 || keepCount > count)) {
                return null
            }

            return DiceExpression(
                count = count,
                sides = sides,
                keepType = keepType,
                keepCount = keepCount,
                modifier = modifier
            )
        } catch (e: Exception) {
            return null
        }
    }
}
