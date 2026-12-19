package com.example.setpokelog.ui.main

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.setpokelog.R
import com.example.setpokelog.data.BerryDataSource
import com.example.setpokelog.data.BerryRepository
import com.example.setpokelog.data.PokemonDataSource
import com.example.setpokelog.data.PokemonRepository
import com.example.setpokelog.data.Root
import com.example.setpokelog.data.SetLogRepository
import com.example.setpokelog.data.database.SetLog
import java.util.Locale

@Composable
fun LogListScreen(showMap: Boolean, onOpenMap: () -> Unit, onCloseMap: () -> Unit) {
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
            MapScreen(logs) { id ->
                val index = logs.indexOfFirst { it.id == id }
                if (index >= 0) {
                    selectedLogId = id
                    listState.requestScrollToItem(index)
                }
                onCloseMap()
            }
            return@Column
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("나의 셋로그", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            MapButton(onOpenMap)
        }
        if (logs.isEmpty()) {
            Text("아직 저장한 셋로그가 없어요.")
        }
        val berryViewModel = viewModel {
            val source = BerryDataSource(context.filesDir, context.getString(R.string.api_url))
            BerryViewModel(BerryRepository(source), logRepository)
        }
        if (logs.isNotEmpty()) BerryScreen(logs, berryViewModel)
        // Lazy 껄룸 오랜만
        LazyColumn(state = listState, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(logs, key = { it.id }) { log ->
                LaunchedEffect(log.pokemonId) {
                    logViewModel.loadPokemon(log.pokemonId)
                }
                LogCard(
                    log = log,
                    showLocation = log.id == selectedLogId,
                    pokemon = logViewModel.pokemonById[log.pokemonId],
                    berryViewModel = berryViewModel,
                    onEdit = { logViewModel.editCaption(log) },
                    onDelete = { logViewModel.selectForDelete(log) }
                )
            }
        }
    }
    logViewModel.deleteTarget?.let { log ->
        AlertDialog(
            onDismissRequest = { logViewModel.selectForDelete(null) },
            title = { Text("이 셋로그를 삭제할까요?") },
            text = {
                Column {
                    AsyncImage(
                        model = log.photoUri,
                        contentDescription = "삭제할 셋로그 사진",
                        modifier = Modifier.fillMaxWidth().height(160.dp)
                    )
                    Text(DateFormat.format("yyyy.MM.dd a h:mm", log.savedAt).toString())
                    if (logViewModel.deleteFailed) Text("셋로그를 삭제하지 못했어요.")
                }
            },
            confirmButton = {
                TextButton(enabled = !logViewModel.deleting, onClick = logViewModel::confirmDelete) {
                    Text("삭제")
                }
            },
            dismissButton = {
                TextButton(enabled = !logViewModel.deleting, onClick = { logViewModel.selectForDelete(null) }) {
                    Text("취소")
                }
            }
        )
    }
    if (logViewModel.editingId != null) {
        AlertDialog(
            onDismissRequest = logViewModel::cancelEdit,
            title = { Text("한 줄 평 수정") },
            text = {
                OutlinedTextField(
                    value = logViewModel.draft,
                    onValueChange = logViewModel::changeCaption,
                    label = { Text("한 줄 평") },
                    singleLine = true,
                    enabled = !logViewModel.saving,
                    isError = logViewModel.saveFailed,
                    supportingText = {
                        if (logViewModel.saveFailed) Text("저장하지 못했어요. 다시 시도해 주세요.")
                    }
                )
            },
            confirmButton = {
                TextButton(enabled = !logViewModel.saving, onClick = logViewModel::saveCaption) {
                    Text(if (logViewModel.saving) "저장 중…" else "저장")
                }
            },
            dismissButton = {
                TextButton(enabled = !logViewModel.saving, onClick = logViewModel::cancelEdit) {
                    Text("취소")
                }
            }
        )
    }
}

@Composable
private fun LogCard(
    log: SetLog,
    showLocation: Boolean,
    pokemon: Root?,
    berryViewModel: BerryViewModel,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ProvideTextStyle(MaterialTheme.typography.titleMedium) {
            BerryDate(log.dateKey(), berryViewModel)
        }
        if (showLocation) {
            Text(
                text = String.format(Locale.KOREA, "위도 %.6f · 경도 %.6f", log.latitude, log.longitude),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Card {
            AsyncImage(
                model = log.photoUri,
                contentDescription = "저장한 사진",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(270.dp)
            )
            Row(
                modifier = Modifier.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (pokemon != null) {
                    AsyncImage(
                        model = pokemon.sprites.imageUrl,
                        contentDescription = null,
                        modifier = Modifier.size(52.dp)
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(pokemon?.name ?: "No. ${log.pokemonId}")
                    Text(
                        text = DateFormat.format("a h:mm", log.savedAt).toString(),
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (log.caption.isNotBlank()) Text(log.caption)
                }
                Box {
                    IconButton(onClick = { expanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "셋로그 더보기")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(
                            text = { Text("한 줄 평 수정") },
                            onClick = {
                                expanded = false
                                onEdit()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("삭제") },
                            onClick = {
                                expanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }
        }
    }
}
