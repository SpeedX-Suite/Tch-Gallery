package ir.amirmoeini.tchgallery.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** نگهداری شناسه تصاویر محبوب در حافظه محلی برنامه. */
class FavoritesStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _ids = MutableStateFlow(readIds())

    val ids: StateFlow<Set<Long>> = _ids.asStateFlow()

    fun toggle(id: Long) {
        val current = _ids.value
        val updated = if (id in current) current - id else current + id
        _ids.value = updated
        prefs.edit().putString(KEY_IDS, updated.joinToString(",")).apply()
    }

    private fun readIds(): Set<Long> =
        prefs.getString(KEY_IDS, null)
            ?.split(",")
            ?.mapNotNull { it.toLongOrNull() }
            ?.toSet()
            ?: emptySet()

    private companion object {
        const val PREFS_NAME = "tch_gallery_prefs"
        const val KEY_IDS = "favorite_ids"
    }
}
