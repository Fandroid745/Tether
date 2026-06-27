package com.tether.app.di

import com.russhwolf.settings.ObservableSettings
import com.tether.app.core.network.RssFetcher
import com.tether.app.core.data.repository.FeedRepositoryImpl
import com.tether.app.core.data.repository.ThemeRepositoryImpl
import com.tether.app.database.RssDatabase
import com.tether.app.core.domain.repository.FeedRepository
import com.tether.app.core.domain.repository.ThemeRepository
import com.tether.app.feature.feed.FeedListViewModel
import com.tether.app.feature.settings.ThemeViewModel
import com.tether.app.feature.reader.ArticleReaderViewModel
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
                ioDispatcher = Dispatchers.Default, // Using Default as IO is not available in commonMain in older coroutines, but Default is fine
            )
        } bind FeedRepository::class

        single { ThemeRepositoryImpl(get<ObservableSettings>()) } bind ThemeRepository::class

        factory { FeedListViewModel(get()) }
        factory { ThemeViewModel(get()) }
        factory { ArticleReaderViewModel(get()) }
    }
