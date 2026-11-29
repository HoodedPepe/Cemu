package info.cemu.cemu.emulation.emulatedusbdevices

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import info.cemu.cemu.common.ui.components.ScrollableDialog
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

    ScrollableDialog(
        title = tr("Select a figure"),
        onDismissRequest = onDismiss,
    ) {
        if (installedFigures.isEmpty()) {
            Text(
                text = tr("No available figures"),
                fontSize = 18.sp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(8.dp),
            )
            return@ScrollableDialog
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text(tr("Search")) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
        )

        if (isSearching) {
            if (searchResults.isEmpty()) {
                Text(
                    text = tr("No results"),
                    fontSize = 18.sp,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(8.dp),
                )
                return@ScrollableDialog
            }

            searchResults.forEach { figure ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onFigureSelected(figure)
                            onDismiss()
                        }
                        .padding(12.dp)
                ) {
                    Text(text = figure.name, fontSize = 18.sp)
                    val folder = figure.folders.joinToString("/")
                    if (folder.isNotEmpty()) {
                        Text(text = folder, fontSize = 13.sp)
                    }
                }
            }
            return@ScrollableDialog
        }

        if (currentFolder.isNotEmpty()) {
            Text(
                text = "/" + currentFolder.joinToString("/"),
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
            Text(
                text = "⬅ " + tr("Back"),
                fontSize = 18.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { currentFolder = currentFolder.dropLast(1) }
                    .padding(12.dp)
            )
        }

        subfolders.forEach { folder ->
            Text(
                text = "📁 $folder",
                fontSize = 18.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { currentFolder = currentFolder + folder }
                    .padding(12.dp)
            )
        }

        figuresInFolder.forEach { figure ->
            Text(
                text = figure.name,
                fontSize = 18.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onFigureSelected(figure)
                        onDismiss()
                    }
                    .padding(12.dp)
            )
        }
    }
}