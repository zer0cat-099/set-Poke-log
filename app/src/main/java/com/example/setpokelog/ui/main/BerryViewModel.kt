package com.example.setpokelog.ui.main

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.setpokelog.data.BerryCandidate
import com.example.setpokelog.data.BerryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class BerryViewModel(private val repository: BerryRepository) : ViewModel() {
    var selectedDate by mutableStateOf<String?>(null)
        private set
    var candidates by mutableStateOf<List<BerryCandidate>>(emptyList())
        private set
    var failed by mutableStateOf(false)
        private set
    private var request: Job? = null

    fun showCandidates(date: String) {
        request?.cancel()
        selectedDate = date
        candidates = emptyList()
        failed = false
        request = viewModelScope.launch {
            try {
                candidates = repository.getCandidates()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                failed = true
            }
        }
    }

    fun dismiss() {
        request?.cancel()
        selectedDate = null
    }
}
