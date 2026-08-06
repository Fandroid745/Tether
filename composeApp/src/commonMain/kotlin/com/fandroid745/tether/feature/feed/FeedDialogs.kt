/*
 *
 *  *  Copyright (c) 2026 Dhanush Sugganahalli <dhanush41230@gmail.com>
 *  *
 *  *  This program is free software; you can redistribute it and/or modify it under
 *  *  the terms of the GNU General Public License as published by the Free Software
 *  *  Foundation; either version 3 of the License, or (at your option) any later
 *  *  version.
 *  *
 *  *  This program is distributed in the hope that it will be useful, but WITHOUT ANY
 *  *  WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A
 *  *  PARTICULAR PURPOSE. See the GNU General Public License for more details.
 *  *
 *  *  You should have received a copy of the GNU General Public License along with
 *  *  this program.  If not, see <http://www.gnu.org/licenses/>.
 *
 */

package com.fandroid745.tether.feature.feed

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import newsreader.composeapp.generated.resources.Res
import newsreader.composeapp.generated.resources.add
import newsreader.composeapp.generated.resources.add_feed
import newsreader.composeapp.generated.resources.cancel
import newsreader.composeapp.generated.resources.close
import newsreader.composeapp.generated.resources.copy_and_close
import newsreader.composeapp.generated.resources.export_opml
import newsreader.composeapp.generated.resources.export_opml_description
import newsreader.composeapp.generated.resources.exported_opml
import newsreader.composeapp.generated.resources.import_action
import newsreader.composeapp.generated.resources.import_opml
import newsreader.composeapp.generated.resources.import_opml_description
import newsreader.composeapp.generated.resources.opml_content
import newsreader.composeapp.generated.resources.rss_feed_url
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
