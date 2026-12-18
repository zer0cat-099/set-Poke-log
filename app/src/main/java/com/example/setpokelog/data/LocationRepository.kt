package com.example.setpokelog.data

class LocationRepository(private val locationDataSource: LocationDataSource) {
    fun isLocationEnabled() = locationDataSource.isLocationEnabled()

    fun getCurrentLocation() = locationDataSource.observeLocation()
}
