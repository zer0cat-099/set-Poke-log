package com.example.setpokelog.ui.main

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class PhotoViewModel : ViewModel() {
    var photoUri by mutableStateOf<Uri?>(null)
        private set

    fun setPickImage(uri: Uri) {
        photoUri = uri
    }
}
