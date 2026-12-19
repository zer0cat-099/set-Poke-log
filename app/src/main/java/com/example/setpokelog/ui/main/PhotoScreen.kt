package com.example.setpokelog.ui.main

import android.Manifest
import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.setpokelog.R
import com.example.setpokelog.data.LocationDataSource
import com.example.setpokelog.data.LocationRepository
import com.example.setpokelog.data.SetLogRepository
import com.example.setpokelog.data.PhotoDataSource
import com.example.setpokelog.data.PhotoRepository
import com.example.setpokelog.data.PokemonDataSource
import com.example.setpokelog.data.PokemonRepository

@Composable
fun PhotoScreen() {
    val context = LocalContext.current
    val photoViewModel = viewModel {
        PhotoViewModel(
            PhotoRepository(PhotoDataSource(context.applicationContext)),
            SetLogRepository(context.applicationContext)
        )
    }
    val locationViewModel = viewModel {
        LocationViewModel(
            LocationRepository(LocationDataSource(context.applicationContext))
        )
    }
    val pokemonViewModel = viewModel {
        PokemonViewModel(
            PokemonRepository(PokemonDataSource(context.getString(R.string.api_url)))
        )
    }
    val saving = photoViewModel.saving
    val saveSucceeded = photoViewModel.saveSucceeded
    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        locationViewModel.checkLocation(permissions.values.any { it })
    }
    LifecycleStartEffect(locationViewModel) {
        onStopOrDispose { locationViewModel.cancelLocationRequest() }
    }
    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        photoViewModel.onPictureResult(success)
        if (success) pokemonViewModel.resetMatch()
    }
    val pickVisualMediaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            photoViewModel.setPickImage(uri)
            pokemonViewModel.resetMatch()
        }
    }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("촬영·업로드", style = MaterialTheme.typography.titleLarge)
        Text("오늘을 기록해요.", style = MaterialTheme.typography.headlineSmall)
        photoViewModel.photoUri?.let { uri ->
            AsyncImage(
                model = uri,
                contentDescription = "선택한 사진 미리보기",
                modifier = Modifier.fillMaxWidth().height(180.dp)
            )
            pokemonViewModel.pokemon?.let { pokemon ->
                AsyncImage(
                    model = pokemon.sprites.imageUrl,
                    contentDescription = pokemon.name,
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    onError = { pokemonViewModel.onPokemonImageError(pokemon) }
                )
                Text("No. ${pokemon.id} · ${pokemon.name}")
            }
            pokemonViewModel.matchError?.let { Text(it) }
            Button(
                onClick = {
                    photoViewModel.resetSave()
                    pokemonViewModel.findPokemon()
                },
                enabled = !saving && !pokemonViewModel.finding
            ) {
                Text(when {
                    pokemonViewModel.finding -> "찾는 중…"
                    pokemonViewModel.matchError != null -> "다시 시도"
                    pokemonViewModel.pokemon != null -> "다시 찾기"
                    else -> "포켓몬 찾기"
                })
            }
        }
        Button(enabled = !saving, onClick = {
            try {
                takePictureLauncher.launch(photoViewModel.prepareTakePicture())
            } catch (_: SecurityException) {
                photoViewModel.onPictureResult(false)
                Toast.makeText(context, "카메라 사용 권한을 확인해 주세요.", Toast.LENGTH_SHORT).show()
            } catch (_: ActivityNotFoundException) {
                photoViewModel.onPictureResult(false)
                Toast.makeText(context, "촬영할 카메라 앱이 없어요.", Toast.LENGTH_SHORT).show()
            }
        }) {
            Text("사진 촬영하기")
        }
        Button(enabled = !saving, onClick = {
            pickVisualMediaLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }) {
            Text("갤러리에서 선택")
        }
        Button(enabled = !saving, onClick = {
            locationLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }) {
            Text("현재 위치 확인")
        }
        locationViewModel.location?.let {
            Text("위도 ${it.latitude} · 경도 ${it.longitude}")
        }
        locationViewModel.locationMessage?.let { Text(it) }

        val pokemon = pokemonViewModel.pokemon
        val location = locationViewModel.location
        if (pokemon != null) {
            OutlinedTextField(
                value = photoViewModel.caption,
                onValueChange = photoViewModel::changeCaption,
                label = { Text("한 줄 평 (선택)") },
                singleLine = true,
                enabled = !saving && saveSucceeded != true,
                modifier = Modifier.fillMaxWidth()
            )
            if (location == null) Text("저장하려면 현재 위치를 확인해 주세요.")
            Button(
                onClick = {
                    if (location != null) {
                        photoViewModel.saveLog(pokemon.id, location.latitude, location.longitude)
                    }
                },
                enabled = location != null && !saving && saveSucceeded != true,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(when {
                    saving -> "저장 중…"
                    saveSucceeded == true -> "셋로그 저장 완료"
                    saveSucceeded == false -> "다시 저장하기"
                    else -> "셋로그 저장하기"
                })
            }
            if (saveSucceeded == false) {
                Text("저장하지 못했어요. 사진과 저장 공간을 확인해 주세요.")
            }
        }
    }
}
