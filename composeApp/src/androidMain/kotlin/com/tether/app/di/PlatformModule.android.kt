package com.tether.app.di

import android.preference.PreferenceManager
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.SharedPreferencesSettings
import com.tether.app.database.RssDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

@Suppress("DEPRECATION")
actual val platformModule: Module =
    module {
        single<SqlDriver> {
            AndroidSqliteDriver(
                schema = RssDatabase.Schema,
                context = androidContext(),
                name = "RssDatabase.db",
            )
        }
        single<ObservableSettings> {
            SharedPreferencesSettings(
                PreferenceManager.getDefaultSharedPreferences(androidContext()),
            )
        }
    }
