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

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.PreferencesSettings
import com.fandroid745.tether.database.RssDatabase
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
            PreferencesSettings(Preferences.userRoot().node("com.fandroid745.tether.settings"))
        }
    }
