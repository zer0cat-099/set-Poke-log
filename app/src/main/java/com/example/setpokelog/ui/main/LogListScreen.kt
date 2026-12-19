package com.example.setpokelog.ui.main

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.setpokelog.R
import com.example.setpokelog.data.PokemonDataSource
import com.example.setpokelog.data.PokemonRepository
import com.example.setpokelog.data.Root
import com.example.setpokelog.data.SetLogRepository
import com.example.setpokelog.data.database.SetLog

@Composable
fun LogListScreen(showMap: Boolean, onOpenMap: () -> Unit) {
    val context = LocalContext.current
    val logViewModel = viewModel {
        LogViewModel(
            SetLogRepository(context.applicationContext),
            PokemonRepository(PokemonDataSource(context.getString(R.string.api_url)))
        )
    }
    val logs = logViewModel.logs
    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (showMap) {
            MapScreen(logs)
            return@Column
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("나의 셋로그", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            MapButton(onOpenMap)
        }
        if (logs.isEmpty()) {
            Text("아직 저장한 셋로그가 없어요.")
        }
        // Lazy 껄룸 오랜만
        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(logs, key = { it.id }) { log ->
                LaunchedEffect(log.pokemonId) {
                    logViewModel.loadPokemon(log.pokemonId)
                }
                LogCard(log, logViewModel.pokemonById[log.pokemonId])
            }
        }
    }
}

@Composable
private fun LogCard(log: SetLog, pokemon: Root?) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = DateFormat.format("yyyy.MM.dd", log.savedAt).toString(),
            style = MaterialTheme.typography.titleMedium
        )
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
                Column {
                    Text(pokemon?.name ?: "No. ${log.pokemonId}")
                    Text(
                        text = DateFormat.format("a h:mm", log.savedAt).toString(),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
