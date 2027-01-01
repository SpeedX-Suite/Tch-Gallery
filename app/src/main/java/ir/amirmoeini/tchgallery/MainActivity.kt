package ir.amirmoeini.tchgallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.amirmoeini.tchgallery.ui.GalleryApp
import ir.amirmoeini.tchgallery.ui.theme.TchGalleryTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ir.amirmoeini.tchgallery.ui.GalleryViewModel =
                androidx.lifecycle.viewmodel.compose.viewModel()
            val settings by viewModel.settingsStore.settings.collectAsStateWithLifecycle()
            TchGalleryTheme(mode = settings.themeMode) {
                GalleryApp(viewModel = viewModel)
            }
        }
    }
}
