package com.example.setpokelog.ui.main

import android.text.format.DateFormat
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.setpokelog.data.BerryCandidate
import com.example.setpokelog.data.Root
import com.example.setpokelog.data.database.SetLog
import java.io.File
import java.util.Locale

internal data class LogListUiState(
    val logs: List<SetLog>,
    val selectedLogId: Long?,
    val expandedLogId: Long?,
    val pokemonById: Map<Int, Root>,
    val berriesByDate: Map<String, BerryCandidate>,
    val berryImages: Map<Int, File?>
)

@Composable
internal fun LogListScreen(
    state: LogListUiState,
    listState: LazyListState,
    onDateClick: (String) -> Unit,
    onLoadPokemon: (Int) -> Unit,
    onMenuChange: (Long?) -> Unit,
    onEdit: (SetLog) -> Unit,
    onDelete: (SetLog) -> Unit
) {
    val logs = state.logs
    Text("나의 셋로그", style = MaterialTheme.typography.titleLarge)
    if (logs.isEmpty()) {
        Text("아직 저장한 셋로그가 없어요.")
    } else {
        val dates = remember(logs) { logs.map { it.dateKey() }.distinct() }
        BerryScreen(dates, state.berriesByDate, state.berryImages, onDateClick)
    }
    LazyColumn(state = listState, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        items(logs, key = { it.id }) { log ->
            LaunchedEffect(log.pokemonId) { onLoadPokemon(log.pokemonId) }
            val date = log.dateKey()
            val berry = state.berriesByDate[date]
            LogCard(
                log = log,
                date = date,
                showLocation = log.id == state.selectedLogId,
                pokemon = state.pokemonById[log.pokemonId],
                berry = berry,
                berryImage = berry?.let { state.berryImages[it.id] },
                expanded = log.id == state.expandedLogId,
                onExpandedChange = { onMenuChange(if (it) log.id else null) },
                onEdit = { onEdit(log) },
                onDelete = { onDelete(log) }
            )
        }
    }
}

@Composable
internal fun DeleteLogDialog(
    log: SetLog,
    deleting: Boolean,
    deleteFailed: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("이 셋로그를 삭제할까요?") },
        text = {
            Column {
                AsyncImage(
                    model = log.photoUri,
                    contentDescription = "삭제할 셋로그 사진",
                    modifier = Modifier.fillMaxWidth().height(160.dp)
                )
                Text(DateFormat.format("yyyy.MM.dd a h:mm", log.savedAt).toString())
                if (deleteFailed) Text("셋로그를 삭제하지 못했어요.")
            }
        },
        confirmButton = {
            TextButton(enabled = !deleting, onClick = onConfirm) {
                Text("삭제")
            }
        },
        dismissButton = {
            TextButton(enabled = !deleting, onClick = onDismiss) {
                Text("취소")
            }
        }
    )
}

@Composable
internal fun EditCaptionDialog(
    draft: String,
    saving: Boolean,
    saveFailed: Boolean,
    onCaptionChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("한 줄 평 수정") },
        text = {
            OutlinedTextField(
                value = draft,
                onValueChange = onCaptionChange,
                label = { Text("한 줄 평") },
                singleLine = true,
                enabled = !saving,
                isError = saveFailed,
                supportingText = {
                    if (saveFailed) Text("저장하지 못했어요. 다시 시도해 주세요.")
                }
            )
        },
        confirmButton = {
            TextButton(enabled = !saving, onClick = onSave) {
                Text(if (saving) "저장 중…" else "저장")
            }
        },
        dismissButton = {
            TextButton(enabled = !saving, onClick = onDismiss) {
                Text("취소")
            }
        }
    )
}

@Composable
private fun LogCard(
    log: SetLog,
    date: String,
    showLocation: Boolean,
    pokemon: Root?,
    berry: BerryCandidate?,
    berryImage: File?,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ProvideTextStyle(MaterialTheme.typography.titleMedium) {
            BerryDate(date, berry, berryImage)
        }
        if (showLocation) {
            LaunchedEffect(log.id) {
                Log.i("셋로그 위치", String.format(Locale.KOREA, "위도 %.6f · 경도 %.6f", log.latitude, log.longitude))
            }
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
                    Text(log.koreanName ?: pokemon?.name ?: "No. ${log.pokemonId}")
                    Text(
                        text = DateFormat.format("a h:mm", log.savedAt).toString(),
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (log.caption.isNotBlank()) Text(log.caption)
                }
                Box {
                    IconButton(onClick = { onExpandedChange(true) }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "셋로그 더보기")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { onExpandedChange(false) }) {
                        DropdownMenuItem(
                            text = { Text("한 줄 평 수정") },
                            onClick = {
                                onExpandedChange(false)
                                onEdit()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("삭제") },
                            onClick = {
                                onExpandedChange(false)
                                onDelete()
                            }
                        )
                    }
                }
            }
        }
    }
}
