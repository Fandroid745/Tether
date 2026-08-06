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

package com.fandroid745.tether.di

import com.russhwolf.settings.ObservableSettings
import com.fandroid745.tether.core.data.repository.FeedRepositoryImpl
import com.fandroid745.tether.core.data.repository.ThemeRepositoryImpl
import com.fandroid745.tether.core.domain.repository.FeedRepository
import com.fandroid745.tether.core.domain.repository.ThemeRepository
import com.fandroid745.tether.core.network.RssFetcher
import com.fandroid745.tether.database.RssDatabase
import com.fandroid745.tether.feature.feed.FeedListViewModel
import com.fandroid745.tether.feature.reader.ArticleReaderViewModel
import com.fandroid745.tether.feature.settings.ThemeViewModel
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
        factory { com.fandroid745.tether.feature.settings.BehaviorViewModel(get<ObservableSettings>()) }
        factory { com.fandroid745.tether.feature.settings.KeywordsViewModel(get<ObservableSettings>()) }
        factory { com.fandroid745.tether.feature.settings.OpmlViewModel(get()) }
    }
