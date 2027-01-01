package ir.amirmoeini.tchgallery.data

import android.net.Uri

/** یک تصویر از کتابخانه رسانه دستگاه. */
data class PhotoItem(
    val id: Long,
    val uri: Uri,
    val name: String,
    val album: String,
    val dateTaken: Long,
    val size: Long,
    val width: Int,
    val height: Int,
    val path: String?
)

/** خلاصه یک آلبوم (پوشه) برای صفحه آلبوم‌ها. */
data class AlbumItem(
    val name: String,
    val coverUri: Uri,
    val count: Int
)
