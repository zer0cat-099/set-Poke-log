package com.example.setpokelog.ui.main

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

internal data class MatchUiState(
    val photoUri: Uri?,
    val caption: String,
    val hasPokemon: Boolean,
    val imageUrl: String?,
    val koreanName: String?,
    val finding: Boolean,
    val matchError: String?,
    val hasLocation: Boolean,
    val checkingLocation: Boolean,
    val locationMessage: String?,
    val saving: Boolean,
    val saveFailed: Boolean
)

@Composable
internal fun MatchScreen(
    state: MatchUiState,
    onBack: () -> Unit,
    onImageError: () -> Unit,
    onRetryMatch: () -> Unit,
    onRetryName: () -> Unit,
    onRematch: () -> Unit,
    onCaptionChange: (String) -> Unit,
    onSave: () -> Unit
) {
    val frame = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(16.dp))
    val green = Color(0xFF507659)
    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, enabled = !state.saving) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "뒤로 가기")
            }
            Text("새로운 만남", style = MaterialTheme.typography.titleLarge)
        }
        AsyncImage(
            model = state.photoUri,
            contentDescription = "선택한 사진 미리보기",
            contentScale = ContentScale.Crop,
            modifier = frame
        )
        Box(
            frame.background(Color.White).border(1.dp, Color(0xFFF0F0EE), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (state.hasPokemon) {
                AsyncImage(
                    model = state.imageUrl,
                    contentDescription = state.koreanName ?: "포켓몬",
                    modifier = Modifier.fillMaxSize(),
                    onError = { onImageError() }
                )
            } else if (state.finding) {
                CircularProgressIndicator(color = green)
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.matchError ?: "포켓몬을 찾지 못했어요.")
                    TextButton(enabled = !state.saving, onClick = onRetryMatch) { Text("다시 시도") }
                }
            }
        }
        if (state.hasPokemon) {
            if (state.koreanName != null) {
                Text(state.koreanName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            } else if (state.finding) {
                Text("한글 이름을 불러오는 중…")
            } else {
                TextButton(onClick = onRetryName) {
                    Text("한글 이름 다시 불러오기")
                }
            }
            OutlinedButton(
                onClick = onRematch,
                enabled = !state.saving && !state.finding,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = green)
            ) {
                Text("포켓몬 다시 고르기")
            }
            TextField(
                value = state.caption,
                onValueChange = onCaptionChange,
                placeholder = { Text("오늘의 추억을 남겨주세요.") },
                singleLine = true,
                enabled = !state.saving,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF0EFE8),
                    unfocusedContainerColor = Color(0xFFF0EFE8),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = green
                )
            )
            state.locationMessage?.let { Text(it) }
            if (state.saveFailed) Text("저장하지 못했어요. 사진과 저장 공간을 확인해 주세요.")
            Button(
                onClick = onSave,
                enabled = !state.checkingLocation && state.koreanName != null && !state.saving,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = green),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(when {
                    state.saving -> "저장 중…"
                    !state.hasLocation && !state.checkingLocation -> "다시 시도"
                    state.saveFailed -> "다시 저장하기"
                    else -> "셋로그 저장하기"
                })
            }
        }
    }
}
