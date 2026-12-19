package com.example.setpokelog.ui.main

import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun PhotoScreen(photoViewModel: PhotoViewModel, onPhotoReady: () -> Unit) {
    val context = LocalContext.current
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        photoViewModel.onPictureResult(success)
        if (success && photoViewModel.photoUri != null) onPhotoReady()
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            photoViewModel.setPickImage(uri)
            onPhotoReady()
        }
    }

    Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("set[Poké]log", Modifier.weight(1f), fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge)
            Icon(Icons.Outlined.CameraAlt, contentDescription = null)
        }
        Spacer(Modifier.height(32.dp))
        Text("오늘을 기록해요.", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text("어떤 포켓몬을 만나게 될까요?")
        Spacer(Modifier.height(16.dp))
        PhotoAction("사진 촬영하기", Icons.Outlined.CameraAlt, Color(0xFFE5EDDE), Color(0xFF53734F)) {
            try {
                camera.launch(photoViewModel.prepareTakePicture())
            } catch (_: SecurityException) {
                photoViewModel.onPictureResult(false)
                Toast.makeText(context, "카메라 사용 권한을 확인해 주세요.", Toast.LENGTH_SHORT).show()
            } catch (_: ActivityNotFoundException) {
                photoViewModel.onPictureResult(false)
                Toast.makeText(context, "촬영할 카메라 앱이 없어요.", Toast.LENGTH_SHORT).show()
            }
        }
        Spacer(Modifier.height(12.dp))
        PhotoAction("갤러리에서 선택", Icons.Outlined.PhotoLibrary, Color(0xFFEEE9DB), Color(0xFF937953)) {
            gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
    }
}

@Composable
private fun PhotoAction(
    label: String, icon: ImageVector, background: Color, tint: Color, onClick: () -> Unit
) {
    Surface(
        onClick = onClick, modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp), color = background
    ) {
        Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(32.dp), tint = tint)
            Spacer(Modifier.height(10.dp))
            Text(label)
        }
    }
}
