package com.tether.app.feature.feed

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import newsreader.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun AddFeedDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var feedUrl by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.add_feed)) },
        text = {
            OutlinedTextField(
                value = feedUrl,
                onValueChange = { feedUrl = it },
                label = { Text(stringResource(Res.string.rss_feed_url)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = {
                if (feedUrl.isNotBlank()) {
                    onConfirm(feedUrl)
                }
            }) {
                Text(stringResource(Res.string.add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.cancel))
            }
        },
    )
}

@Composable
fun ImportOpmlDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var opmlText by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.import_opml)) },
        text = {
            Column {
                Text(
                    text = stringResource(Res.string.import_opml_description),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                OutlinedTextField(
                    value = opmlText,
                    onValueChange = { opmlText = it },
                    label = { Text(stringResource(Res.string.opml_content)) },
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (opmlText.isNotBlank()) {
                    onConfirm(opmlText)
                }
            }) {
                Text(stringResource(Res.string.import_action))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.cancel))
            }
        },
    )
}

@Composable
fun ExportOpmlDialog(
    opmlContent: String,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.export_opml)) },
        text = {
            Column {
                Text(
                    text = stringResource(Res.string.export_opml_description),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                OutlinedTextField(
                    value = opmlContent,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(Res.string.exported_opml)) },
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onCopy) {
                Text(stringResource(Res.string.copy_and_close))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.close))
            }
        },
    )
}
