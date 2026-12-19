package com.example.setpokelog.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.setpokelog.R
import com.example.setpokelog.data.LocationDataSource
import com.example.setpokelog.data.LocationRepository
import com.example.setpokelog.data.SetLogRepository
import com.example.setpokelog.data.PhotoDataSource
import com.example.setpokelog.data.PhotoRepository
import com.example.setpokelog.data.PokemonDataSource
import com.example.setpokelog.data.PokemonRepository

private const val MATCH = "match"
private const val PHOTO = "photo"
private const val LOG_LIST = "logList"

@Composable
fun MainRoute() {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val currentRoute = entry?.destination?.route
    var showMap by rememberSaveable { mutableStateOf(false) }

    val context = LocalContext.current
    val photoViewModel = viewModel {
        PhotoViewModel(
            PhotoRepository(PhotoDataSource(context.applicationContext)),
            SetLogRepository(context.applicationContext)
        )
    }
    val locationViewModel = viewModel {
        LocationViewModel(
            LocationRepository(LocationDataSource(context.applicationContext))
        )
    }
    val pokemonViewModel = viewModel {
        PokemonViewModel(
            PokemonRepository(PokemonDataSource(context.getString(R.string.api_url)))
        )
    }

    fun openLogList(map: Boolean = false) {
        showMap = map
        if (navController.currentDestination?.route == LOG_LIST) return
        navController.navigate(LOG_LIST) {
            if (navController.currentDestination?.route == MATCH) popUpTo(PHOTO)
            launchSingleTop = true
        }
    }

    LaunchedEffect(photoViewModel.saveSucceeded) {
        if (photoViewModel.saveSucceeded == true) {
            photoViewModel.clearSavedForm()
            pokemonViewModel.resetMatch()
            locationViewModel.clearLocation()
            openLogList()
        }
    }

    Scaffold(
        containerColor = Color(0xFFFFFCF5),
        bottomBar = {
            if (currentRoute == MATCH) return@Scaffold
            NavigationBar(containerColor = Color(0xFFFFFCF5)) {
                val colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF35663A),
                    indicatorColor = Color(0xFFE5EDDE),
                    unselectedIconColor = Color.Gray
                )
                NavigationBarItem(
                    selected = currentRoute == PHOTO,
                    onClick = {
                        showMap = false
                        navController.popBackStack(PHOTO, inclusive = false)
                    },
                    icon = { Icon(Icons.Outlined.CameraAlt, contentDescription = "촬영·업로드") },
                    colors = colors
                )
                NavigationBarItem(
                    selected = currentRoute == LOG_LIST && !showMap,
                    onClick = { openLogList() },
                    icon = { Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = "모아보기") },
                    colors = colors
                )
                NavigationBarItem(
                    selected = currentRoute == LOG_LIST && showMap,
                    onClick = { openLogList(map = true) },
                    icon = { Icon(Icons.Outlined.Map, contentDescription = "지도 보기") },
                    colors = colors
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = PHOTO,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(PHOTO) {
                PhotoScreen(photoViewModel) {
                    locationViewModel.clearLocation()
                    pokemonViewModel.resetMatch()
                    pokemonViewModel.findPokemon()
                    navController.navigate(MATCH) { launchSingleTop = true }
                }
            }
            composable(MATCH) {
                if (photoViewModel.photoUri == null) {
                    LaunchedEffect(Unit) {
                        if (navController.currentDestination?.route == MATCH) {
                            navController.popBackStack()
                        }
                    }
                } else {
                    MatchScreen(photoViewModel, locationViewModel, pokemonViewModel) {
                        if (navController.currentDestination?.route == MATCH) {
                            navController.popBackStack()
                            pokemonViewModel.resetMatch()
                            locationViewModel.clearLocation()
                        }
                    }
                }
            }
            composable(LOG_LIST) {
                BackHandler(enabled = showMap) { showMap = false }
                LogListScreen(showMap, onCloseMap = { showMap = false })
            }
        }
    }
}
