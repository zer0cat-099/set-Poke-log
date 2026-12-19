package com.example.setpokelog.ui.main

import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
internal fun PhotoRoute(photoViewModel: PhotoViewModel, onPhotoReady: () -> Unit) {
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

    PhotoScreen(
        onTakePhoto = {
            try {
                camera.launch(photoViewModel.prepareTakePicture())
            } catch (_: SecurityException) {
                photoViewModel.onPictureResult(false)
                Toast.makeText(context, "카메라 사용 권한을 확인해 주세요.", Toast.LENGTH_SHORT).show()
            } catch (_: ActivityNotFoundException) {
                photoViewModel.onPictureResult(false)
                Toast.makeText(context, "촬영할 카메라 앱이 없어요.", Toast.LENGTH_SHORT).show()
            }
        },
        onPickPhoto = {
            gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
    )
}
