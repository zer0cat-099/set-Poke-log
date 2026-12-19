package com.example.setpokelog.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleStartEffect

@Composable
internal fun MatchRoute(
    photoViewModel: PhotoViewModel,
    locationViewModel: LocationViewModel,
    pokemonViewModel: PokemonViewModel,
    onBack: () -> Unit
) {
    val saved = photoViewModel.saveSucceeded
    val saving = photoViewModel.saving || saved == true
    val location = locationViewModel.location
    val pokemon = pokemonViewModel.pokemon
    val koreanName = pokemonViewModel.koreanName
    LifecycleStartEffect(locationViewModel) {
        if (locationViewModel.location == null) locationViewModel.checkLocation()
        onStopOrDispose { locationViewModel.cancelLocationRequest() }
    }
    BackHandler { if (!saving) onBack() }

    var artwork by remember(pokemon) { mutableStateOf(pokemon?.sprites?.other?.artwork?.url) }
    MatchScreen(
        state = MatchUiState(
            photoUri = photoViewModel.photoUri,
            caption = photoViewModel.caption,
            hasPokemon = pokemon != null,
            imageUrl = artwork ?: pokemon?.sprites?.imageUrl,
            koreanName = koreanName,
            finding = pokemonViewModel.finding,
            matchError = pokemonViewModel.matchError,
            hasLocation = location != null,
            checkingLocation = locationViewModel.checkingLocation,
            locationMessage = locationViewModel.locationMessage,
            saving = saving,
            saveFailed = saved == false
        ),
        onBack = onBack,
        onImageError = {
            if (artwork != null) artwork = null
            else if (pokemon != null) pokemonViewModel.onPokemonImageError(pokemon)
        },
        onRetryMatch = pokemonViewModel::findPokemon,
        onRetryName = pokemonViewModel::retryKoreanName,
        onRematch = {
            photoViewModel.resetSave()
            pokemonViewModel.findPokemon()
        },
        onCaptionChange = photoViewModel::changeCaption,
        onSave = {
            if (location == null) {
                locationViewModel.checkLocation()
            } else if (pokemon != null && koreanName != null) {
                photoViewModel.saveLog(pokemon.id, koreanName, location.latitude, location.longitude)
            }
        }
    )
}
