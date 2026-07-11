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

package com.tether.app.di

import com.russhwolf.settings.ObservableSettings
import com.tether.app.core.data.repository.FeedRepositoryImpl
import com.tether.app.core.data.repository.ThemeRepositoryImpl
import com.tether.app.core.domain.repository.FeedRepository
import com.tether.app.core.domain.repository.ThemeRepository
import com.tether.app.core.network.RssFetcher
import com.tether.app.database.RssDatabase
import com.tether.app.feature.feed.FeedListViewModel
import com.tether.app.feature.reader.ArticleReaderViewModel
import com.tether.app.feature.settings.ThemeViewModel
import io.ktor.client.HttpClient
import kotlinx.coroutines.Dispatchers
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

expect val platformModule: Module

val sharedModule =
    module {
        single { HttpClient() }
        singleOf(::RssFetcher)

        single { RssDatabase(get()) }

        single {
            FeedRepositoryImpl(
                database = get(),
                fetcher = get(),
                ioDispatcher = Dispatchers.IO,
            )
        } bind FeedRepository::class

        single { ThemeRepositoryImpl(get<ObservableSettings>()) } bind ThemeRepository::class

        factory { FeedListViewModel(get(), get<ObservableSettings>()) }
        factory { ThemeViewModel(get()) }
        factory { ArticleReaderViewModel(get(), get()) }
        factory { com.tether.app.feature.settings.BehaviorViewModel(get<ObservableSettings>()) }
        factory { com.tether.app.feature.settings.KeywordsViewModel(get<ObservableSettings>()) }
        factory { com.tether.app.feature.settings.OpmlViewModel(get()) }
    }
