package com.sangkon.tdice.ui

import android.content.Intent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sangkon.tdice.logic.HapticHelper
import com.sangkon.tdice.logic.RollResult
import com.sangkon.tdice.logic.SessionState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SessionHomeScreen(
    sessionState: SessionState,
    history: List<RollResult>,
    onRollDice: (expression: String) -> RollResult,
    onToggleSimulation: (active: Boolean) -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onSelectRollDetail: (RollResult) -> Unit,
    onNextTurn: () -> Unit
) {
    var selectedTabIndex by remember { mutableStateOf(0) }
    
    // 주사위 상태 관리
    var currentRollResult by remember { mutableStateOf<RollResult?>(null) }
    
    var selectedDiceSides by remember { mutableStateOf(20) }
    var diceCount by remember { mutableStateOf(1) }
    var modifierValue by remember { mutableStateOf(0) }
    var customExpression by remember { mutableStateOf("") }
    var lastUsedExpression by remember { mutableStateOf("") }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val shareSession = {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, "TDice 세션 참가 코드: ${sessionState.sessionId}\n공유 시드: ${sessionState.seed}")
            type = "text/plain"
        }
        context.startActivity(Intent.createChooser(sendIntent, "세션 정보 공유"))
    }

    val triggerRoll = {
        val expr = if (customExpression.isNotBlank()) {
            customExpression.trim()
        } else {
            val base = "${diceCount}d$selectedDiceSides"
            val mod = when {
                modifierValue > 0 -> "+$modifierValue"
                modifierValue < 0 -> "$modifierValue"
                else -> ""
            }
            "$base$mod"
        }
        HapticHelper.triggerRollTick(context)
        val result = onRollDice(expr)
        lastUsedExpression = expr
        currentRollResult = result
    }
    
    val triggerConfirm = {
        currentRollResult = null
        onNextTurn()
    }

    val mainGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF0A071A), Color(0xFF140E2D), Color(0xFF050308))
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = sessionState.sessionName,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable {
                                clipboardManager.setText(AnnotatedString(sessionState.sessionId))
                            }
                        ) {
                            Text(
                                text = "코드: ${sessionState.sessionId}",
                                fontSize = 12.sp,
                                color = Color(0xFF00FFCC)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "코드 복사",
                                tint = Color(0xFF00FFCC).copy(alpha = 0.6f),
                                modifier = Modifier.size(10.dp)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = shareSession) {
                        Icon(Icons.Rounded.Share, contentDescription = "세션 공유", tint = Color.White)
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Rounded.Settings, contentDescription = "설정", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A071A))
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(mainGradient)
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // 탭 바
                TabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = Color.Transparent,
                    contentColor = Color.White,
                    indicator = { tabPositions ->
                        Box(
                            modifier = Modifier
                                .tabIndicatorOffset(tabPositions[selectedTabIndex])
                                .height(3.dp)
                                .background(Color(0xFF00FFCC), RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                        )
                    },
                    divider = { HorizontalDivider(color = Color.White.copy(alpha = 0.1f)) }
                ) {
                    Tab(
                        selected = selectedTabIndex == 0,
                        onClick = { selectedTabIndex = 0 },
                        text = { Text("주사위 굴리기", fontWeight = FontWeight.Bold) },
                        selectedContentColor = Color(0xFF00FFCC),
                        unselectedContentColor = Color.White.copy(alpha = 0.5f)
                    )
                    Tab(
                        selected = selectedTabIndex == 1,
                        onClick = { selectedTabIndex = 1 },
                        text = { Text("세션 로그", fontWeight = FontWeight.Bold) },
                        selectedContentColor = Color(0xFF00FFCC),
                        unselectedContentColor = Color.White.copy(alpha = 0.5f)
                    )
                }

                // 탭 콘텐츠
                if (selectedTabIndex == 0) {
                    // --- 주사위 굴리기 탭 ---
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 16.dp, top = 12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            // 참가자 목록 및 턴 표시
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(bottom = 16.dp)
                            ) {
                                items(sessionState.participants.withIndex().toList()) { (index, participant) ->
                                    val isMyTurn = index == sessionState.currentTurnIndex
                                    val isMe = participant.userId == sessionState.myUser?.userId
                                    
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(
                                                if (isMyTurn) Color(0xFF00FFCC).copy(alpha = 0.2f)
                                                else Color.White.copy(alpha = 0.05f)
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isMyTurn) Color(0xFF00FFCC) else Color.Transparent,
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (participant.role == "host") Color(0xFFFFB300)
                                                        else Color(0xFF00E676)
                                                    )
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = participant.displayName + if (isMe) " (나)" else "",
                                                fontSize = 12.sp,
                                                fontWeight = if (isMyTurn) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isMyTurn) Color(0xFF00FFCC) else Color.White
                                            )
                                        }
                                    }
                                }
                            }

                            // 결과 확인 모드 vs 입력 모드
                            if (currentRollResult != null) {
                                // 굴림 결과 시각화 모드 (8-Bit LED 매트릭스 애니메이션 적용)
                                Spacer(modifier = Modifier.height(24.dp))
                                EightBitDiceVisualizer(rollResult = currentRollResult!!)
                            } else {
                                // 굴림 설정 모드
                                Card(
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f)),
                                    modifier = Modifier.fillMaxWidth(),
                                    border = CardDefaults.outlinedCardBorder().copy(
                                        brush = Brush.radialGradient(
                                            colors = listOf(Color.White.copy(alpha = 0.12f), Color.Transparent)
                                        )
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        // 주사위 개수 및 보정치
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text("주사위 개수", fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f))
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(top = 4.dp)
                                                ) {
                                                    IconButton(onClick = { if (diceCount > 1) diceCount-- }, modifier = Modifier.size(32.dp)) {
                                                        Icon(Icons.Rounded.Remove, contentDescription = "감소", tint = Color.White)
                                                    }
                                                    Text(text = diceCount.toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 12.dp))
                                                    IconButton(onClick = { diceCount++ }, modifier = Modifier.size(32.dp)) {
                                                        Icon(Icons.Rounded.Add, contentDescription = "증가", tint = Color.White)
                                                    }
                                                }
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text("보정치 (Modifier)", fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f))
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(top = 4.dp)
                                                ) {
                                                    IconButton(onClick = { modifierValue-- }, modifier = Modifier.size(32.dp)) {
                                                        Icon(Icons.Rounded.Remove, contentDescription = "감소", tint = Color.White)
                                                    }
                                                    Text(text = if (modifierValue >= 0) "+$modifierValue" else modifierValue.toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (modifierValue != 0) Color(0xFF00FFCC) else Color.White, modifier = Modifier.padding(horizontal = 12.dp))
                                                    IconButton(onClick = { modifierValue++ }, modifier = Modifier.size(32.dp)) {
                                                        Icon(Icons.Rounded.Add, contentDescription = "증가", tint = Color.White)
                                                    }
                                                }
                                            }
                                        }

                                        // 주사위 종류
                                        Column {
                                            Text("주사위 형태 선택", fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f))
                                            Spacer(modifier = Modifier.height(8.dp))
                                            val diceTypes = listOf(4, 6, 8, 10, 12, 20, 100)
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                items(diceTypes) { sides ->
                                                    val isSelected = selectedDiceSides == sides
                                                    Box(
                                                        modifier = Modifier
                                                            .size(width = 54.dp, height = 44.dp)
                                                            .clip(RoundedCornerShape(12.dp))
                                                            .background(if (isSelected) Color(0xFF00FFCC) else Color.White.copy(alpha = 0.05f))
                                                            .clickable {
                                                                selectedDiceSides = sides
                                                                customExpression = ""
                                                            },
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(text = "d$sides", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color(0xFF0A071A) else Color.White)
                                                    }
                                                }
                                            }
                                        }

                                        // 커스텀 식
                                        Column {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Text("텍스트 주사위 식 직접 입력", fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f))
                                                if (lastUsedExpression.isNotBlank()) {
                                                    Text(
                                                        text = "마지막 롤: $lastUsedExpression",
                                                        fontSize = 11.sp,
                                                        color = Color(0xFF00FFCC).copy(alpha = 0.7f),
                                                        modifier = Modifier.clickable { customExpression = lastUsedExpression }
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedTextField(
                                                value = customExpression,
                                                onValueChange = { customExpression = it },
                                                placeholder = { Text("예: 4d6kh3+2") },
                                                singleLine = true,
                                                trailingIcon = {
                                                    if (customExpression.isNotBlank()) {
                                                        IconButton(onClick = { customExpression = "" }) {
                                                            Icon(Icons.Rounded.Close, contentDescription = "지우기", tint = Color.White.copy(alpha = 0.5f))
                                                        }
                                                    }
                                                },
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = Color(0xFF00FFCC),
                                                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White,
                                                    focusedPlaceholderColor = Color.White.copy(alpha = 0.3f),
                                                    unfocusedPlaceholderColor = Color.White.copy(alpha = 0.3f)
                                                ),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 하단 액션 버튼 (굴리기 or 확인)
                        if (currentRollResult != null) {
                            Button(
                                onClick = triggerConfirm,
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF0A071A)),
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(28.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                            ) {
                                Text("확인 (다음 참가자)", fontSize = 16.sp, fontWeight = FontWeight.Black)
                            }
                        } else {
                            val currentShooter = if (sessionState.participants.isNotEmpty()) {
                                sessionState.participants[sessionState.currentTurnIndex % sessionState.participants.size]
                            } else null
                            
                            Button(
                                onClick = triggerRoll,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FFCC), contentColor = Color(0xFF0A071A)),
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(28.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                            ) {
                                Text("${currentShooter?.displayName ?: "Guest"} 주사위 굴리기", fontSize = 16.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                            }
                        }
                    }
                } else {
                    // --- 세션 로그 탭 ---
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.History, contentDescription = null, tint = Color.White.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("실시간 로그 스트림", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            
                            Text(
                                text = "전체 히스토리 보기 >",
                                fontSize = 12.sp,
                                color = Color(0xFF00FFCC),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { onNavigateToHistory() }.padding(6.dp)
                            )
                        }

                        if (history.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxWidth().height(100.dp).clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.02f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("아직 주사위 굴림 기록이 없습니다.", fontSize = 13.sp, color = Color.White.copy(alpha = 0.3f))
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(history) { roll ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color.White.copy(alpha = 0.03f))
                                            .combinedClickable(
                                                onClick = { onSelectRollDetail(roll) },
                                                onLongClick = {
                                                    val verified = sessionState.seed.isNotBlank() && 
                                                            com.sangkon.tdice.logic.DeterministicRng.roll(roll.seed, roll.rollIndex, roll.expression).total == roll.total
                                                    HapticHelper.triggerSuccess(context)
                                                }
                                            )
                                            .padding(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(text = roll.userName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(text = "#${roll.rollIndex}", fontSize = 10.sp, color = Color(0xFF00FFCC), fontWeight = FontWeight.Bold)
                                                }
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = "${roll.expression} -> [${roll.rawDice.joinToString(", ")}]" + if (roll.modifier != 0) " + (${roll.modifier})" else "",
                                                    fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f)
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .size(46.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF00FFCC).copy(alpha = 0.15f))
                                                    .border(1.dp, Color(0xFF00FFCC).copy(alpha = 0.4f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(text = roll.total.toString(), fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFF00FFCC))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
