package ir.amirmoeini.tchgallery.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ir.amirmoeini.tchgallery.data.AlbumItem
import ir.amirmoeini.tchgallery.data.DeleteResult
import ir.amirmoeini.tchgallery.data.FavoritesStore
import ir.amirmoeini.tchgallery.data.MediaRepository
import ir.amirmoeini.tchgallery.data.PhotoItem
import ir.amirmoeini.tchgallery.data.SettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class GalleryUiState(
    val photos: List<PhotoItem> = emptyList(),
    val albums: List<AlbumItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: Boolean = false,
    val hasLoadedOnce: Boolean = false
)

class GalleryViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = MediaRepository(app)
    private val favoritesStore = FavoritesStore(app)
    val settingsStore = SettingsStore(app)

    private val _state = MutableStateFlow(GalleryUiState())
    val state: StateFlow<GalleryUiState> = _state.asStateFlow()

    val favoriteIds: StateFlow<Set<Long>> = favoritesStore.ids

    private var lastIncludeHidden: Boolean? = null

    fun refresh(includeHidden: Boolean, force: Boolean = false) {
        if (!force && lastIncludeHidden == includeHidden && _state.value.hasLoadedOnce) return
        lastIncludeHidden = includeHidden
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = false)
            try {
                val photos = repository.loadPhotos(includeHidden)
                _state.value = GalleryUiState(
                    photos = photos,
                    albums = buildAlbums(photos),
                    isLoading = false,
                    error = false,
                    hasLoadedOnce = true
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, error = true, hasLoadedOnce = true)
            }
        }
    }

    fun toggleFavorite(id: Long) = favoritesStore.toggle(id)

    suspend fun deletePhotos(uris: List<Uri>): DeleteResult = repository.deletePhotos(uris)

    /** پس از تأیید حذف در پنجره سیستم، فهرست را دوباره می‌خوانیم. */
    fun reloadAfterExternalDelete(includeHidden: Boolean) = refresh(includeHidden, force = true)

    private fun buildAlbums(photos: List<PhotoItem>): List<AlbumItem> =
        photos.groupBy { it.album }
            .map { (name, list) -> AlbumItem(name = name, coverUri = list.first().uri, count = list.size) }
            .sortedByDescending { it.count }
}
