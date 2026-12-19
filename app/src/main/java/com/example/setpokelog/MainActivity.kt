package com.example.setpokelog

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.core.content.ContextCompat
import com.example.setpokelog.ui.main.MainRoute

class MainActivity : ComponentActivity() {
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
                MainRoute()
            }
        }
    }
}
