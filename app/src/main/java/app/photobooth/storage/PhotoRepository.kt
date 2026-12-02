package app.photobooth.storage

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Saves sheets and original photos to the shared Pictures folder with MediaStore, so the
 * operator can copy them over USB:
 *
 * ```
 * Pictures/PhotoBooth/<yyyy-mm-dd> Sin evento/
 *   hojas/        printed sheets
 *   originales/   camera photos without frame
 * ```
 *
 * "Sin evento" is provisional: each event gets its own folder once events exist.
 * Folder names are in Spanish because the operator and the client see them.
 */
class PhotoRepository(context: Context) : PhotoStorage<Bitmap, Bitmap> {

    private val resolver = context.applicationContext.contentResolver

    override suspend fun save(original: Bitmap, sheet: Bitmap) = withContext(Dispatchers.IO) {
        val now = LocalDateTime.now()
        val folder = "${Environment.DIRECTORY_PICTURES}/PhotoBooth/${now.format(DAY)} $NO_EVENT_FOLDER"
        val name = now.format(TIME)
        saveJpeg(original, "$folder/originales", "original_$name.jpg")
        saveJpeg(sheet, "$folder/hojas", "hoja_$name.jpg")
    }

    private fun saveJpeg(bitmap: Bitmap, relativePath: String, fileName: String) {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, relativePath)
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val uri = resolver.insert(collection, values) ?: throw IOException("Could not create $fileName")
        try {
            writeJpeg(uri, bitmap)
            resolver.update(uri, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        }
    }

    private fun writeJpeg(uri: Uri, bitmap: Bitmap) {
        val stream = resolver.openOutputStream(uri) ?: throw IOException("Could not open $uri")
        stream.use {
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it)) {
                throw IOException("Could not encode $uri")
            }
        }
    }

    private companion object {
        const val NO_EVENT_FOLDER = "Sin evento"
        const val JPEG_QUALITY = 95
        val DAY: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS")
    }
}
