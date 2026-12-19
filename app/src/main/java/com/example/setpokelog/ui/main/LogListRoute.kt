package com.example.setpokelog.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.setpokelog.R
import com.example.setpokelog.data.BerryDataSource
import com.example.setpokelog.data.BerryRepository
import com.example.setpokelog.data.PokemonDataSource
import com.example.setpokelog.data.PokemonRepository
import com.example.setpokelog.data.SetLogRepository

@Composable
internal fun LogListRoute(showMap: Boolean, onCloseMap: () -> Unit) {
    val context = LocalContext.current
    val logRepository = remember { SetLogRepository(context.applicationContext) }
    val logViewModel = viewModel {
        LogViewModel(
            logRepository,
            PokemonRepository(PokemonDataSource(context.getString(R.string.api_url)))
        )
    }
    val logs = logViewModel.logs
    val listState = rememberLazyListState()
    var selectedLogId by rememberSaveable { mutableStateOf<Long?>(null) }
    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (showMap) {
            MapScreen(
                logs = logs,
                pokemonById = logViewModel.pokemonById,
                onLoadPokemon = logViewModel::loadPokemon
            ) { id ->
                val index = logs.indexOfFirst { it.id == id }
                if (index >= 0) {
                    selectedLogId = id
                    listState.requestScrollToItem(index)
                }
                onCloseMap()
            }
            return@Column
        }

        val berryViewModel = viewModel {
            val source = BerryDataSource(context.filesDir, context.getString(R.string.api_url))
            BerryViewModel(BerryRepository(source), logRepository)
        }
        var expandedLogId by remember { mutableStateOf<Long?>(null) }
        LogListScreen(
            state = LogListUiState(
                logs = logs,
                selectedLogId = selectedLogId,
                expandedLogId = expandedLogId,
                pokemonById = logViewModel.pokemonById,
                berriesByDate = berryViewModel.berriesByDate,
                berryImages = berryViewModel.images
            ),
            listState = listState,
            onDateClick = berryViewModel::showCandidates,
            onLoadPokemon = logViewModel::loadPokemon,
            onMenuChange = { expandedLogId = it },
            onEdit = logViewModel::editCaption,
            onDelete = logViewModel::selectForDelete
        )
        if (logs.isNotEmpty()) {
            berryViewModel.selectedDate?.let { date ->
                BerryDialog(
                    date = date,
                    candidates = berryViewModel.candidates,
                    selectedBerry = berryViewModel.berriesByDate[date],
                    images = berryViewModel.images,
                    saving = berryViewModel.saving,
                    saveFailed = berryViewModel.saveFailed,
                    onSelect = berryViewModel::selectBerry,
                    onDismiss = berryViewModel::dismiss
                )
            }
        }
    }
    logViewModel.deleteTarget?.let { log ->
        DeleteLogDialog(
            log = log,
            deleting = logViewModel.deleting,
            deleteFailed = logViewModel.deleteFailed,
            onConfirm = logViewModel::confirmDelete,
            onDismiss = { logViewModel.selectForDelete(null) }
        )
    }
    if (logViewModel.editingId != null) {
        EditCaptionDialog(
            draft = logViewModel.draft,
            saving = logViewModel.saving,
            saveFailed = logViewModel.saveFailed,
            onCaptionChange = logViewModel::changeCaption,
            onSave = logViewModel::saveCaption,
            onDismiss = logViewModel::cancelEdit
        )
    }
}
