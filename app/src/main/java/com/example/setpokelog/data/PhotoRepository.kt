package com.example.setpokelog.data

import android.net.Uri

class PhotoRepository(private val photoDataSource: PhotoDataSource) {
    fun getTempPhotoUri(): Uri = photoDataSource.createTempImageUri()
}
