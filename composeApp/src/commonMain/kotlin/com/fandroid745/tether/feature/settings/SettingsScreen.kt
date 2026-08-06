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

package com.fandroid745.tether.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import newsreader.composeapp.generated.resources.Res
import newsreader.composeapp.generated.resources.about
import newsreader.composeapp.generated.resources.appearance
import newsreader.composeapp.generated.resources.appearance_desc
import newsreader.composeapp.generated.resources.behavior
import newsreader.composeapp.generated.resources.behavior_desc
import newsreader.composeapp.generated.resources.manage_feeds
import newsreader.composeapp.generated.resources.manage_feeds_desc
import newsreader.composeapp.generated.resources.settings
import newsreader.composeapp.generated.resources.version
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateToAppearance: () -> Unit,
    onNavigateToManageFeeds: () -> Unit,
    onNavigateToBehavior: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onBackClick: () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    val versionName = "1.0"

    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.settings),
                        style =
                            MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.15.sp,
                            ),
                    )
                },
                navigationIcon = {
                    FilledIconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors =
                    TopAppBarDefaults.largeTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        scrolledContainerColor = MaterialTheme.colorScheme.background,
                    ),
                scrollBehavior = scrollBehavior,
            )
        },
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    ) { paddingValues ->
        LazyColumn(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            item {
                SettingItem(
                    title = stringResource(Res.string.manage_feeds),
                    subtitle = stringResource(Res.string.manage_feeds_desc),
                    icon = Icons.Default.List,
                    onClick = onNavigateToManageFeeds,
                    isFirst = true,
                    isLast = false,
                )
            }
            item {
                SettingItem(
                    title = stringResource(Res.string.appearance),
                    subtitle = stringResource(Res.string.appearance_desc),
                    icon = Icons.Default.Palette,
                    onClick = onNavigateToAppearance,
                    isFirst = false,
                    isLast = false,
                )
            }
            item {
                SettingItem(
                    title = stringResource(Res.string.behavior),
                    subtitle = stringResource(Res.string.behavior_desc),
                    icon = Icons.Default.Settings,
                    onClick = onNavigateToBehavior,
                    isFirst = false,
                    isLast = false,
                )
            }
            item {
                SettingItem(
                    title = stringResource(Res.string.about),
                    subtitle = stringResource(Res.string.version),
                    icon = Icons.Default.Info,
                    onClick = onNavigateToAbout,
                    isFirst = false,
                    isLast = true,
                )
            }
            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
