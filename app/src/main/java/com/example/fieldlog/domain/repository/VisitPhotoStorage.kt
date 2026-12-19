package com.example.fieldlog.domain.repository

interface VisitPhotoStorage {
    suspend fun storeCompressedPhoto(contentUri: String): Result<String>
    suspend fun deletePhoto(path: String)
}
