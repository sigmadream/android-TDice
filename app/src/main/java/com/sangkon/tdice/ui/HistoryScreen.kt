package com.sangkon.tdice.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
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
import com.sangkon.tdice.logic.RollResult
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.text.style.TextDecoration

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    history: List<RollResult>,
    participants: List<String>, // 필터링용 사용자 이름 목록
    onNavigateBack: () -> Unit,
    onSelectRoll: (RollResult) -> Unit
) {
    var isSortLatest by remember { mutableStateOf(true) } // 최신순 기본
    var selectedUserFilter by remember { mutableStateOf("전체") }
    var expressionFilter by remember { mutableStateOf("") }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val timeFormat = remember { SimpleDateFormat("MM-dd HH:mm:ss", Locale.getDefault()) }

    // 1. 필터링 및 정렬 처리
    val filteredHistory = remember(history, selectedUserFilter, expressionFilter, isSortLatest) {
        var list = history.filter { roll ->
            val matchesUser = selectedUserFilter == "전체" || roll.userName == selectedUserFilter
            val matchesExpr = expressionFilter.isBlank() || roll.expression.contains(expressionFilter, ignoreCase = true)
            matchesUser && matchesExpr
        }
        
        list = if (isSortLatest) {
            list.sortedByDescending { it.rollIndex }
        } else {
            list.sortedBy { it.rollIndex }
        }
        
        list
    }

    // CSV 내보내기 로직
    val exportToCsv = {
        if (history.isEmpty()) {
            Toast.makeText(context, "기록이 없어 내보낼 수 없습니다.", Toast.LENGTH_SHORT).show()
        } else {
            val csvBuilder = StringBuilder()
            csvBuilder.append("rollIndex,userName,expression,rawDice,modifier,total,timestamp,seed,verificationHash\n")
            history.forEach { r ->
                val rawDiceStr = "[${r.rawDice.joinToString("; ")}]"
                csvBuilder.append("${r.rollIndex},\"${r.userName}\",\"${r.expression}\",\"$rawDiceStr\",${r.modifier},${r.total},${r.timestamp},\"${r.seed}\",\"${r.verificationHash}\"\n")
            }
            clipboardManager.setText(AnnotatedString(csvBuilder.toString()))
            Toast.makeText(context, "전체 로그가 CSV 포맷으로 클립보드에 복사되었습니다.", Toast.LENGTH_LONG).show()
        }
    }

    val screenGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF0A071A), Color(0xFF0D0A24), Color(0xFF040306))
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "세션 히스토리 전체보기",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "뒤로가기", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { exportToCsv() }) {
                        Icon(Icons.Rounded.Download, contentDescription = "CSV 내보내기", tint = Color(0xFF00FFCC))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A071A))
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(screenGradient)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 필터 조작 영역
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.03f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 정렬 및 주사위 식 필터 인풋
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 정렬 토글
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.05f))
                                    .clickable { isSortLatest = !isSortLatest }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isSortLatest) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                                    contentDescription = null,
                                    tint = Color(0xFF00FFCC),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isSortLatest) "최신순 정렬" else "오래된순 정렬",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            // 식 간편 검색 입력
                            OutlinedTextField(
                                value = expressionFilter,
                                onValueChange = { expressionFilter = it },
                                placeholder = { Text("식 필터 (예: d6)") },
                                singleLine = true,
                                trailingIcon = {
                                    if (expressionFilter.isNotBlank()) {
                                        IconButton(onClick = { expressionFilter = "" }) {
                                            Icon(Icons.Rounded.Close, contentDescription = "초기화", modifier = Modifier.size(16.dp), tint = Color.White)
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
                                modifier = Modifier
                                    .width(160.dp)
                                    .height(48.dp)
                            )
                        }

                        // 유저별 필터 칩 가로 스크롤
                        Column {
                            Text("플레이어 필터", fontSize = 11.sp, color = Color.White.copy(alpha = 0.4f))
                            Spacer(modifier = Modifier.height(6.dp))
                            val filterOptions = listOf("전체") + participants
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(filterOptions) { userOpt ->
                                    val isSelected = selectedUserFilter == userOpt
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (isSelected) Color(0xFF00FFCC)
                                                else Color.White.copy(alpha = 0.05f)
                                            )
                                            .clickable { selectedUserFilter = userOpt }
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = userOpt,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color(0xFF0A071A) else Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 히스토리 본문 리스트
                if (filteredHistory.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "필터 조건에 부합하는 주사위 롤 로그가 없습니다.",
                            color = Color.White.copy(alpha = 0.3f),
                            fontSize = 13.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(filteredHistory) { roll ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectRoll(roll) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = roll.userName,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                            Text(
                                                text = "#${roll.rollIndex}",
                                                fontSize = 11.sp,
                                                color = Color(0xFF00FFCC),
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = timeFormat.format(Date(roll.timestamp)),
                                                fontSize = 10.sp,
                                                color = Color.White.copy(alpha = 0.3f)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))
                                        
                                        // 주사위 굴림 개별 정보
                                        val diceResultDetails = roll.rawDice.mapIndexed { index, value ->
                                            val isKept = roll.keptIndices.getOrElse(index) { true }
                                            value to isKept
                                        }
                                        
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "${roll.expression} -> [",
                                                fontSize = 12.sp,
                                                color = Color.White.copy(alpha = 0.5f)
                                            )
                                            // 개별 주사위 렌더링 (버려진 주사위는 회색 취소선)
                                            diceResultDetails.forEachIndexed { i, pair ->
                                                val (valNum, isKept) = pair
                                                Text(
                                                    text = valNum.toString(),
                                                    fontSize = 12.sp,
                                                    fontWeight = if (isKept) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isKept) Color.White else Color.White.copy(alpha = 0.2f),
                                                    textDecoration = if (isKept) TextDecoration.None else TextDecoration.LineThrough
                                                )
                                                if (i < diceResultDetails.size - 1) {
                                                    Text(
                                                        text = ", ",
                                                        fontSize = 12.sp,
                                                        color = Color.White.copy(alpha = 0.4f)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "]" + if (roll.modifier != 0) " + (${roll.modifier})" else "",
                                                fontSize = 12.sp,
                                                color = Color.White.copy(alpha = 0.5f)
                                            )
                                        }
                                    }

                                    // 결과 총합 뱃지
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF00FFCC).copy(alpha = 0.15f))
                                            .border(1.dp, Color(0xFF00FFCC).copy(alpha = 0.3f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = roll.total.toString(),
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF00FFCC)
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
}
