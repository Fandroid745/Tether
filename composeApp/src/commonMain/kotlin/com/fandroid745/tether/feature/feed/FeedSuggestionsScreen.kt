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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import newsreader.composeapp.generated.resources.Res
import newsreader.composeapp.generated.resources.add_feed
import newsreader.composeapp.generated.resources.category_business
import newsreader.composeapp.generated.resources.category_development
import newsreader.composeapp.generated.resources.category_entertainment
import newsreader.composeapp.generated.resources.category_gaming
import newsreader.composeapp.generated.resources.category_lifestyle
import newsreader.composeapp.generated.resources.category_science
import newsreader.composeapp.generated.resources.category_sports
import newsreader.composeapp.generated.resources.category_technology
import newsreader.composeapp.generated.resources.feed_suggestions
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedSuggestionsScreen(
    onBackClick: () -> Unit,
    onAddFeed: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedCategoryIndex by remember { mutableStateOf(0) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.feed_suggestions)) },
                navigationIcon = {
                    FilledIconButton(onClick = onBackClick, modifier = Modifier.padding(start = 8.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                )
            )
        }
    ) { padding ->
        val suggestions = listOf(
            stringResource(Res.string.category_technology) to listOf(
                "The Verge" to "https://www.theverge.com/rss/index.xml",
                "Ars Technica" to "https://feeds.arstechnica.com/arstechnica/index",
                "Wired" to "https://www.wired.com/feed/rss",
                "TechCrunch" to "https://techcrunch.com/feed/",
                "Hacker News" to "https://news.ycombinator.com/rss"
            ),
            stringResource(Res.string.category_business) to listOf(
                "Wall Street Journal" to "https://feeds.a.dj.com/rss/WSJcomUSBusiness.xml",
                "Financial Times" to "https://www.ft.com/?format=rss",
                "Harvard Business Review" to "https://feeds.hbr.org/hbr/main",
                "Economist - Business" to "https://www.economist.com/business/rss.xml",
                "CNBC" to "https://search.cnbc.com/rs/search/combinedcms/view.xml?profile=12000000&id=10001147"
            ),
            stringResource(Res.string.category_development) to listOf(
                "Smashing Magazine" to "https://www.smashingmagazine.com/feed/",
                "CSS-Tricks" to "https://css-tricks.com/feed/",
                "Android Developers Blog" to "https://feeds.feedburner.com/blogspot/hsDu",
                "InfoQ" to "https://feed.infoq.com/",
                "Kodeco (Ray Wenderlich)" to "https://www.kodeco.com/feed.xml"
            ),
            stringResource(Res.string.category_sports) to listOf(
                "ESPN Top News" to "https://www.espn.com/espn/rss/news",
                "Sky Sports" to "https://www.skysports.com/rss/12040",
                "BBC Sport" to "http://feeds.bbci.co.uk/sport/rss.xml",
                "Yahoo Sports" to "https://sports.yahoo.com/rss/",
                "CBS Sports" to "https://www.cbssports.com/rss/headlines/"
            ),
            stringResource(Res.string.category_science) to listOf(
                "NASA Breaking News" to "https://www.nasa.gov/rss/dyn/breaking_news.rss",
                "Science Daily" to "https://www.sciencedaily.com/rss/top.xml",
                "Nature" to "https://www.nature.com/nature.rss",
                "New Scientist" to "https://www.newscientist.com/feed/home/",
                "Scientific American" to "https://rss.sciam.com/ScientificAmerican-Global"
            ),
            stringResource(Res.string.category_lifestyle) to listOf(
                "Lifehacker" to "https://lifehacker.com/rss",
                "Vogue" to "https://www.vogue.com/feed/rss",
                "The Kitchn" to "https://www.thekitchn.com/main.rss",
                "Apartment Therapy" to "https://www.apartmenttherapy.com/main.rss",
                "GQ" to "https://www.gq.com/feed/rss"
            ),
            stringResource(Res.string.category_entertainment) to listOf(
                "Entertainment Weekly" to "https://ew.com/feed/",
                "Variety" to "https://variety.com/feed/",
                "The Hollywood Reporter" to "https://www.hollywoodreporter.com/feed/",
                "E! Online" to "https://www.eonline.com/syndication/feeds/rssfeeds/topstories.xml",
                "Rolling Stone" to "https://www.rollingstone.com/feed/"
            ),
            stringResource(Res.string.category_gaming) to listOf(
                "IGN" to "https://feeds.feedburner.com/ign/news",
                "Polygon" to "https://www.polygon.com/rss/index.xml",
                "Kotaku" to "https://kotaku.com/rss",
                "GameSpot" to "https://www.gamespot.com/feeds/news/",
                "Eurogamer" to "https://www.eurogamer.net/feed/news"
            )
        )

        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            ScrollableTabRow(
                selectedTabIndex = selectedCategoryIndex,
                edgePadding = 16.dp,
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                suggestions.forEachIndexed { index, (category, _) ->
                    Tab(
                        selected = selectedCategoryIndex == index,
                        onClick = { selectedCategoryIndex = index },
                        text = { Text(category) }
                    )
                }
            }

            val selectedFeeds = suggestions[selectedCategoryIndex].second

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                items(selectedFeeds) { (name, url) ->
                    ListItem(
                        headlineContent = { Text(name) },
                        supportingContent = { Text(url, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        trailingContent = {
                            IconButton(onClick = { onAddFeed(url) }) {
                                Icon(Icons.Default.Add, contentDescription = stringResource(Res.string.add_feed), tint = MaterialTheme.colorScheme.primary)
                            }
                        },
                        modifier = Modifier.clickable {
                            onAddFeed(url)
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                }
            }
        }
    }
}
