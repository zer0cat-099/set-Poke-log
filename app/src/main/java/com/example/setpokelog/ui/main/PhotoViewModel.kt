package com.example.setpokelog.ui.main

import android.location.Location
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.setpokelog.data.LocationRepository
import com.example.setpokelog.data.PhotoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class PhotoViewModel(
    private val photoRepository: PhotoRepository,
    private val locationRepository: LocationRepository
) : ViewModel() {
    var photoUri by mutableStateOf<Uri?>(null)
        private set

    private var tempUri: Uri? = null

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

    var location by mutableStateOf<Location?>(null)
        private set
    var locationMessage by mutableStateOf<String?>(null)
        private set
    private var locationJob: Job? = null

    fun checkLocation(permitted: Boolean) {
        cancelLocationRequest()
        location = null
        if (!permitted) {
            locationMessage = "앱 설정에서 위치 권한을 허용해 주세요."
            return
        }
        if (!locationRepository.isLocationEnabled()) {
            locationMessage = "기기의 위치 서비스를 켜고 다시 확인해 주세요."
            return
        }
        locationMessage = "현재 위치를 확인하고 있어요."
        locationJob = viewModelScope.launch {
            try {
                val result = withTimeoutOrNull(15_000) {
                    locationRepository.getCurrentLocation().first()
                }
                when {
                    !locationRepository.isLocationEnabled() ->
                        locationMessage = "기기의 위치 서비스를 켜고 다시 확인해 주세요."
                    result == null ->
                        locationMessage = "위치 수신이 지연되고 있어요. 다시 확인해 주세요."
                    else -> {
                        location = result
                        locationMessage = null
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: SecurityException) {
                locationMessage = "앱 설정에서 위치 권한을 허용해 주세요."
            } catch (_: Exception) {
                locationMessage = "위치 요청에 실패했어요. 잠시 후 다시 확인해 주세요."
            }
        }
    }

    fun cancelLocationRequest() {
        locationJob?.cancel()
        locationJob = null
        locationMessage = null
    }
}
