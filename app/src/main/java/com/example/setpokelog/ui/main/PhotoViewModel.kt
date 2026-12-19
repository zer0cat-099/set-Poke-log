package com.example.setpokelog.ui.main

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.setpokelog.data.SetLogRepository
import com.example.setpokelog.data.PhotoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class PhotoViewModel(
    private val photoRepository: PhotoRepository,
    private val logRepository: SetLogRepository
) : ViewModel() {
    private var _saving by mutableStateOf(false)
    val saving: Boolean
        get() = _saving

    private var _saveSucceeded by mutableStateOf<Boolean?>(null)
    val saveSucceeded: Boolean?
        get() = _saveSucceeded

    var photoUri by mutableStateOf<Uri?>(null)
        private set

    private var tempUri: Uri? = null

    var caption by mutableStateOf("")
        private set

    fun changeCaption(value: String) {
        if (!saving && saveSucceeded != true) caption = value.replace(Regex("[\r\n]+"), " ")
    }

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
        caption = ""
        resetSave()
    }

    fun resetSave() {
        if (saving) return
        _saveSucceeded = null
    }

    fun clearSavedForm() {
        photoUri = null
        tempUri = null
        caption = ""
        _saveSucceeded = null
    }

    fun saveLog(pokemonId: Int, koreanName: String, latitude: Double, longitude: Double) {
        val uri = photoUri ?: return
        if (saving || saveSucceeded == true) return
        _saving = true
        _saveSucceeded = null
        viewModelScope.launch {
            try {
                logRepository.save(uri, pokemonId, koreanName, latitude, longitude, caption)
                _saveSucceeded = true
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _saveSucceeded = false
            } finally {
                _saving = false
            }
        }
    }
}
