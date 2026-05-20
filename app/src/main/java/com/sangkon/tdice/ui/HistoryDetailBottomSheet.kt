package com.sangkon.tdice.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sangkon.tdice.logic.DeterministicRng
import com.sangkon.tdice.logic.HapticHelper
import com.sangkon.tdice.logic.RollResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryDetailBottomSheet(
    roll: RollResult,
    onDismiss: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState()
    
    var isVerifying by remember { mutableStateOf(false) }
    var verificationResult by remember { mutableStateOf<Boolean?>(null) }
    var localRawOutcome by remember { mutableStateOf<List<Int>?>(null) }
    var localDerivedSeed by remember { mutableStateOf<Long?>(null) }

    val sdf = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }

    val triggerVerify = {
        isVerifying = true
        verificationResult = null
        HapticHelper.triggerRollTick(context)
        
        coroutineScope.launch {
            // 주사위 재굴림 시뮬레이션 지연 (아름다운 검증 프로세스 연출)
            delay(800)
            
            // 로컬 결정성 재연산
            val localOutcome = DeterministicRng.roll(roll.seed, roll.rollIndex, roll.expression)
            localRawOutcome = localOutcome.rawDice
            localDerivedSeed = localOutcome.derivedSeed

            // 정합성 매칭 검증
            val isMatch = localOutcome.total == roll.total && 
                         localOutcome.rawDice == roll.rawDice && 
                         localOutcome.keptIndices == roll.keptIndices
            
            verificationResult = isMatch
            isVerifying = false
            
            if (isMatch) {
                HapticHelper.triggerSuccess(context)
            } else {
                HapticHelper.triggerRollTick(context)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0F0C20),
        dragHandle = { BottomSheetDefaults.DragHandle(color = Color.White.copy(alpha = 0.2f)) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 헤더 영역
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "굴림 상세 히스토리",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "롤 일련번호 #${roll.rollIndex}",
                        fontSize = 12.sp,
                        color = Color(0xFF00FFCC),
                        fontWeight = FontWeight.Bold
                    )
                }

                // 총합 표시
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF00FFCC).copy(alpha = 0.12f))
                        .border(2.dp, Color(0xFF00FFCC), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = roll.total.toString(),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF00FFCC)
                    )
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

            // 주 정보 필드들
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                InfoRow(label = "플레이어", value = roll.userName)
                InfoRow(label = "주사위 식", value = roll.expression)
                
                // 개별 주사위 렌더링
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("주사위 결과", fontSize = 13.sp, color = Color.White.copy(alpha = 0.5f))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        roll.rawDice.forEachIndexed { index, value ->
                            val isKept = roll.keptIndices.getOrElse(index) { true }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isKept) Color.White.copy(alpha = 0.08f)
                                        else Color.White.copy(alpha = 0.02f)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = value.toString(),
                                    fontSize = 13.sp,
                                    fontWeight = if (isKept) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isKept) Color.White else Color.White.copy(alpha = 0.2f),
                                    textDecoration = if (isKept) TextDecoration.None else TextDecoration.LineThrough
                                )
                            }
                        }
                        if (roll.modifier != 0) {
                            Text(
                                text = if (roll.modifier > 0) " + ${roll.modifier}" else " - ${-roll.modifier}",
                                fontSize = 13.sp,
                                color = Color(0xFF00FFCC),
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                        }
                    }
                }

                InfoRow(label = "굴린 시각", value = sdf.format(Date(roll.timestamp)))
                InfoRow(label = "공유 RNG 시드", value = roll.seed)
                InfoRow(label = "검증용 해시", value = roll.verificationHash)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 결정성 재검증 컨트롤 영역
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.03f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (verificationResult == null && !isVerifying) {
                        Button(
                            onClick = { triggerVerify() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF00FFCC).copy(alpha = 0.15f),
                                contentColor = Color(0xFF00FFCC)
                            ),
                            border = ButtonDefaults.outlinedButtonBorder().copy(
                                brush = Brush.linearGradient(colors = listOf(Color(0xFF00FFCC), Color.Transparent))
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("시드 기반 정합성 로컬 재검증 수행", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    // 검증 로딩바 연출
                    if (isVerifying) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 12.dp)
                        ) {
                            CircularProgressIndicator(
                                color = Color(0xFF00FFCC),
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "로컬 RNG 시드 파생 및 결정적 재연산 수행 중...",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.5f)
                            )
                        }
                    }

                    // 검증 성공 완료 시 화려한 리포트
                    AnimatedVisibility(visible = verificationResult != null) {
                        val pass = verificationResult ?: false
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = if (pass) Icons.Rounded.CheckCircle else Icons.Rounded.Error,
                                    contentDescription = null,
                                    tint = if (pass) Color(0xFF00E676) else Color.Red,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (pass) "검증 성공: 100% 동일성 통과" else "검증 실패: 데이터 불일치 감지",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (pass) Color(0xFF00E676) else Color.Red
                                )
                            }
                            
                            if (pass) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = 0.02f))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "연산 데이터 검증 기록:",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.3f),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "• 파생 시드(Long): ${localDerivedSeed ?: 0}",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.5f)
                                    )
                                    Text(
                                        text = "• 로컬 산출 주사위값: [${localRawOutcome?.joinToString(", ") ?: ""}]",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.5f)
                                    )
                                    Text(
                                        text = "• 정합성 판정: PASS (공정하고 투명한 RNG 난수임이 증명됨)",
                                        fontSize = 11.sp,
                                        color = Color(0xFF00E676).copy(alpha = 0.9f),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = Color.White.copy(alpha = 0.5f)
        )
        Text(
            text = value,
            fontSize = 13.sp,
            color = Color.White,
            fontWeight = FontWeight.Medium
        )
    }
}
