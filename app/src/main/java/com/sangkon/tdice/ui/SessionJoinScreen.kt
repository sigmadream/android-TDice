package com.sangkon.tdice.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NavigateNext
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionJoinScreen(
    onCreateSession: (name: String, seed: String, nickname: String) -> Unit,
    onJoinSession: (code: String, nickname: String) -> Unit
) {
    var isCreateMode by remember { mutableStateOf(true) }
    
    // 생성 입력값
    var sessionName by remember { mutableStateOf("") }
    var seedStr by remember { mutableStateOf("") }
    
    // 참가 입력값
    var sessionCode by remember { mutableStateOf("") }
    
    // 공통 입력값
    var nickname by remember { mutableStateOf("") }
    
    var showHelp by remember { mutableStateOf(false) }

    val gradientBackground = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F0C20), // 짙은 우주빛 남색
            Color(0xFF15102A),
            Color(0xFF06040A)  // 거의 검은색에 가까운 심해색
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradientBackground)
            .windowInsetsPadding(WindowInsets.safeContent)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 타이틀 헤더 영역
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 28.dp)
            ) {
                Text(
                    text = "T-DICE",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 4.sp,
                    color = Color(0xFF00FFCC) // 활기찬 네온 청록색
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Deterministic TRPG Seed Session",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.5f),
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 모드 선택 탭 (생성 / 참가)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isCreateMode) Color(0xFF00FFCC) else Color.Transparent)
                        .clickable { isCreateMode = true },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "세션 생성",
                        fontWeight = FontWeight.Bold,
                        color = if (isCreateMode) Color(0xFF0A071A) else Color.White
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (!isCreateMode) Color(0xFF00FFCC) else Color.Transparent)
                        .clickable { isCreateMode = false },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "세션 참가",
                        fontWeight = FontWeight.Bold,
                        color = if (!isCreateMode) Color(0xFF0A071A) else Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 폼 카드
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.04f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.15f), Color.Transparent)
                    )
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = if (isCreateMode) "새로운 캠페인 세션 생성" else "캠페인 세션 참가",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    // 닉네임 입력 (공통)
                    OutlinedTextField(
                        value = nickname,
                        onValueChange = { nickname = it },
                        label = { Text("본인 닉네임") },
                        placeholder = { Text("예: 마법사 앨리스") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF00FFCC),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedLabelColor = Color(0xFF00FFCC),
                            unfocusedLabelColor = Color.White.copy(alpha = 0.4f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (isCreateMode) {
                        // 세션 이름
                        OutlinedTextField(
                            value = sessionName,
                            onValueChange = { sessionName = it },
                            label = { Text("세션 이름") },
                            placeholder = { Text("예: 드래곤의 둥지 밤샘파티") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF00FFCC),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedLabelColor = Color(0xFF00FFCC),
                                unfocusedLabelColor = Color.White.copy(alpha = 0.4f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // 시드 문자열 (RNG Seed)
                        OutlinedTextField(
                            value = seedStr,
                            onValueChange = { seedStr = it },
                            label = { Text("공유 RNG 시드 문자열 (선택)") },
                            placeholder = { Text("예: DRAGON_SOUL_99") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF00FFCC),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedLabelColor = Color(0xFF00FFCC),
                                unfocusedLabelColor = Color.White.copy(alpha = 0.4f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        // 세션 코드 입력
                        OutlinedTextField(
                            value = sessionCode,
                            onValueChange = { sessionCode = it },
                            label = { Text("세션 참가 코드 (8자리)") },
                            placeholder = { Text("예: ABCD-1234") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF00FFCC),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedLabelColor = Color(0xFF00FFCC),
                                unfocusedLabelColor = Color.White.copy(alpha = 0.4f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 진입/생성 버튼
                    Button(
                        onClick = {
                            if (nickname.isNotBlank()) {
                                if (isCreateMode) {
                                    val name = sessionName.ifBlank { "새 TRPG 세션" }
                                    onCreateSession(name, seedStr, nickname)
                                } else {
                                    if (sessionCode.isNotBlank()) {
                                        onJoinSession(sessionCode, nickname)
                                    }
                                }
                            }
                        },
                        enabled = nickname.isNotBlank() && (isCreateMode || sessionCode.isNotBlank()),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00FFCC),
                            disabledContainerColor = Color.White.copy(alpha = 0.1f),
                            contentColor = Color(0xFF0A071A),
                            disabledContentColor = Color.White.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(27.dp)
                    ) {
                        Text(
                            text = if (isCreateMode) "새로운 캠페인 시작하기" else "세션 입장하기",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Icon(
                            imageVector = Icons.Rounded.NavigateNext,
                            contentDescription = null,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
            }

            // 시드 기반 RNG 도움말 영역
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showHelp = !showHelp }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HelpOutline,
                        contentDescription = null,
                        tint = Color(0xFF00FFCC).copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "시드(Seed) 기반 주사위 시스템이란 무엇인가요?",
                        fontSize = 13.sp,
                        color = Color(0xFF00FFCC).copy(alpha = 0.7f)
                    )
                }

                AnimatedVisibility(visible = showHelp) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White.copy(alpha = 0.02f)
                        ),
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.4f),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "동일한 시드(Seed)와 주사위를 굴린 순서(롤 인덱스)만 있으면, 전 세계 어떤 기기에서든 100% 동일한 난수 결과를 재현하여 검증할 수 있습니다. GM과 플레이어가 동일한 시드를 공유하여 굴림의 공정성을 완벽하게 증명하고 재현 검토할 수 있는 투명한 TRPG 보조 시스템입니다.",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.5f),
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
