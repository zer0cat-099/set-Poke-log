package com.example.setpokelog.ui.main

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.setpokelog.data.PokemonRepository
import com.example.setpokelog.data.Root
import com.example.setpokelog.network.ApiResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

class PokemonViewModel(
    private val pokemonRepository: PokemonRepository
) : ViewModel() {
    var pokemon by mutableStateOf<Root?>(null)
        private set
    var matchError by mutableStateOf<String?>(null)
        private set
    var finding by mutableStateOf(false)
        private set
    private var matchJob: Job? = null

    fun findPokemon() {
        if (finding) return
        finding = true
        pokemon = null
        matchError = null
        matchJob = viewModelScope.launch {
            val result = pokemonRepository.findPokemon()
            ensureActive()
            when (result) {
                is ApiResult.Success -> pokemon = result.data
                ApiResult.NetworkError -> matchError = "네트워크 연결을 확인해 주세요."
                is ApiResult.HttpError -> matchError = "서버 요청에 실패했어요."
                ApiResult.EmptyBody, is ApiResult.UnexpectedError ->
                    matchError = "포켓몬 정보를 불러오지 못했어요."
            }
            finding = false
        }
    }

    fun onPokemonImageError(result: Root) {
        if (pokemon !== result) return
        pokemon = null
        matchError = "포켓몬 이미지를 불러오지 못했어요."
    }

    fun resetMatch() {
        matchJob?.cancel()
        pokemon = null
        matchError = null
        finding = false
    }
}
