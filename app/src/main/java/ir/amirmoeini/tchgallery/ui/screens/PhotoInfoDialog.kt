package ir.amirmoeini.tchgallery.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.amirmoeini.tchgallery.R
import ir.amirmoeini.tchgallery.data.PhotoItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PhotoInfoDialog(photo: PhotoItem, onDismiss: () -> Unit) {
    val dateText = remember(photo.dateTaken) {
        if (photo.dateTaken <= 0) null
        else SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault()).format(Date(photo.dateTaken))
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.info_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoRow(stringResource(R.string.info_name), photo.name)
                InfoRow(stringResource(R.string.info_album), photo.album)
                InfoRow(stringResource(R.string.info_size), formatSize(photo.size))
                InfoRow(
                    stringResource(R.string.info_resolution),
                    if (photo.width > 0 && photo.height > 0) "${photo.width} × ${photo.height}"
                    else stringResource(R.string.info_unknown)
                )
                InfoRow(stringResource(R.string.info_date), dateText ?: stringResource(R.string.info_unknown))
                InfoRow(stringResource(R.string.info_path), photo.path ?: stringResource(R.string.info_unknown))
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) }
        }
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}

fun formatSize(bytes: Long): String {
    if (bytes <= 0) return "—"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    return when {
        mb >= 1 -> String.format(Locale.US, "%.2f MB", mb)
        else -> String.format(Locale.US, "%.0f KB", kb)
    }
}
