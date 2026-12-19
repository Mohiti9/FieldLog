package com.example.fieldlog.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.fieldlog.domain.repository.VisitPhotoStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class InternalVisitPhotoStorage(private val context: Context) : VisitPhotoStorage {
    override suspend fun deletePhoto(path: String) = withContext(Dispatchers.IO) {
        File(path).delete()
        Unit
    }

    override suspend fun storeCompressedPhoto(contentUri: String): Result<String> = withContext(Dispatchers.IO) {
        var partialFile: File? = null
        try {
            val uri = Uri.parse(contentUri)
            val bounds = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }

            val boundsStream = context.contentResolver.openInputStream(uri)
                ?: error("Unable to read selected image")

            boundsStream.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }

            val sampleSize = calculateSampleSize(bounds.outWidth, bounds.outHeight, MAX_DIMENSION * 2)
            val options = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            }

            val bitmap = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, options)
            } ?: error("Selected file is not a supported image")

            val scaled = scaleDown(bitmap, MAX_DIMENSION)

            val directory = File(context.filesDir, "visit_photos").apply {
                mkdirs()
            }

            val destination = File(directory, "${UUID.randomUUID()}.jpg").also {
                partialFile = it
            }

            destination.outputStream().use { output ->
                check(scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)) {
                    "Unable to compress image"
                }
            }

            if (scaled !== bitmap) {
                scaled.recycle()
            }
            bitmap.recycle()

            Result.success(destination.absolutePath)
        } catch (cancelled: CancellationException) {
            partialFile?.delete()
            throw cancelled
        } catch (error: Exception) {
            partialFile?.delete()
            Result.failure(error)
        }
    }

    private fun scaleDown(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val largest = maxOf(bitmap.width, bitmap.height)
        if (largest <= maxDimension) return bitmap

        val ratio = maxDimension.toFloat() / largest
        return Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * ratio).toInt().coerceAtLeast(1),
            (bitmap.height * ratio).toInt().coerceAtLeast(1),
            true
        )
    }

    private fun calculateSampleSize(width: Int, height: Int, target: Int): Int {
        var sample = 1
        while (maxOf(width, height) / (sample * 2) >= target) {
            sample *= 2
        }
        return sample
    }

    private companion object {
        const val MAX_DIMENSION = 1440
        const val JPEG_QUALITY = 82
    }
}
