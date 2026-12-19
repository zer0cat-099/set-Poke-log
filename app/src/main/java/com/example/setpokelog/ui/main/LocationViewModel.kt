package com.example.setpokelog.ui.main

import android.location.Location
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.setpokelog.data.LocationRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class LocationViewModel(
    private val locationRepository: LocationRepository
) : ViewModel() {
    // location 영역
    var location by mutableStateOf<Location?>(null)
        private set
    var locationMessage by mutableStateOf<String?>(null)
        private set
    private var locationJob: Job? = null

    var checkingLocation by mutableStateOf(false)
        private set

    fun checkLocation() {
        cancelLocationRequest()
        location = null
        checkingLocation = true
        locationMessage = "현재 위치를 확인하고 있어요."
        locationJob = viewModelScope.launch {
            try {
                val result = withTimeoutOrNull(15_000) {
                    locationRepository.getCurrentLocation().first()
                }
                if (result == null) {
                    locationMessage = "위치 수신이 지연되고 있어요. 다시 확인해 주세요."
                } else {
                    location = result
                    locationMessage = null
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: SecurityException) {
                locationMessage = "앱 설정에서 위치 권한을 허용해 주세요."
            } catch (_: Exception) {
                locationMessage = "위치 요청에 실패했어요. 잠시 후 다시 확인해 주세요."
            }
            checkingLocation = false
        }
    }

    fun clearLocation() {
        cancelLocationRequest()
        location = null
    }

    fun cancelLocationRequest() {
        locationJob?.cancel()
        locationJob = null
        checkingLocation = false
        locationMessage = null
    }
}
