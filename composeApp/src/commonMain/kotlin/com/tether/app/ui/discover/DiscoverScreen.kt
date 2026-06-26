package com.tether.app.ui.discover

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

data class CuratedFeed(
    val name: String,
    val description: String,
    val url: String,
)

data class CuratedCategory(
    val title: String,
    val feeds: List<CuratedFeed>,
)

val curatedCategories =
    listOf(
        CuratedCategory(
            title = "Technology",
            feeds =
                listOf(
                    CuratedFeed("The Verge", "Tech news, reviews, and features.", "https://www.theverge.com/rss/index.xml"),
                    CuratedFeed(
                        "Ars Technica",
                        "Serving the technologist for more than a decade.",
                        "https://feeds.arstechnica.com/arstechnica/index",
                    ),
                    CuratedFeed("Hacker News", "The best of Hacker News.", "https://hnrss.org/best"),
                ),
        ),
        CuratedCategory(
            title = "News & World",
            feeds =
                listOf(
                    CuratedFeed("NPR News", "Breaking news and features.", "https://feeds.npr.org/1001/rss.xml"),
                    CuratedFeed("BBC News", "World news and highlights.", "http://feeds.bbci.co.uk/news/world/rss.xml"),
                ),
        ),
        CuratedCategory(
            title = "Design & Culture",
            feeds =
                listOf(
                    CuratedFeed("A List Apart", "For people who make websites.", "https://alistapart.com/main/feed/"),
                    CuratedFeed("Smashing Magazine", "For web designers and developers.", "https://www.smashingmagazine.com/feed/"),
                ),
        ),
    )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    onAddFeed: (String) -> Unit,
    onBackClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Discover",
                        style =
                            MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                    )
                },
                navigationIcon = {
                    FilledIconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            items(curatedCategories) { category ->
                Column {
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp, start = 4.dp),
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    ) {
                        Column {
                            category.feeds.forEachIndexed { index, feed ->
                                DiscoverFeedItem(
                                    feed = feed,
                                    onAddClick = { onAddFeed(feed.url) },
                                )
                                if (index < category.feeds.size - 1) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DiscoverFeedItem(
    feed: CuratedFeed,
    onAddClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable { onAddClick() }
                .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = feed.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = feed.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        FilledIconButton(
            onClick = onAddClick,
            modifier = Modifier.size(36.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add ${feed.name}",
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
