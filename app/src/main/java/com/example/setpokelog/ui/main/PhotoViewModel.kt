package com.example.setpokelog.ui.main

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.setpokelog.data.LogRepository
import com.example.setpokelog.data.PhotoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class PhotoViewModel(
    private val photoRepository: PhotoRepository,
    private val logRepository: LogRepository
) : ViewModel() {
    var saveState by mutableStateOf(SaveState.Ready)
        private set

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
            tempUri?.let { setPickImage(it) }
        }
        tempUri = null
    }

    fun setPickImage(uri: Uri) {
        photoUri = uri
        resetSave()
    }

    fun resetSave() {
        if (saveState != SaveState.Saving) saveState = SaveState.Ready
    }

    fun saveLog(pokemonId: Int, latitude: Double, longitude: Double) {
        val uri = photoUri ?: return
        if (saveState == SaveState.Saving || saveState == SaveState.Saved) return
        saveState = SaveState.Saving
        viewModelScope.launch {
            try {
                logRepository.save(uri, pokemonId, latitude, longitude)
                saveState = SaveState.Saved
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                saveState = SaveState.Failed
            }
        }
    }
}

enum class SaveState { Ready, Saving, Saved, Failed }
