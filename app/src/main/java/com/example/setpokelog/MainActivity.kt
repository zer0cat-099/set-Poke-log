package com.example.setpokelog

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.setpokelog.data.BerryDataSource
import com.example.setpokelog.data.BerryRepository
import com.example.setpokelog.data.LocationDataSource
import com.example.setpokelog.data.LocationRepository
import com.example.setpokelog.data.PhotoDataSource
import com.example.setpokelog.data.PhotoRepository
import com.example.setpokelog.data.PokemonDataSource
import com.example.setpokelog.data.PokemonRepository
import com.example.setpokelog.data.SetLogRepository
import com.example.setpokelog.ui.main.BerryDialog
import com.example.setpokelog.ui.main.BerryViewModel
import com.example.setpokelog.ui.main.DeleteLogDialog
import com.example.setpokelog.ui.main.EditCaptionDialog
import com.example.setpokelog.ui.main.LocationViewModel
import com.example.setpokelog.ui.main.LogListScreen
import com.example.setpokelog.ui.main.LogListUiState
import com.example.setpokelog.ui.main.LogViewModel
import com.example.setpokelog.ui.main.MapScreen
import com.example.setpokelog.ui.main.MatchScreen
import com.example.setpokelog.ui.main.MatchUiState
import com.example.setpokelog.ui.main.PhotoScreen
import com.example.setpokelog.ui.main.PhotoViewModel
import com.example.setpokelog.ui.main.PokemonViewModel

private const val MATCH = "match"
private const val PHOTO = "photo"
private const val LOG_LIST = "logList"

class MainActivity : ComponentActivity() {
    private val matchFlowFactory = viewModelFactory {
        initializer {
            PhotoViewModel(
                PhotoRepository(PhotoDataSource(applicationContext)),
                SetLogRepository(applicationContext)
            )
        }
        initializer {
            LocationViewModel(LocationRepository(LocationDataSource(applicationContext)))
        }
        initializer {
            PokemonViewModel(PokemonRepository(PokemonDataSource(getString(R.string.api_url))))
        }
    }
    private val photoViewModel by viewModels<PhotoViewModel> { matchFlowFactory }
    private val locationViewModel by viewModels<LocationViewModel> { matchFlowFactory }
    private val pokemonViewModel by viewModels<PokemonViewModel> { matchFlowFactory }

    private val locationPermissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )
    private val requestLocation = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.any { it }) showMainScreen() else finishAndRemoveTask()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val granted = locationPermissions.any {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
        if (granted) {
            showMainScreen()
        } else if (savedInstanceState?.getBoolean("requestingLocation") != true) {
            requestLocation.launch(locationPermissions)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("requestingLocation", requestingLocation)
        super.onSaveInstanceState(outState)
    }

    private var requestingLocation = true

    private fun showMainScreen() {
        if (!requestingLocation) return
        requestingLocation = false
        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                val entry by navController.currentBackStackEntryAsState()
                val currentRoute = entry?.destination?.route
                val showMap = rememberSaveable { mutableStateOf(false) }

                fun openLogList(map: Boolean = false) {
                    showMap.value = map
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
                        if (currentRoute != MATCH) {
                            BottomBar(
                                currentRoute = currentRoute,
                                showMap = showMap.value,
                                onPhoto = {
                                    showMap.value = false
                                    navController.popBackStack(PHOTO, inclusive = false)
                                },
                                onLogList = { openLogList() },
                                onMap = { openLogList(map = true) }
                            )
                        }
                    }
                ) { innerPadding ->
                    AppNavHost(
                        navController = navController,
                        showMapState = showMap,
                        onCloseMap = { showMap.value = false },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    @Composable
    private fun BottomBar(
        currentRoute: String?,
        showMap: Boolean,
        onPhoto: () -> Unit,
        onLogList: () -> Unit,
        onMap: () -> Unit
    ) {
        NavigationBar(containerColor = Color(0xFFFFFCF5)) {
            val colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF35663A),
                indicatorColor = Color(0xFFE5EDDE),
                unselectedIconColor = Color.Gray
            )
            NavigationBarItem(
                selected = currentRoute == PHOTO,
                onClick = onPhoto,
                icon = { Icon(Icons.Outlined.CameraAlt, contentDescription = "촬영·업로드") },
                colors = colors
            )
            NavigationBarItem(
                selected = currentRoute == LOG_LIST && !showMap,
                onClick = onLogList,
                icon = { Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = "모아보기") },
                colors = colors
            )
            NavigationBarItem(
                selected = currentRoute == LOG_LIST && showMap,
                onClick = onMap,
                icon = { Icon(Icons.Outlined.Map, contentDescription = "지도 보기") },
                colors = colors
            )
        }
    }

    @Composable
    private fun AppNavHost(
        navController: NavHostController,
        showMapState: State<Boolean>,
        onCloseMap: () -> Unit,
        modifier: Modifier
    ) {
        NavHost(navController = navController, startDestination = PHOTO, modifier = modifier) {
            composable(PHOTO) {
                fun onPhotoReady() {
                    locationViewModel.clearLocation()
                    pokemonViewModel.resetMatch()
                    pokemonViewModel.findPokemon()
                    navController.navigate(MATCH) { launchSingleTop = true }
                }

                val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
                    photoViewModel.onPictureResult(success)
                    if (success && photoViewModel.photoUri != null) onPhotoReady()
                }
                val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
                    if (uri != null) {
                        photoViewModel.setPickImage(uri)
                        onPhotoReady()
                    }
                }

                PhotoScreen(
                    onTakePhoto = {
                        try {
                            camera.launch(photoViewModel.prepareTakePicture())
                        } catch (_: SecurityException) {
                            photoViewModel.onPictureResult(false)
                            Toast.makeText(this@MainActivity, "카메라 사용 권한을 확인해 주세요.", Toast.LENGTH_SHORT).show()
                        } catch (_: ActivityNotFoundException) {
                            photoViewModel.onPictureResult(false)
                            Toast.makeText(this@MainActivity, "촬영할 카메라 앱이 없어요.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onPickPhoto = {
                        gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                )
            }
            composable(MATCH) {
                if (photoViewModel.photoUri == null) {
                    LaunchedEffect(Unit) {
                        if (navController.currentDestination?.route == MATCH) {
                            navController.popBackStack()
                        }
                    }
                    return@composable
                }

                fun onBack() {
                    if (navController.currentDestination?.route == MATCH) {
                        navController.popBackStack()
                        pokemonViewModel.resetMatch()
                        locationViewModel.clearLocation()
                    }
                }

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
                    onBack = ::onBack,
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
            composable(LOG_LIST) { entry ->
                val showMap by showMapState
                BackHandler(enabled = showMap, onBack = onCloseMap)
                // 목록과 지도에서 공유하고, 목록을 백 스택에서 제거할 때 함께 정리한다.
                val logRepository = remember { SetLogRepository(applicationContext) }
                val logViewModel = viewModel(viewModelStoreOwner = entry) {
                    LogViewModel(
                        logRepository,
                        PokemonRepository(PokemonDataSource(getString(R.string.api_url)))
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

                    val berryViewModel = viewModel(viewModelStoreOwner = entry) {
                        val source = BerryDataSource(filesDir, getString(R.string.api_url))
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
        }
    }
}
