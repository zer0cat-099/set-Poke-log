package com.example.setpokelog.ui.main

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.setpokelog.R
import com.example.setpokelog.data.BerryDataSource
import com.example.setpokelog.data.BerryRepository
import com.example.setpokelog.data.database.SetLog

@Composable
fun BerryScreen(logs: List<SetLog>) {
    val context = LocalContext.current
    val berryViewModel = viewModel {
        BerryViewModel(BerryRepository(BerryDataSource(context.getString(R.string.api_url))))
    }
    val dates = remember(logs) {
        logs.map { DateFormat.format("yyyy.MM.dd", it.savedAt).toString() }.distinct()
    }
    Column {
        Text("날짜별 나무열매", style = MaterialTheme.typography.titleMedium)
        LazyRow {
            items(dates) { date ->
                TextButton(onClick = { berryViewModel.showCandidates(date) }) { Text(date) }
            }
        }
    }

    val date = berryViewModel.selectedDate ?: return
    AlertDialog(
        onDismissRequest = berryViewModel::dismiss,
        title = { Text("$date 나무열매") },
        text = {
            when {
                berryViewModel.failed -> Column {
                    Text("나무열매 정보를 불러오지 못했어요.")
                    TextButton(onClick = { berryViewModel.showCandidates(date) }) {
                        Text("다시 시도")
                    }
                }
                berryViewModel.candidates.isEmpty() -> Text("나무열매를 불러오는 중이에요.")
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(berryViewModel.candidates, key = { it.id }) { berry ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = berry.imageUrl,
                                contentDescription = null,
                                modifier = Modifier.size(56.dp)
                            )
                            Column {
                                Text("No. ${berry.id} ${berry.name}", style = MaterialTheme.typography.titleMedium)
                                Text(berry.description)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = berryViewModel::dismiss) { Text("닫기") }
        }
    )
}
