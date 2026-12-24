package com.example.data

import android.content.ContentUris
import android.content.ContentResolver
import android.net.Uri
import android.provider.MediaStore

object AudioMediaUri {
    fun parse(uriString: String): Uri {
        val uri = Uri.parse(uriString)
        val baseUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val mediaId = uri.lastPathSegment?.toLongOrNull()

        require(
            uri.scheme == ContentResolver.SCHEME_CONTENT &&
                uri.authority == baseUri.authority &&
                uri.query == null &&
                uri.fragment == null &&
                uri.pathSegments.size == baseUri.pathSegments.size + 1 &&
                uri.pathSegments.dropLast(1) == baseUri.pathSegments &&
                mediaId != null &&
                mediaId > 0L,
        ) {
            "Expected a MediaStore external audio content URI."
        }

        return ContentUris.withAppendedId(baseUri, mediaId)
    }
}
