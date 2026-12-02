package app.photobooth.storage

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import app.photobooth.R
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
 * Pictures/PhotoBooth/<yyyy-mm-dd> <no event>/
 *   <sheets>/      printed sheets
 *   <originals>/   camera photos without frame
 * ```
 *
 * Folder and file names come from strings.xml because the operator and the client see them.
 * The "no event" folder is provisional: each event gets its own folder once events exist.
 */
class PhotoRepository(context: Context) : PhotoStorage<Bitmap, Bitmap> {

    private val context = context.applicationContext
    private val resolver = this.context.contentResolver

    override suspend fun save(original: Bitmap, sheet: Bitmap) = withContext(Dispatchers.IO) {
        val now = LocalDateTime.now()
        val folder = "${Environment.DIRECTORY_PICTURES}/PhotoBooth/" +
            "${now.format(DAY)} ${text(R.string.storage_no_event_folder)}"
        val name = now.format(TIME)
        val originalUri = saveJpeg(
            original,
            "$folder/${text(R.string.storage_originals_folder)}",
            "${text(R.string.storage_original_file_prefix)}_$name.jpg",
        )
        try {
            saveJpeg(
                sheet,
                "$folder/${text(R.string.storage_sheets_folder)}",
                "${text(R.string.storage_sheet_file_prefix)}_$name.jpg",
            )
        } catch (e: Exception) {
            // A sheet and its original are saved together or not at all.
            resolver.delete(originalUri, null, null)
            throw e
        }
        Unit
    }

    private fun text(id: Int) = context.getString(id)

    private fun saveJpeg(bitmap: Bitmap, relativePath: String, fileName: String): Uri {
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
        return uri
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
        const val JPEG_QUALITY = 95
        val DAY: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS")
    }
}
