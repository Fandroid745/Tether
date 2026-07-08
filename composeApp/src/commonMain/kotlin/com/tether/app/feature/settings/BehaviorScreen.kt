 *  *  Copyright (c) 2026 Dhanush Sugganahalli <dhanush41230@gmail.com>
package com.tether.app.feature.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.koinInject
import newsreader.composeapp.generated.resources.Res
import newsreader.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BehaviorScreen(
    onBackClick: () -> Unit,
    viewModel: BehaviorViewModel = koinInject()
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    val config by viewModel.config.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.behavior),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                },
                navigationIcon = {
                    FilledIconButton(
                        onClick = onBackClick,
                        modifier = Modifier.padding(start = 8.dp, top = 8.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface,
                ),
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + 16.dp,
                bottom = padding.calculateBottomPadding() + 16.dp,
                start = 16.dp,
                end = 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            item {
                SettingItemRow(
                    title = stringResource(Res.string.reader_mode_default),
                    subtitle = stringResource(Res.string.reader_mode_default_desc),
                    icon = Icons.Default.Article,
                    onClick = { viewModel.updateOpenInReaderMode(!config.openInReaderMode) },
                    trailing = {
                        SettingsSwitch(
                            isChecked = config.openInReaderMode,
                            onCheckedChange = { viewModel.updateOpenInReaderMode(it) },
                        )
                    },
                    shape = SegmentedShapes.Top,
                )
            }
            
            item {
                SettingItemRow(
                    title = stringResource(Res.string.save_for_offline),
                    subtitle = stringResource(Res.string.save_for_offline_desc),
                    icon = Icons.Default.OfflinePin,
                    onClick = { viewModel.updateSaveForOffline(!config.saveForOffline) },
                    trailing = {
                        SettingsSwitch(
                            isChecked = config.saveForOffline,
                            onCheckedChange = { viewModel.updateSaveForOffline(it) },
                        )
                    },
                    shape = SegmentedShapes.Bottom,
                )
            }
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
