package com.example.setpokelog.data

class LocationRepository(private val locationDataSource: LocationDataSource) {
    fun getCurrentLocation() = locationDataSource.observeLocation()
}
