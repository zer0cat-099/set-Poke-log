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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.setpokelog.data.BerryCandidate
import com.example.setpokelog.data.database.SetLog
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal fun SetLog.dateKey() = SimpleDateFormat("yyyy.MM.dd", Locale.ROOT).format(Date(savedAt))

@Composable
fun BerryDate(date: String, berry: BerryCandidate?, image: File?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(date)
        if (berry == null) return@Row
        if (image == null) {
            Text(" · ${berry.name}")
        } else {
            AsyncImage(image, berry.name, Modifier.size(32.dp))
        }
    }
}

@Composable
fun BerryScreen(
    dates: List<String>,
    berriesByDate: Map<String, BerryCandidate>,
    images: Map<Int, File?>,
    onDateClick: (String) -> Unit
) {
    LazyRow {
        items(dates) { date ->
            val berry = berriesByDate[date]
            TextButton(onClick = { onDateClick(date) }) {
                BerryDate(date, berry, berry?.let { images[it.id] })
            }
        }
    }
}

@Composable
internal fun BerryDialog(
    date: String,
    candidates: List<BerryCandidate>,
    selectedBerry: BerryCandidate?,
    images: Map<Int, File?>,
    saving: Boolean,
    saveFailed: Boolean,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    if (images.containsValue(null)) {
        LaunchedEffect(Unit) {
            Log.e("berryImage", "베리 이미지를 불러오는 데 실패했습니다.")
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("$date 나무열매")
                if (saveFailed) {
                    Text("저장하지 못했어요. 다시 선택해 주세요.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(candidates, key = { it.id }) { berry ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable(enabled = !saving) {
                            onSelect(berry.id)
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = images[berry.id],
                            contentDescription = null,
                            modifier = Modifier.size(56.dp)
                        )
                        Column {
                            val selected = selectedBerry == berry
                            Text(
                                if (selected) "${berry.name} (선택됨)" else berry.name,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(berry.description)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("닫기") }
        }
    )
}
