package com.gogopro.player.goplayerpro.data

import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.gogopro.player.goplayerpro.data.model.VideoFolder
import com.gogopro.player.goplayerpro.data.model.VideoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MediaRepository(private val context: Context) {

    suspend fun loadFolders(): List<VideoFolder> = withContext(Dispatchers.IO) {
        val map = LinkedHashMap<String, MutableList<VideoItem>>()

        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        else MediaStore.Video.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.DATE_MODIFIED,
            MediaStore.Video.Media.DURATION,                 // real duration
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
                MediaStore.Video.Media.RELATIVE_PATH
            else MediaStore.Video.Media.DATA
        )

        context.contentResolver.query(
            collection, projection, null, null,
            "${MediaStore.Video.Media.DATE_MODIFIED} DESC"
        )?.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val nameCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
            val sizeCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
            val dateCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_MODIFIED)
            val durCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
            val pathCol = c.getColumnIndexOrThrow(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
                    MediaStore.Video.Media.RELATIVE_PATH else MediaStore.Video.Media.DATA
            )

            while (c.moveToNext()) {
                val id = c.getLong(idCol)
                val rawPath = c.getString(pathCol) ?: "Unknown/"
                val folderName = folderNameFrom(rawPath)

                val contentUri = Uri.withAppendedPath(collection, id.toString()).toString()

                val item = VideoItem(
                    id = id,
                    name = c.getString(nameCol) ?: "",
                    path = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) contentUri else rawPath,
                    sizeBytes = c.getLong(sizeCol),
                    dateModified = c.getLong(dateCol),
                    durationMs = c.getLong(durCol),
                    thumbnailUri = contentUri
                )
                map.getOrPut(folderName) { mutableListOf() }.add(item)
            }
        }

        map.map { (name, items) -> VideoFolder(name, name, items) }
    }

    private fun folderNameFrom(path: String): String {
        val trimmed = path.trimEnd('/')
        return trimmed.substringAfterLast('/').ifBlank { "Internal" }
    }
}