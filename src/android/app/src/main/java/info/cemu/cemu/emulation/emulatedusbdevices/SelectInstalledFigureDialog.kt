package info.cemu.cemu.emulation.emulatedusbdevices

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import info.cemu.cemu.R
import info.cemu.cemu.common.ui.localization.tr
import info.cemu.cemu.nativeinterface.NativeEmulatedUSBDevices

@Composable
fun SelectInstalledFigureDialog(
    installedFigures: Array<NativeEmulatedUSBDevices.InstalledFigure>,
    onFigureSelected: (NativeEmulatedUSBDevices.InstalledFigure) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var currentFolder by remember { mutableStateOf(emptyList<String>()) }

    val query = searchQuery.trim()
    val isSearching = query.isNotEmpty()

    val searchResults = remember(installedFigures, query) {
        if (query.isEmpty()) {
            emptyList()
        } else {
            installedFigures
                .filter { it.name.contains(query, ignoreCase = true) }
                .sortedBy { it.name.lowercase() }
        }
    }

    val subfolders = remember(installedFigures, currentFolder) {
        installedFigures
            .map { it.folders }
            .filter { it.size > currentFolder.size && it.subList(0, currentFolder.size) == currentFolder }
            .map { it[currentFolder.size] }
            .distinct()
            .sortedBy { it.lowercase() }
    }

    val figuresInFolder = remember(installedFigures, currentFolder) {
        installedFigures
            .filter { it.folders == currentFolder }
            .sortedBy { it.name.lowercase() }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 20.dp, end = 4.dp, top = 4.dp),
                ) {
                    Text(text = tr("Select a figure"), fontSize = 18.sp)
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text(tr("Search")) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp),
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = null,
                        )
                    }
                }

                if (installedFigures.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = tr("No available figures"), fontSize = 18.sp)
                    }
                    return@Column
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    if (isSearching) {
                        if (searchResults.isEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Text(
                                    text = tr("No results"),
                                    fontSize = 18.sp,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                        items(searchResults) { figure ->
                            FigureEntry(figure, showFolder = true) {
                                onFigureSelected(figure)
                                onDismiss()
                            }
                        }
                    } else {
                        if (currentFolder.isNotEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Text(
                                    text = "⬅ " + tr("Back") + "   /" + currentFolder.joinToString("/"),
                                    fontSize = 18.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { currentFolder = currentFolder.dropLast(1) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                )
                            }
                        }
                        items(subfolders) { folder ->
                            Text(
                                text = "📁 $folder",
                                fontSize = 18.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { currentFolder = currentFolder + folder }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                        items(figuresInFolder) { figure ->
                            FigureEntry(figure, showFolder = false) {
                                onFigureSelected(figure)
                                onDismiss()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FigureEntry(
    figure: NativeEmulatedUSBDevices.InstalledFigure,
    showFolder: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = figure.name,
            fontSize = 18.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (showFolder) {
            val folder = figure.folders.joinToString("/")
            if (folder.isNotEmpty()) {
                Text(
                    text = folder,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}