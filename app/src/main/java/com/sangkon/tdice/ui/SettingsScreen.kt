package com.sangkon.tdice.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sangkon.tdice.logic.HapticHelper
import com.sangkon.tdice.logic.SessionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    sessionState: SessionState,
    onToggleSimulation: (Boolean) -> Unit,
    onNavigateBack: () -> Unit,
    onUpdateSessionInfo: (String, String) -> Unit,
    onUpdateParticipantName: (String, String) -> Unit
) {
    var isHapticEnabled by remember { mutableStateOf(true) }
    
    // Session Info State
    var editSessionName by remember { mutableStateOf(sessionState.sessionName) }
    var editSeed by remember { mutableStateOf(sessionState.seed) }

    val context = LocalContext.current

    val saveSessionInfo = {
        onUpdateSessionInfo(editSessionName, editSeed)
        HapticHelper.triggerSuccess(context)
        Toast.makeText(context, "세션 정보가 저장되었습니다.", Toast.LENGTH_SHORT).show()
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
                        text = "세션 설정",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "뒤로가기", tint = Color.White)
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
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                // 1. 세션 기본 설정 영역
                Text(
                    text = "세션 기본 정보",
                    fontSize = 14.sp,
                    color = Color(0xFF00FFCC),
                    fontWeight = FontWeight.Bold
                )
                
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.03f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("세션 이름", fontSize = 13.sp, color = Color.White.copy(alpha = 0.5f))
                            OutlinedTextField(
                                value = editSessionName,
                                onValueChange = { editSessionName = it },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF00FFCC),
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("시드 (Seed)", fontSize = 13.sp, color = Color.White.copy(alpha = 0.5f))
                            OutlinedTextField(
                                value = editSeed,
                                onValueChange = { editSeed = it },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF00FFCC),
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        
                        Button(
                            onClick = { saveSessionInfo() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF00FFCC),
                                contentColor = Color(0xFF0A071A)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("적용", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // 2. 참가자 이름 수정 영역
                Text(
                    text = "참가자 목록 관리",
                    fontSize = 14.sp,
                    color = Color(0xFF00FFCC),
                    fontWeight = FontWeight.Bold
                )

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.03f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        sessionState.participants.forEach { participant ->
                            ParticipantEditItem(
                                participant = participant,
                                onSave = { newName ->
                                    onUpdateParticipantName(participant.userId, newName)
                                    HapticHelper.triggerSuccess(context)
                                    Toast.makeText(context, "이름이 변경되었습니다.", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }

                // 3. 앱 조작 피드백 설정
                Text(
                    text = "동작 피드백 설정",
                    fontSize = 14.sp,
                    color = Color(0xFF00FFCC),
                    fontWeight = FontWeight.Bold
                )

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.03f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("햅틱 진동 피드백", fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(
                                    "주사위를 굴리거나 성공 시 미세 진동 효과",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.4f)
                                )
                            }
                            Switch(
                                checked = isHapticEnabled,
                                onCheckedChange = { 
                                    isHapticEnabled = it 
                                    if (it) HapticHelper.triggerRollTick(context)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF0A071A),
                                    checkedTrackColor = Color(0xFF00FFCC),
                                    uncheckedThumbColor = Color.White.copy(alpha = 0.5f),
                                    uncheckedTrackColor = Color.White.copy(alpha = 0.1f)
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun ParticipantEditItem(participant: com.sangkon.tdice.logic.Participant, onSave: (String) -> Unit) {
    var editName by remember { mutableStateOf(participant.displayName) }
    
    // Update local state if it changes from outside
    LaunchedEffect(participant.displayName) {
        editName = participant.displayName
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = editName,
            onValueChange = { editName = it },
            singleLine = true,
            label = { Text(if (participant.role == "host") "Host" else "Player", color = Color.White.copy(alpha = 0.4f), fontSize = 10.sp) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF00FFCC),
                unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier.weight(1f)
        )
        
        Button(
            onClick = { onSave(editName) },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White.copy(alpha = 0.1f),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            Text("저장", fontWeight = FontWeight.Bold)
        }
    }
}
