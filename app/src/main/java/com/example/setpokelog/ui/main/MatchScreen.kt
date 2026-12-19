package com.example.setpokelog.ui.main

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import coil3.compose.AsyncImage

@Composable
fun MatchScreen(
    photoViewModel: PhotoViewModel,
    locationViewModel: LocationViewModel,
    pokemonViewModel: PokemonViewModel,
    onBack: () -> Unit
) {
    val saved = photoViewModel.saveSucceeded
    val saving = photoViewModel.saving || saved == true
    val location = locationViewModel.location
    val pokemon = pokemonViewModel.pokemon
    val koreanName = pokemonViewModel.koreanName
    val permissions = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result -> locationViewModel.checkLocation(result.values.any { it }) }
    LifecycleStartEffect(locationViewModel) {
        onStopOrDispose { locationViewModel.cancelLocationRequest() }
    }
    BackHandler { if (!saving) onBack() }

    val frame = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(16.dp))
    val green = Color(0xFF507659)
    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, enabled = !saving) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "뒤로 가기")
            }
            Text("새로운 만남", style = MaterialTheme.typography.titleLarge)
        }
        AsyncImage(
            model = photoViewModel.photoUri,
            contentDescription = "선택한 사진 미리보기",
            contentScale = ContentScale.Crop,
            modifier = frame
        )
        Box(
            frame.background(Color.White).border(1.dp, Color(0xFFF0F0EE), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (pokemon != null) {
                var artwork by remember(pokemon) { mutableStateOf(pokemon.sprites.other?.artwork?.url) }
                AsyncImage(
                    model = artwork ?: pokemon.sprites.imageUrl,
                    contentDescription = koreanName ?: "포켓몬",
                    modifier = Modifier.fillMaxSize(),
                    onError = {
                        if (artwork != null) artwork = null
                        else pokemonViewModel.onPokemonImageError(pokemon)
                    }
                )
            } else if (pokemonViewModel.finding) {
                CircularProgressIndicator(color = green)
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(pokemonViewModel.matchError ?: "포켓몬을 찾지 못했어요.")
                    TextButton(enabled = !saving, onClick = pokemonViewModel::findPokemon) { Text("다시 시도") }
                }
            }
        }
        if (pokemon != null) {
            if (koreanName != null) {
                Text(koreanName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            } else if (pokemonViewModel.finding) {
                Text("한글 이름을 불러오는 중…")
            } else {
                TextButton(onClick = pokemonViewModel::retryKoreanName) {
                    Text("한글 이름 다시 불러오기")
                }
            }
            OutlinedButton(
                onClick = {
                    photoViewModel.resetSave()
                    pokemonViewModel.findPokemon()
                },
                enabled = !saving && !pokemonViewModel.finding,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = green)
            ) {
                Text("포켓몬 다시 고르기")
            }
            TextField(
                value = photoViewModel.caption,
                onValueChange = photoViewModel::changeCaption,
                placeholder = { Text("오늘의 추억을 남겨주세요.") },
                singleLine = true,
                enabled = !saving,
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
            locationViewModel.locationMessage?.let { Text(it) }
            if (saved == false) Text("저장하지 못했어요. 사진과 저장 공간을 확인해 주세요.")
            if (location == null) {
                TextButton(onClick = {
                    permissions.launch(arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ))
                }) { Text("저장할 현재 위치 확인", color = green) }
            }
            Button(
                onClick = {
                    if (location != null && koreanName != null) {
                        photoViewModel.saveLog(pokemon.id, koreanName, location.latitude, location.longitude)
                    }
                },
                enabled = location != null && koreanName != null && !saving,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = green),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(when {
                    saving -> "저장 중…"
                    saved == false -> "다시 저장하기"
                    else -> "셋로그 저장하기"
                })
            }
        }
    }
}
