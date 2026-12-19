package com.example.setpokelog.data

import retrofit2.HttpException
import java.io.IOException

class BerryRepository(private val dataSource: BerryDataSource) {
    val candidates = berryCandidates

    suspend fun getImage(berry: BerryCandidate) = try {
        dataSource.getImage(berry)
    } catch (_: IOException) {
        null
    } catch (_: HttpException) {
        null
    }
}
