package ir.amirmoeini.tchgallery.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.amirmoeini.tchgallery.R
import ir.amirmoeini.tchgallery.data.PhotoItem
import ir.amirmoeini.tchgallery.ui.components.EmptyState
import ir.amirmoeini.tchgallery.ui.components.ErrorState
import ir.amirmoeini.tchgallery.ui.components.PhotoGrid
import ir.amirmoeini.tchgallery.ui.screens.AlbumsScreen
import ir.amirmoeini.tchgallery.ui.screens.PhotoInfoDialog
import ir.amirmoeini.tchgallery.ui.screens.PhotoViewerScreen
import ir.amirmoeini.tchgallery.ui.screens.SettingsScreen
import kotlinx.coroutines.launch

private enum class GalleryTab(val labelRes: Int, val icon: ImageVector) {
    PHOTOS(R.string.tab_photos, Icons.Outlined.Image),
    ALBUMS(R.string.tab_albums, Icons.Outlined.PhotoLibrary),
    FAVORITES(R.string.tab_favorites, Icons.Outlined.FavoriteBorder),
    SETTINGS(R.string.tab_settings, Icons.Outlined.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryApp(viewModel: GalleryViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val settings by viewModel.settingsStore.settings.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()

    var access by remember { mutableStateOf(Permissions.accessLevel(context)) }
    var tab by rememberSaveable { mutableStateOf(GalleryTab.PHOTOS) }
    var query by rememberSaveable { mutableStateOf("") }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var albumFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedIds by remember { mutableStateOf(setOf<Long>()) }
    var pendingDelete by remember { mutableStateOf<List<PhotoItem>>(emptyList()) }
    var infoPhoto by remember { mutableStateOf<PhotoItem?>(null) }
    var viewerPhotos by remember { mutableStateOf<List<PhotoItem>?>(null) }
    var viewerIndex by remember { mutableIntStateOf(0) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { access = Permissions.accessLevel(context) }

    val deleteLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        access = Permissions.accessLevel(context)
        viewModel.reloadAfterExternalDelete(settings.showHidden)
        val ok = result.resultCode == android.app.Activity.RESULT_OK
        Toast.makeText(
            context,
            if (ok) context.getString(R.string.delete_done, pendingDelete.size)
            else context.getString(R.string.delete_failed),
            Toast.LENGTH_SHORT
        ).show()
        pendingDelete = emptyList()
        selectedIds = emptySet()
        viewerPhotos = null
    }

    LaunchedEffect(access, settings.showHidden) {
        if (access != MediaAccess.NONE) viewModel.refresh(settings.showHidden)
    }

    // بازگشت از حالت انتخاب
    BackHandler(enabled = selectedIds.isNotEmpty()) { selectedIds = emptySet() }

    val allPhotos = uiState.photos
    val photos = remember(allPhotos, albumFilter, query) {
        allPhotos.filter { p ->
            (albumFilter == null || p.album == albumFilter) &&
                (query.isBlank() ||
                    p.name.contains(query, true) ||
                    p.album.contains(query, true))
        }
    }
    val favorites = remember(allPhotos, favoriteIds) { allPhotos.filter { it.id in favoriteIds } }

    fun share(items: List<PhotoItem>) {
        if (items.isEmpty()) return
        val uris = ArrayList<Uri>(items.map { it.uri })
        val intent = if (uris.size == 1) {
            Intent(Intent.ACTION_SEND).apply {
                type = "image/*"
                putExtra(Intent.EXTRA_STREAM, uris.first())
            }
        } else {
            Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = "image/*"
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
            }
        }
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        runCatching { context.startActivity(Intent.createChooser(intent, null)) }
    }

    fun requestDelete(items: List<PhotoItem>) {
        if (items.isEmpty()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            pendingDelete = items
            val sender = runCatching {
                MediaStore.createDeleteRequest(context.contentResolver, items.map { it.uri }).intentSender
            }.getOrNull()
            if (sender != null) {
                deleteLauncher.launch(IntentSenderRequest.Builder(sender).build())
                return
            }
        }
        pendingDelete = items
    }

    // نمایشگر تمام‌صفحه
    val viewer = viewerPhotos
    if (viewer != null) {
        PhotoViewerScreen(
            photos = viewer,
            startIndex = viewerIndex,
            favoriteIds = favoriteIds,
            onBack = { viewerPhotos = null },
            onToggleFavorite = viewModel::toggleFavorite,
            onShare = { share(listOf(it)) },
            onDelete = { requestDelete(listOf(it)) },
            onInfo = { infoPhoto = it }
        )
    } else {
        Scaffold(
            topBar = {
                if (tab == GalleryTab.PHOTOS || tab == GalleryTab.FAVORITES) {
                    if (selectedIds.isNotEmpty()) {
                        TopAppBar(
                            title = { Text(stringResource(R.string.selected_count, selectedIds.size)) },
                            navigationIcon = {
                                IconButton(onClick = { selectedIds = emptySet() }) {
                                    Icon(Icons.Outlined.Close, stringResource(R.string.action_clear_selection))
                                }
                            },
                            actions = {
                                IconButton(onClick = {
                                    share(photos.filter { it.id in selectedIds })
                                }) { Icon(Icons.Outlined.Share, stringResource(R.string.action_share)) }
                                IconButton(onClick = {
                                    requestDelete(photos.filter { it.id in selectedIds })
                                }) { Icon(Icons.Outlined.Delete, stringResource(R.string.action_delete)) }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    } else {
                        TopAppBar(
                            title = {
                                Text(
                                    text = albumFilter ?: stringResource(R.string.app_name),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            navigationIcon = {
                                if (albumFilter != null) {
                                    IconButton(onClick = { albumFilter = null }) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back))
                                    }
                                }
                            },
                            actions = {
                                IconButton(onClick = { searchOpen = !searchOpen }) {
                                    Icon(Icons.Outlined.Search, stringResource(R.string.search_hint))
                                }
                            }
                        )
                    }
                }
            },
            bottomBar = {
                NavigationBar {
                    GalleryTab.entries.forEach { item ->
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = {
                                tab = item
                                selectedIds = emptySet()
                                searchOpen = false
                            },
                            icon = { Icon(item.icon, null) },
                            label = { Text(stringResource(item.labelRes)) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                if (searchOpen && (tab == GalleryTab.PHOTOS || tab == GalleryTab.FAVORITES)) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                        singleLine = true,
                        placeholder = { Text(stringResource(R.string.search_photos_hint)) },
                        leadingIcon = { Icon(Icons.Outlined.Search, null) }
                    )
                }

                when {
                    tab == GalleryTab.SETTINGS -> SettingsScreen(
                        settings = settings,
                        onThemeChange = viewModel.settingsStore::setThemeMode,
                        onColumnsChange = viewModel.settingsStore::setGridColumns,
                        onShowHiddenChange = viewModel.settingsStore::setShowHidden
                    )

                    access == MediaAccess.NONE -> PermissionGate(
                        onRequest = { permissionLauncher.launch(Permissions.requiredPermissions()) },
                        onOpenSettings = { Permissions.openAppSettings(context) }
                    )

                    uiState.isLoading && !uiState.hasLoadedOnce -> Box(
                        modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
                    ) { CircularProgressIndicator() }

                    uiState.error -> ErrorState(
                        message = stringResource(R.string.error_load),
                        retryLabel = stringResource(R.string.retry),
                        onRetry = { viewModel.refresh(settings.showHidden, force = true) }
                    )

                    tab == GalleryTab.ALBUMS -> AlbumsScreen(
                        albums = uiState.albums,
                        onOpenAlbum = { album ->
                            albumFilter = album.name
                            tab = GalleryTab.PHOTOS
                        }
                    )

                    tab == GalleryTab.FAVORITES -> {
                        if (favorites.isEmpty()) {
                            EmptyState(
                                icon = Icons.Outlined.FavoriteBorder,
                                title = stringResource(R.string.empty_favorites),
                                hint = stringResource(R.string.empty_favorites_hint)
                            )
                        } else {
                            PhotoGrid(
                                photos = favorites,
                                columns = settings.gridColumns,
                                selectionMode = selectedIds.isNotEmpty(),
                                selectedIds = selectedIds,
                                onOpen = { p ->
                                    if (selectedIds.isNotEmpty()) {
                                        selectedIds = selectedIds.toggle(p.id)
                                    } else {
                                        viewerPhotos = favorites
                                        viewerIndex = favorites.indexOf(p)
                                    }
                                },
                                onToggleSelect = { selectedIds = selectedIds.toggle(it.id) },
                                onLongPress = { selectedIds = selectedIds + it.id }
                            )
                        }
                    }

                    else -> {
                        if (photos.isEmpty()) {
                            EmptyState(
                                icon = Icons.Outlined.Image,
                                title = stringResource(
                                    if (query.isNotBlank()) R.string.empty_search else R.string.empty_gallery
                                ),
                                hint = if (query.isBlank()) stringResource(R.string.empty_gallery_hint) else null
                            )
                        } else {
                            Column {
                                if (access == MediaAccess.LIMITED) {
                                    LimitedBanner(
                                        onManage = { permissionLauncher.launch(Permissions.requiredPermissions()) }
                                    )
                                }
                                PhotoGrid(
                                    photos = photos,
                                    columns = settings.gridColumns,
                                    selectionMode = selectedIds.isNotEmpty(),
                                    selectedIds = selectedIds,
                                    onOpen = { p ->
                                        if (selectedIds.isNotEmpty()) {
                                            selectedIds = selectedIds.toggle(p.id)
                                        } else {
                                            viewerPhotos = photos
                                            viewerIndex = photos.indexOf(p)
                                        }
                                    },
                                    onToggleSelect = { selectedIds = selectedIds.toggle(it.id) },
                                    onLongPress = { selectedIds = selectedIds + it.id }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // دیالوگ تأیید حذف (برای اندروید ۱۰ و پایین‌تر یا وقتی پنجره سیستم در دسترس نیست)
    val toDelete = pendingDelete
    if (toDelete.isNotEmpty() && Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
        AlertDialog(
            onDismissRequest = { pendingDelete = emptyList() },
            title = { Text(stringResource(R.string.delete_confirm_title)) },
            text = { Text(stringResource(R.string.delete_confirm_body, toDelete.size)) },
            confirmButton = {
                TextButton(onClick = {
                    val items = toDelete
                    pendingDelete = emptyList()
                    scope.launch {
                        val result = viewModel.deletePhotos(items.map { it.uri })
                        Toast.makeText(
                            context,
                            if (result.deleted > 0) context.getString(R.string.delete_done, result.deleted)
                            else context.getString(R.string.delete_failed),
                            Toast.LENGTH_SHORT
                        ).show()
                        selectedIds = emptySet()
                        viewerPhotos = null
                        viewModel.refresh(settings.showHidden, force = true)
                    }
                }) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = emptyList() }) {
                    Text(stringResource(R.string.action_close))
                }
            }
        )
    }

    infoPhoto?.let { photo ->
        PhotoInfoDialog(photo = photo, onDismiss = { infoPhoto = null })
    }
}

private fun Set<Long>.toggle(id: Long): Set<Long> = if (id in this) this - id else this + id

@Composable
private fun PermissionGate(onRequest: () -> Unit, onOpenSettings: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Outlined.PhotoLibrary,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = stringResource(R.string.permission_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 16.dp)
        )
        Text(
            text = stringResource(R.string.permission_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )
        Button(onClick = onRequest, modifier = Modifier.padding(top = 20.dp)) {
            Text(stringResource(R.string.permission_grant))
        }
        TextButton(onClick = onOpenSettings) {
            Text(stringResource(R.string.permission_open_settings))
        }
    }
}

@Composable
private fun LimitedBanner(onManage: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.permission_limited),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onManage) { Text(stringResource(R.string.permission_manage)) }
    }
}
