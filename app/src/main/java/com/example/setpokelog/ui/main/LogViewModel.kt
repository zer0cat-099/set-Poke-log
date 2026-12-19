package com.example.setpokelog.ui.main

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.setpokelog.data.PokemonRepository
import com.example.setpokelog.data.Root
import com.example.setpokelog.data.SetLogRepository
import com.example.setpokelog.data.database.SetLog
import com.example.setpokelog.network.ApiResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class LogViewModel(
    private val logRepository: SetLogRepository,
    private val pokemonRepository: PokemonRepository
) : ViewModel() {
    private val _logs = mutableStateOf<List<SetLog>>(emptyList())
    val logs: List<SetLog>
        get() = _logs.value

    private val _pokemonById = mutableStateMapOf<Int, Root>()
    val pokemonById: Map<Int, Root>
        get() = _pokemonById
    private val loadingIds = mutableSetOf<Int>()

    var editingId by mutableStateOf<Long?>(null)
        private set
    var draft by mutableStateOf("")
        private set
    var saving by mutableStateOf(false)
        private set
    var saveFailed by mutableStateOf(false)
        private set

    var deleteTarget by mutableStateOf<SetLog?>(null)
        private set
    var deleting by mutableStateOf(false)
        private set
    var deleteFailed by mutableStateOf(false)
        private set

    fun selectForDelete(log: SetLog?) {
        if (deleting) return
        deleteTarget = log
        deleteFailed = false
    }

    fun confirmDelete() {
        val log = deleteTarget ?: return
        if (deleting) return
        deleting = true
        deleteFailed = false
        viewModelScope.launch {
            try {
                logRepository.delete(log)
                deleteTarget = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                deleteFailed = true
            } finally {
                deleting = false
            }
        }
    }

    fun editCaption(log: SetLog) {
        editingId = log.id
        draft = log.caption
        saveFailed = false
    }

    fun changeCaption(value: String) {
        if (!saving) draft = value.replace(Regex("[\r\n]+"), " ")
    }

    fun cancelEdit() {
        if (!saving) editingId = null
    }

    fun saveCaption() {
        val id = editingId ?: return
        if (saving) return
        saving = true
        saveFailed = false
        viewModelScope.launch {
            try {
                if (logRepository.updateCaption(id, draft)) editingId = null
                else saveFailed = true
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                saveFailed = true
            } finally {
                saving = false
            }
        }
    }

    init {
        viewModelScope.launch {
            logRepository.getAllLogs().collect { _logs.value = it }
        }
    }

    private val loadingNames = mutableSetOf<Int>()

    fun fillKoreanName(id: Int) {
        if (!loadingNames.add(id)) return
        viewModelScope.launch {
            try {
                val name = pokemonRepository.getKoreanName(id) ?: return@launch
                logRepository.fillKoreanName(id, name)
            } catch (_: android.database.sqlite.SQLiteException) {
                // 기존 기록은 다음 조회에서 다시 시도한다.
            } finally {
                loadingNames.remove(id)
            }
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
