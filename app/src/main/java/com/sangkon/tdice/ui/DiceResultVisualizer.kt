package com.sangkon.tdice.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sangkon.tdice.logic.RollResult
import kotlin.math.ceil
import kotlin.math.sqrt

@Composable
fun DiceResultVisualizer(
    rollResult: RollResult,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 개별 주사위 시각화
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            items(rollResult.rawDice.withIndex().toList()) { (index, value) ->
                val isKept = rollResult.keptIndices.getOrElse(index) { true }
                DotSquareDice(
                    value = value,
                    isKept = isKept
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 최종 총합 (숫자로도 알려줘)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF00FFCC).copy(alpha = 0.15f))
                .border(1.dp, Color(0xFF00FFCC).copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Text(
                text = "최종 결과 : ",
                fontSize = 18.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
            Text(
                text = rollResult.total.toString(),
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF00FFCC)
            )
        }
    }
}

@Composable
fun DotSquareDice(value: Int, isKept: Boolean = true) {
    val alpha = if (isKept) 1f else 0.3f
    val diceColor = Color(0xFF00FFCC).copy(alpha = alpha)
    
    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.05f * alpha))
            .border(2.dp, diceColor.copy(alpha = 0.5f * alpha), RoundedCornerShape(12.dp))
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        // 점(Dot)들을 그리드 형태로 배치
        val dotsCount = value.coerceIn(1, 100)
        val cols = ceil(sqrt(dotsCount.toDouble())).toInt().coerceAtLeast(1)
        
        Column(
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            val rows = ceil(dotsCount.toDouble() / cols).toInt()
            var currentDot = 0
            
            for (r in 0 until rows) {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    for (c in 0 until cols) {
                        if (currentDot < dotsCount) {
                            Box(
                                modifier = Modifier
                                    .size(if (dotsCount > 9) 3.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(diceColor)
                            )
                            currentDot++
                        } else {
                            Spacer(modifier = Modifier.size(if (dotsCount > 9) 3.dp else 6.dp))
                        }
                    }
                }
            }
        }
        
        // 중앙에 숫자 병기
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color(0xFF0A071A).copy(alpha = 0.75f))
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = value.toString(),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = diceColor
            )
        }
    }
}
