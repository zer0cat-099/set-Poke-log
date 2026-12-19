package com.example.setpokelog.ui.main

import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import com.example.setpokelog.data.database.SetLog
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import java.util.Locale

@Composable
fun MapButton(onClick: () -> Unit) {
    TextButton(onClick = onClick) { Text("지도 보기") }
}

@Composable
fun MapScreen(logs: List<SetLog>) {
    Text("추억 지도", style = MaterialTheme.typography.titleLarge)
    val context = LocalContext.current
    val apiKey = remember(context) {
        context.packageManager.getApplicationInfo(context.packageName, PackageManager.GET_META_DATA)
            .metaData?.getString("com.google.android.geo.API_KEY")
    }
    if (apiKey.isNullOrBlank() || apiKey == "MISSING") {
        Text("사용자 홈의 .gradle/gradle.properties에 MAPS_API_KEY를 설정하고 앱을 다시 빌드해 주세요.")
        return
    }
    if (logs.isEmpty()) {
        Text("아직 저장한 셋로그가 없어요.")
        return
    }

    val logViewModel = viewModel<LogViewModel>()
    val logsByPokemon = remember(logs) { logs.groupBy { it.pokemonId } }
    val iconSize = with(LocalDensity.current) { 56.dp.roundToPx() }
    val positions = remember(logs) {
        logs.associate { it.id to LatLng(it.latitude, it.longitude) }
    }
    val camera = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(positions.values.first(), 16f)
    }
    val padding = with(LocalDensity.current) { 40.dp.roundToPx() }
    val fitted = remember(positions) { mutableStateOf(false) }
    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = camera,
        onMapLoaded = {
            if (!fitted.value && positions.values.distinct().size > 1) {
                fitted.value = true
                val bounds = LatLngBounds.builder()
                positions.values.forEach { bounds.include(it) }
                camera.move(CameraUpdateFactory.newLatLngBounds(bounds.build(), padding))
            }
        }
    ) {
        logsByPokemon.forEach { (pokemonId, entries) ->
            key(pokemonId) {
                LaunchedEffect(pokemonId) { logViewModel.loadPokemon(pokemonId) }
                val url = logViewModel.pokemonById[pokemonId]?.sprites?.imageUrl
                val icon by produceState<BitmapDescriptor?>(null, url, iconSize) {
                    if (url.isNullOrBlank()) return@produceState
                    val request = ImageRequest.Builder(context)
                        .data(url)
                        .size(iconSize)
                        .allowHardware(false)
                        .build()
                    val result = SingletonImageLoader.get(context).execute(request)
                    if (result is SuccessResult) {
                        val bitmap = result.image.toBitmap(iconSize, iconSize)
                        value = roundMarkerIcon(bitmap, iconSize)
                    }
                }
                entries.forEach { log ->
                    key(log.id) {
                        Marker(
                            state = rememberMarkerState(position = positions.getValue(log.id)),
                            icon = icon,
                            anchor = if (icon == null) Offset(0.5f, 1f) else Offset(0.5f, 0.5f),
                            title = "셋로그 위치",
                            snippet = String.format(
                                Locale.KOREA, "위도 %.6f · 경도 %.6f", log.latitude, log.longitude
                            )
                        )
                    }
                }
            }
        }
    }
}

private fun roundMarkerIcon(image: Bitmap, size: Int): BitmapDescriptor {
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val radius = size / 2f
    val border = size / 48f
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    paint.color = Color.WHITE
    canvas.drawCircle(radius, radius, radius - border / 2, paint)
    canvas.save()
    canvas.clipPath(Path().apply {
        addCircle(radius, radius, radius - border / 2, Path.Direction.CW)
    })
    canvas.drawBitmap(image, null, RectF(border, border, size - border, size - border), paint)
    canvas.restore()
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = border
    paint.color = Color.rgb(107, 114, 128)
    canvas.drawCircle(radius, radius, radius - border / 2, paint)
    return BitmapDescriptorFactory.fromBitmap(bitmap)
}
