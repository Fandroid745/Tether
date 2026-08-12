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

package com.fandroid745.tether.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import newsreader.composeapp.generated.resources.Res
import newsreader.composeapp.generated.resources.onboarding_desc_1
import newsreader.composeapp.generated.resources.onboarding_desc_2
import newsreader.composeapp.generated.resources.onboarding_desc_3
import newsreader.composeapp.generated.resources.onboarding_desc_4
import newsreader.composeapp.generated.resources.onboarding_get_started
import newsreader.composeapp.generated.resources.onboarding_next
import newsreader.composeapp.generated.resources.onboarding_skip
import newsreader.composeapp.generated.resources.onboarding_title_1
import newsreader.composeapp.generated.resources.onboarding_title_2
import newsreader.composeapp.generated.resources.onboarding_title_3
import newsreader.composeapp.generated.resources.onboarding_title_4
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

data class OnboardingPage(
    val titleRes: StringResource,
    val descriptionRes: StringResource,
    val icon: ImageVector,
)

val onboardingPages =
    listOf(
        OnboardingPage(
            titleRes = Res.string.onboarding_title_1,
            descriptionRes = Res.string.onboarding_desc_1,
            icon = Icons.Default.Newspaper,
        ),
        OnboardingPage(
            titleRes = Res.string.onboarding_title_2,
            descriptionRes = Res.string.onboarding_desc_2,
            icon = Icons.Default.FilterList,
        ),
        OnboardingPage(
            titleRes = Res.string.onboarding_title_3,
            descriptionRes = Res.string.onboarding_desc_3,
            icon = Icons.Default.MenuBook,
        ),
        OnboardingPage(
            titleRes = Res.string.onboarding_title_4,
            descriptionRes = Res.string.onboarding_desc_4,
            icon = Icons.Default.CloudOff,
        ),
    )

@kotlin.OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onFinishOnboarding: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()

    Scaffold(
        bottomBar = {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val skipAlpha by androidx.compose.animation.core.animateFloatAsState(
                    targetValue = if (pagerState.currentPage != onboardingPages.lastIndex) 1f else 0f,
                )
                TextButton(
                    onClick = onFinishOnboarding,
                    enabled = pagerState.currentPage != onboardingPages.lastIndex,
                    modifier = Modifier.alpha(skipAlpha),
                ) {
                    Text(stringResource(Res.string.onboarding_skip))
                }

                // Page Indicators
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    repeat(onboardingPages.size) { iteration ->
                        val color =
                            if (pagerState.currentPage == iteration) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                    alpha = 0.3f,
                                )
                            }
                        val width by androidx.compose.animation.core.animateDpAsState(
                            targetValue = if (pagerState.currentPage == iteration) 24.dp else 8.dp,
                        )
                        Box(
                            modifier =
                                Modifier
                                    .height(8.dp)
                                    .width(width)
                                    .clip(CircleShape)
                                    .background(color),
                        )
                    }
                }

                androidx.compose.animation.AnimatedContent(
                    targetState = pagerState.currentPage == onboardingPages.lastIndex,
                ) { isLastPage ->
                    if (isLastPage) {
                        Button(onClick = onFinishOnboarding) {
                            Text(stringResource(Res.string.onboarding_get_started))
                        }
                    } else {
                        FloatingActionButton(
                            onClick = {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            elevation = FloatingActionButtonDefaults.elevation(0.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = stringResource(Res.string.onboarding_next))
                        }
                    }
                }
            }
        },
    ) { padding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) { page ->
            val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
            val scale = 1f - (kotlin.math.abs(pageOffset) * 0.2f).coerceIn(0f, 1f)

            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier =
                        Modifier.size(160.dp)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                alpha = scale
                            },
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = onboardingPages[page].icon,
                            contentDescription = null,
                            modifier = Modifier.size(80.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(48.dp))
                Text(
                    text = stringResource(onboardingPages[page].titleRes),
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(onboardingPages[page].descriptionRes),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
