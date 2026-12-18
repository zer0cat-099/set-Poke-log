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
import com.example.setpokelog.data.Pokemon
import com.example.setpokelog.data.PokemonRepository
import com.example.setpokelog.data.PokemonResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class PhotoViewModel(
    private val photoRepository: PhotoRepository,
    private val locationRepository: LocationRepository,
    private val pokemonRepository: PokemonRepository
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
            tempUri?.let { setPickImage(it) }
        }
        tempUri = null
    }

    fun setPickImage(uri: Uri) {
        matchJob?.cancel()
        pokemon = null
        matchError = null
        finding = false
        photoUri = uri
    }

    var pokemon by mutableStateOf<Pokemon?>(null)
        private set
    var matchError by mutableStateOf<String?>(null)
        private set
    var finding by mutableStateOf(false)
        private set
    private var matchJob: Job? = null

    fun findPokemon() {
        if (photoUri == null || finding) return
        finding = true
        pokemon = null
        matchError = null
        matchJob = viewModelScope.launch {
            val result = pokemonRepository.findPokemon()
            ensureActive()
            when (result) {
                is PokemonResult.Success -> pokemon = result.pokemon
                PokemonResult.NetworkError -> matchError = "네트워크 연결을 확인해 주세요."
                PokemonResult.HttpError -> matchError = "서버 요청에 실패했어요."
                PokemonResult.EmptyBody, PokemonResult.UnexpectedError ->
                    matchError = "포켓몬 정보를 불러오지 못했어요."
            }
            finding = false
        }
    }

    fun onPokemonImageError(result: Pokemon) {
        if (pokemon !== result) return
        pokemon = null
        matchError = "포켓몬 이미지를 불러오지 못했어요."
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
