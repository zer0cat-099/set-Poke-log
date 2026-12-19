package com.example.setpokelog.ui.main

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.setpokelog.data.BerryCandidate
import com.example.setpokelog.data.BerryRepository
import com.example.setpokelog.data.SetLogRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.File

class BerryViewModel(
    private val repository: BerryRepository,
    private val logRepository: SetLogRepository
) : ViewModel() {
    var selectedDate by mutableStateOf<String?>(null)
        private set
    val candidates = repository.candidates
    var berriesByDate by mutableStateOf<Map<String, BerryCandidate>>(emptyMap())
        private set
    var saving by mutableStateOf(false)
        private set
    var saveFailed by mutableStateOf(false)
        private set
    private val images = mutableStateMapOf<Int, File?>()
    private val loading = mutableSetOf<Int>()

    fun imageFor(id: Int) = images[id]
    val failed get() = images.containsValue(null)

    init {
        val byId = candidates.associateBy { it.id }
        viewModelScope.launch {
            logRepository.getDailyBerries().collect { selections ->
                berriesByDate = selections.mapNotNull { selection ->
                    byId[selection.berryId]?.let { selection.date to it }
                }.toMap()
                loadImages(berriesByDate.values)
            }
        }
    }

    fun showCandidates(date: String) {
        saveFailed = false
        selectedDate = date
        loadImages(candidates)
    }

    private fun loadImages(berries: Collection<BerryCandidate>) {
        for (berry in berries) {
            if (images[berry.id] != null || !loading.add(berry.id)) continue
            images.remove(berry.id)
            viewModelScope.launch {
                try {
                    images[berry.id] = repository.getImage(berry)
                } finally {
                    loading.remove(berry.id)
                }
            }
        }
    }

    fun selectBerry(berryId: Int) {
        val date = selectedDate ?: return
        if (saving) return
        saving = true
        saveFailed = false
        viewModelScope.launch {
            try {
                logRepository.saveDailyBerry(date, berryId)
                selectedDate = null
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                saveFailed = true
            } finally {
                saving = false
            }
        }
    }

    fun dismiss() {
        if (!saving) selectedDate = null
    }
}
