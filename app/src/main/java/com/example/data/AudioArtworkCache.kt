package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.util.Log
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

object AudioArtworkCache {
    private const val MAX_ARTWORK_DIMENSION = 1024
    private val artworkCache = object : LruCache<String, Bitmap>(12 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }
    private val missingArtworkCache = LruCache<String, Boolean>(256)

    suspend fun load(context: Context, mediaUri: String): Bitmap? = withContext(Dispatchers.IO) {
        artworkCache.get(mediaUri)?.let { return@withContext it }
        if (missingArtworkCache.get(mediaUri) == true) return@withContext null

        val retriever = MediaMetadataRetriever()
        var cacheMissingArtwork = true
        val imageBytes = try {
            retriever.setDataSource(context.applicationContext, AudioMediaUri.parse(mediaUri))
            retriever.embeddedPicture
        } catch (exception: IOException) {
            cacheMissingArtwork = false
            Log.w(TAG, "Unable to read embedded artwork for $mediaUri.", exception)
            null
        } catch (exception: IllegalArgumentException) {
            cacheMissingArtwork = false
            Log.w(TAG, "Invalid audio URI while reading artwork: $mediaUri.", exception)
            null
        } catch (exception: SecurityException) {
            cacheMissingArtwork = false
            Log.w(TAG, "Permission denied while reading artwork for $mediaUri.", exception)
            null
        } catch (exception: IllegalStateException) {
            cacheMissingArtwork = false
            Log.w(TAG, "Media metadata retriever failed for $mediaUri.", exception)
            null
        } finally {
            try {
                retriever.release()
            } catch (exception: IllegalStateException) {
                cacheMissingArtwork = false
                Log.w(TAG, "Unable to release metadata retriever for $mediaUri.", exception)
            }
        }

        val bitmap = try {
            imageBytes?.let(::decodeArtwork)
        } catch (exception: IllegalArgumentException) {
            cacheMissingArtwork = false
            Log.w(TAG, "Unable to decode embedded artwork for $mediaUri.", exception)
            null
        }
        if (bitmap == null) {
            if (cacheMissingArtwork) missingArtworkCache.put(mediaUri, true)
        } else {
            artworkCache.put(mediaUri, bitmap)
        }
        bitmap
    }

    private fun decodeArtwork(bytes: ByteArray): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)

        var sampleSize = 1
        while (
            bounds.outWidth / sampleSize > MAX_ARTWORK_DIMENSION ||
            bounds.outHeight / sampleSize > MAX_ARTWORK_DIMENSION
        ) {
            sampleSize *= 2
        }

        return BitmapFactory.decodeByteArray(
            bytes,
            0,
            bytes.size,
            BitmapFactory.Options().apply { inSampleSize = sampleSize },
        )
    }

    private const val TAG = "AudioArtworkCache"
}
