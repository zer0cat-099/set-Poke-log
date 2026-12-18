package com.example.setpokelog.ui.main

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.setpokelog.data.PhotoRepository

class PhotoViewModel(
    private val photoRepository: PhotoRepository
) : ViewModel() {
    // photo 영역
    var photoUri by mutableStateOf<Uri?>(null)
        private set

    private var tempUri: Uri? = null

    // 새 버전이 깔끔하긴 한 듯
    fun prepareTakePicture(): Uri {
        return photoRepository.getTempPhotoUri().also {
            tempUri = it
        }
    }

    fun onPictureResult(success: Boolean) {
        if (success) {
            tempUri?.let { photoUri = it }
        }
        tempUri = null
    }

    fun setPickImage(uri: Uri) {
        photoUri = uri
    }
}
