package com.example.setpokelog.ui.main

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.setpokelog.data.PokemonRepository
import com.example.setpokelog.data.Root
import com.example.setpokelog.data.SetLogRepository
import com.example.setpokelog.data.database.SetLog
import com.example.setpokelog.network.ApiResult
import kotlinx.coroutines.launch

class LogViewModel(
    logRepository: SetLogRepository,
    private val pokemonRepository: PokemonRepository
) : ViewModel() {
    private val _logs = mutableStateOf<List<SetLog>>(emptyList())
    val logs: List<SetLog>
        get() = _logs.value

    private val _pokemonById = mutableStateMapOf<Int, Root>()
    val pokemonById: Map<Int, Root>
        get() = _pokemonById
    private val loadingIds = mutableSetOf<Int>()

    init {
        viewModelScope.launch {
            logRepository.getAllLogs().collect { _logs.value = it }
        }
    }

    fun loadPokemon(id: Int) {
        if (id in _pokemonById || !loadingIds.add(id)) return
        viewModelScope.launch {
            try {
                val result = pokemonRepository.getPokemon(id)
                if (result is ApiResult.Success) _pokemonById[id] = result.data
            } finally {
                loadingIds.remove(id)
            }
        }
    }
}
