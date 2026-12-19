package com.example.setpokelog.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

private const val PHOTO = "photo"
private const val LOG_LIST = "logList"

@Composable
fun MainRoute() {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val currentRoute = entry?.destination?.route
    var showMap by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = Color(0xFFFFFCF5),
        bottomBar = {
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
                    selected = currentRoute == LOG_LIST,
                    onClick = {
                        showMap = false
                        navController.navigate(LOG_LIST) { launchSingleTop = true }
                    },
                    icon = { Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = "모아보기") },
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
            composable(PHOTO) { PhotoScreen() }
            composable(LOG_LIST) {
                BackHandler(enabled = showMap) { showMap = false }
                LogListScreen(showMap, onOpenMap = { showMap = true }, onCloseMap = { showMap = false })
            }
        }
    }
}
