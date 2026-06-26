package com.tether.app.di

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.PreferencesSettings
import com.tether.app.database.RssDatabase
import org.koin.core.module.Module
import org.koin.dsl.module
import java.io.File
import java.util.prefs.Preferences

actual val platformModule: Module =
    module {
        single<SqlDriver> {
            val databasePath = File(System.getProperty("user.home"), ".newsreader/RssDatabase.db")
            databasePath.parentFile.mkdirs()

            val driver = JdbcSqliteDriver(url = "jdbc:sqlite:${databasePath.absolutePath}")

            if (!databasePath.exists() || databasePath.length() == 0L) {
                RssDatabase.Schema.create(driver)
            }

            driver
        }

        single<ObservableSettings> {
            PreferencesSettings(Preferences.userRoot().node("com.tether.app.settings"))
        }
    }
