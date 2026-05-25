package com.sangkon.tdice.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sangkon.tdice.logic.RollResult
import kotlinx.coroutines.delay
import kotlin.random.Random

// 3x5 Pixel Font for numbers 0-9
private val PIXEL_FONT = arrayOf(
    arrayOf(1,1,1, 1,0,1, 1,0,1, 1,0,1, 1,1,1), // 0
    arrayOf(0,1,0, 1,1,0, 0,1,0, 0,1,0, 1,1,1), // 1
    arrayOf(1,1,1, 0,0,1, 1,1,1, 1,0,0, 1,1,1), // 2
    arrayOf(1,1,1, 0,0,1, 1,1,1, 0,0,1, 1,1,1), // 3
    arrayOf(1,0,1, 1,0,1, 1,1,1, 0,0,1, 0,0,1), // 4
    arrayOf(1,1,1, 1,0,0, 1,1,1, 0,0,1, 1,1,1), // 5
    arrayOf(1,1,1, 1,0,0, 1,1,1, 1,0,1, 1,1,1), // 6
    arrayOf(1,1,1, 0,0,1, 0,1,0, 0,1,0, 0,1,0), // 7
    arrayOf(1,1,1, 1,0,1, 1,1,1, 1,0,1, 1,1,1), // 8
    arrayOf(1,1,1, 1,0,1, 1,1,1, 0,0,1, 1,1,1)  // 9
)

@Composable
fun EightBitDiceVisualizer(
    rollResult: RollResult,
    modifier: Modifier = Modifier
) {
    var isAnimating by remember { mutableStateOf(true) }
    var noiseState by remember { mutableStateOf(0) }

    // 회전하는 무지개 그라데이션
    val infiniteTransition = rememberInfiniteTransition(label = "rainbow")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rainbowRotation"
    )

    // 애니메이션 1초 실행
    LaunchedEffect(rollResult.rollId) {
        isAnimating = true
        val duration = 1000L
        val interval = 80L
        val loops = (duration / interval).toInt()
        
        for (i in 0 until loops) {
            delay(interval)
            noiseState++
        }
        isAnimating = false
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 개별 주사위 8-Bit 시각화
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            items(rollResult.rawDice.withIndex().toList()) { (index, value) ->
                val isKept = rollResult.keptIndices.getOrElse(index) { true }
                val alpha = if (isKept) 1f else 0.3f

                Box(
                    modifier = Modifier.size(176.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EightBitDiceCanvas(
                        value = value,
                        isAnimating = isAnimating,
                        noiseState = noiseState,
                        rotation = rotation,
                        alpha = alpha
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // 최종 총합 영역
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF0A071A).copy(alpha = 0.5f))
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Text(
                text = "최종 결과 : ",
                fontSize = 18.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
            
            val totalText = if (isAnimating) "???" else rollResult.total.toString()
            
            Text(
                text = totalText,
                fontFamily = FontFamily.Monospace,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF00FFCC)
            )
        }
    }
}

@Composable
fun EightBitDiceCanvas(
    value: Int,
    isAnimating: Boolean,
    noiseState: Int,
    rotation: Float,
    alpha: Float
) {
    // 16x16 grid
    val gridSize = 16
    val borderThickness = 2
    val innerStart = borderThickness
    val innerEnd = gridSize - borderThickness

    val rainbowColors = listOf(
        Color.Red, Color.Magenta, Color.Blue, Color.Cyan, Color.Green, Color.Yellow, Color.Red
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val cellSize = size.width / gridSize
        val diceColor = Color(0xFF00FFCC).copy(alpha = alpha)

        // 1. 테두리 그리기 (무지개색 정적 유지)
        val sweepGradient = Brush.sweepGradient(rainbowColors, center = center)
        for (x in 0 until gridSize) {
            for (y in 0 until gridSize) {
                // 모서리 둥글게 깎기 (간단히 모서리 픽셀 1~2칸 제외)
                val isCorner = (x == 0 && y == 0) || (x == 0 && y == gridSize - 1) ||
                        (x == gridSize - 1 && y == 0) || (x == gridSize - 1 && y == gridSize - 1) ||
                        (x == 0 && y == 1) || (x == 1 && y == 0) ||
                        (x == 0 && y == gridSize - 2) || (x == 1 && y == gridSize - 1) ||
                        (x == gridSize - 1 && y == 1) || (x == gridSize - 2 && y == 0) ||
                        (x == gridSize - 1 && y == gridSize - 2) || (x == gridSize - 2 && y == gridSize - 1)
                        
                val isBorder = (x < borderThickness || x >= gridSize - borderThickness || 
                               y < borderThickness || y >= gridSize - borderThickness)

                if (isBorder && !isCorner) {
                    drawRect(
                        brush = sweepGradient,
                        topLeft = Offset(x * cellSize, y * cellSize),
                        size = Size(cellSize * 0.85f, cellSize * 0.85f),
                        alpha = alpha
                    )
                }
            }
        }

        // 2. 내부 픽셀 스크린 그리기
        val random = Random(noiseState + value + 100)
        
        if (isAnimating) {
            // 노이즈 파티클 (랜덤 위치에 픽셀 켜기)
            for (x in innerStart until innerEnd) {
                for (y in innerStart until innerEnd) {
                    if (random.nextFloat() > 0.6f) {
                        // 빨간색, 자주색 등의 테마색을 섞어 랜덤 효과
                        val color = if (random.nextFloat() > 0.5f) diceColor else Color.Magenta.copy(alpha = alpha)
                        drawRect(
                            color = color,
                            topLeft = Offset(x * cellSize, y * cellSize),
                            size = Size(cellSize * 0.85f, cellSize * 0.85f)
                        )
                    }
                }
            }
        } else {
            // 결과 픽셀 그리기
            if (value in 1..9) {
                // 점(Pip) 형태로 그리기
                drawPips(value, cellSize, diceColor, innerStart, innerEnd)
            } else {
                // 10 이상: 픽셀 폰트로 숫자 그리기
                drawNumber(value, cellSize, diceColor, innerStart, innerEnd)
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPips(
    value: Int, 
    cellSize: Float, 
    color: Color,
    innerStart: Int,
    innerEnd: Int
) {
    // 12x12 inner screen
    // Pip 크기: 2x2 픽셀 블록
    val drawPip = { cx: Int, cy: Int ->
        for(px in cx..cx+1) {
            for(py in cy..cy+1) {
                drawRect(
                    color = color,
                    topLeft = Offset((innerStart + px) * cellSize, (innerStart + py) * cellSize),
                    size = Size(cellSize * 0.85f, cellSize * 0.85f)
                )
            }
        }
    }

    val tl = Pair(1, 1)
    val tr = Pair(9, 1)
    val ml = Pair(1, 5)
    val mr = Pair(9, 5)
    val bl = Pair(1, 9)
    val br = Pair(9, 9)
    val center = Pair(5, 5)
    val topCenter = Pair(5, 1)
    val bottomCenter = Pair(5, 9)

    val positions = mutableListOf<Pair<Int, Int>>()
    
    when (value) {
        1 -> positions.add(center)
        2 -> { positions.add(tl); positions.add(br) }
        3 -> { positions.add(tl); positions.add(center); positions.add(br) }
        4 -> { positions.add(tl); positions.add(tr); positions.add(bl); positions.add(br) }
        5 -> { positions.add(tl); positions.add(tr); positions.add(center); positions.add(bl); positions.add(br) }
        6 -> { positions.add(tl); positions.add(ml); positions.add(bl); positions.add(tr); positions.add(mr); positions.add(br) }
        7 -> { positions.add(tl); positions.add(ml); positions.add(bl); positions.add(center); positions.add(tr); positions.add(mr); positions.add(br) }
        8 -> { positions.add(tl); positions.add(ml); positions.add(bl); positions.add(topCenter); positions.add(bottomCenter); positions.add(tr); positions.add(mr); positions.add(br) }
        9 -> { positions.add(tl); positions.add(ml); positions.add(bl); positions.add(topCenter); positions.add(center); positions.add(bottomCenter); positions.add(tr); positions.add(mr); positions.add(br) }
    }

    positions.forEach { (x, y) -> drawPip(x, y) }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawNumber(
    value: Int, 
    cellSize: Float, 
    color: Color,
    innerStart: Int,
    innerEnd: Int
) {
    val digits = value.toString().map { it.toString().toInt() }
    val fontWidth = 3
    val fontHeight = 5
    val spacing = 1
    
    val totalWidth = digits.size * fontWidth + (digits.size - 1) * spacing
    val startX = innerStart + (12 - totalWidth) / 2
    val startY = innerStart + (12 - fontHeight) / 2

    var currentX = startX
    
    for (digit in digits) {
        val mask = PIXEL_FONT[digit]
        for (y in 0 until fontHeight) {
            for (x in 0 until fontWidth) {
                if (mask[y * fontWidth + x] == 1) {
                    drawRect(
                        color = color,
                        topLeft = Offset((currentX + x) * cellSize, (startY + y) * cellSize),
                        size = Size(cellSize * 0.85f, cellSize * 0.85f)
                    )
                }
            }
        }
        currentX += fontWidth + spacing
    }
}
