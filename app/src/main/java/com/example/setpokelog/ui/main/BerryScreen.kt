package com.example.setpokelog.ui.main

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.setpokelog.data.database.SetLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal fun SetLog.dateKey() = SimpleDateFormat("yyyy.MM.dd", Locale.ROOT).format(Date(savedAt))

@Composable
fun BerryDate(date: String, berryViewModel: BerryViewModel) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(date)
        val berry = berryViewModel.berriesByDate[date] ?: return@Row
        val image = berryViewModel.imageFor(berry.id)
        if (image == null) {
            Text(" · ${berry.name}")
        } else {
            AsyncImage(image, berry.name, Modifier.size(32.dp))
        }
    }
}

@Composable
fun BerryScreen(logs: List<SetLog>, berryViewModel: BerryViewModel) {
    val dates = remember(logs) {
        logs.map { it.dateKey() }.distinct()
    }
    Column {
        Text("날짜별 나무열매", style = MaterialTheme.typography.titleMedium)
        LazyRow {
            items(dates) { date ->
                TextButton(onClick = { berryViewModel.showCandidates(date) }) {
                    BerryDate(date, berryViewModel)
                }
            }
        }
    }

    val date = berryViewModel.selectedDate ?: return
    AlertDialog(
        onDismissRequest = berryViewModel::dismiss,
        title = {
            Column {
                Text("$date 나무열매")
                if (berryViewModel.saveFailed) {
                    Text("저장하지 못했어요. 다시 선택해 주세요.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(berryViewModel.candidates, key = { it.id }) { berry ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable(enabled = !berryViewModel.saving) {
                            berryViewModel.selectBerry(berry.id)
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = berryViewModel.imageFor(berry.id),
                            contentDescription = null,
                            modifier = Modifier.size(56.dp)
                        )
                        Column {
                            val selected = berryViewModel.berriesByDate[date] == berry
                            Text(
                                if (selected) "${berry.name} (선택됨)" else berry.name,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(berry.description)
                        }
                    }
                }
                if (berryViewModel.failed) {
                    Log.e("berryImage", "베리 이미지를 불러오는 데 실패했습니다.")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = berryViewModel::dismiss) { Text("닫기") }
        }
    )
}
