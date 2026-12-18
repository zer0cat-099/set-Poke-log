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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.setpokelog.data.LocationDataSource
import com.example.setpokelog.data.LocationRepository
import com.example.setpokelog.data.PhotoDataSource
import com.example.setpokelog.data.PhotoRepository
import com.example.setpokelog.data.PokemonDataSource
import com.example.setpokelog.data.PokemonRepository

@Composable
fun PhotoScreen() {
    val context = LocalContext.current
    val viewModel = viewModel {
        PhotoViewModel(
            PhotoRepository(PhotoDataSource(context.applicationContext)),
            LocationRepository(LocationDataSource(context.applicationContext)),
            PokemonRepository(PokemonDataSource())
        )
    }
    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        viewModel.checkLocation(permissions.values.any { it })
    }
    LifecycleStartEffect(viewModel) {
        onStopOrDispose { viewModel.cancelLocationRequest() }
    }
    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
        onResult = viewModel::onPictureResult
    )
    val pickVisualMediaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.setPickImage(uri)
        }
    }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("촬영·업로드", style = MaterialTheme.typography.titleLarge)
        Text("오늘을 기록해요.", style = MaterialTheme.typography.headlineSmall)
        viewModel.photoUri?.let { uri ->
            AsyncImage(
                model = uri,
                contentDescription = "선택한 사진 미리보기",
                modifier = Modifier.fillMaxWidth().height(180.dp)
            )
            viewModel.pokemon?.let { pokemon ->
                AsyncImage(
                    model = pokemon.sprites.imageUrl,
                    contentDescription = pokemon.name,
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    onError = { viewModel.onPokemonImageError(pokemon) }
                )
                Text("No. ${pokemon.id} · ${pokemon.name}")
            }
            viewModel.matchError?.let { Text(it) }
            Button(onClick = viewModel::findPokemon, enabled = !viewModel.finding) {
                Text(when {
                    viewModel.finding -> "찾는 중…"
                    viewModel.matchError != null -> "다시 시도"
                    viewModel.pokemon != null -> "다시 찾기"
                    else -> "포켓몬 찾기"
                })
            }
        }
        Button(onClick = {
            try {
                takePictureLauncher.launch(viewModel.prepareTakePicture())
            } catch (_: SecurityException) {
                viewModel.onPictureResult(false)
                Toast.makeText(context, "카메라 사용 권한을 확인해 주세요.", Toast.LENGTH_SHORT).show()
            } catch (_: ActivityNotFoundException) {
                viewModel.onPictureResult(false)
                Toast.makeText(context, "촬영할 카메라 앱이 없어요.", Toast.LENGTH_SHORT).show()
            }
        }) {
            Text("사진 촬영하기")
        }
        Button(onClick = {
            pickVisualMediaLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }) {
            Text("갤러리에서 선택")
        }
        Button(onClick = {
            locationLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }) {
            Text("현재 위치 확인")
        }
        viewModel.location?.let {
            Text("위도 ${it.latitude} · 경도 ${it.longitude}")
        }
        viewModel.locationMessage?.let { Text(it) }
    }
}
