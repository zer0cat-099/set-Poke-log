package com.example.setpokelog.ui.main

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.setpokelog.data.BerryRepository
import kotlinx.coroutines.launch
import java.io.File

class BerryViewModel(private val repository: BerryRepository) : ViewModel() {
    var selectedDate by mutableStateOf<String?>(null)
        private set
    val candidates = repository.candidates
    private val images = mutableStateMapOf<Int, File?>()
    private val loading = mutableSetOf<Int>()

    fun imageFor(id: Int) = images[id]
    val failed get() = images.containsValue(null)

    fun showCandidates(date: String) {
        selectedDate = date
        for (berry in candidates) {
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

    fun dismiss() {
        selectedDate = null
    }
}
