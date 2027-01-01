package ir.amirmoeini.tchgallery.data

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * خواندن تصاویر از MediaStore.
 * هیچ داده‌ای به بیرون ارسال نمی‌شود؛ تنها خواندن محلی.
 */
class MediaRepository(private val context: Context) {

    private val resolver: ContentResolver get() = context.contentResolver

    suspend fun loadPhotos(includeHidden: Boolean): List<PhotoItem> = withContext(Dispatchers.IO) {
        val collection: Uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val projection = buildProjection()
        val sortOrder = "${MediaStore.Images.Media.DATE_MODIFIED} DESC"

        val items = ArrayList<PhotoItem>()
        resolver.query(collection, projection, null, null, sortOrder)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_MODIFIED)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
            val wCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
            val hCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
            val bucketCol = cursor.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
            val pathCol = cursor.getColumnIndex(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) MediaStore.Images.Media.RELATIVE_PATH
                else MediaStore.Images.Media.DATA
            )

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val album = cursor.getStringOrNull(bucketCol) ?: "—"
                if (!includeHidden && album.startsWith(".")) continue
                val path = cursor.getStringOrNull(pathCol)
                if (!includeHidden && path?.contains("/.") == true) continue

                items.add(
                    PhotoItem(
                        id = id,
                        uri = ContentUris.withAppendedId(collection, id),
                        name = cursor.getStringOrNull(nameCol) ?: "image_$id",
                        album = album,
                        dateTaken = cursor.getLong(dateCol) * 1000L,
                        size = cursor.getLong(sizeCol),
                        width = cursor.getInt(wCol),
                        height = cursor.getInt(hCol),
                        path = path
                    )
                )
            }
        }
        items
    }

    private fun buildProjection(): Array<String> {
        val cols = mutableListOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATE_MODIFIED,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.HEIGHT,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME
        )
        cols.add(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) MediaStore.Images.Media.RELATIVE_PATH
            else MediaStore.Images.Media.DATA
        )
        return cols.toTypedArray()
    }

    /** حذف تصاویر. در اندروید ۱۱+ پنجره تأیید سیستم نمایش داده می‌شود. */
    suspend fun deletePhotos(uris: List<Uri>): DeleteResult = withContext(Dispatchers.IO) {
        var deleted = 0
        var needsConsent = false
        for (uri in uris) {
            try {
                deleted += resolver.delete(uri, null, null)
            } catch (e: SecurityException) {
                needsConsent = true
            } catch (e: Exception) {
                // از حذف ادامه می‌دهیم تا بقیه تصاویر حذف شوند
            }
        }
        DeleteResult(deleted, needsConsent)
    }

    private fun android.database.Cursor.getStringOrNull(index: Int): String? =
        if (index >= 0 && !isNull(index)) getString(index) else null
}

data class DeleteResult(val deleted: Int, val needsSystemConsent: Boolean)
