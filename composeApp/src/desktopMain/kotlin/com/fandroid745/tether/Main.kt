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

package com.fandroid745.tether

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.fandroid745.tether.di.platformModule
import com.fandroid745.tether.di.sharedModule
import org.koin.core.context.startKoin

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner

fun main() {
    startKoin {
        modules(sharedModule, platformModule)
    }

    application {
        Window(onCloseRequest = ::exitApplication, title = "Tether") {
            CompositionLocalProvider(
                LocalNavigationEventDispatcherOwner provides object : androidx.navigationevent.NavigationEventDispatcherOwner {
                    override val navigationEventDispatcher = androidx.navigationevent.NavigationEventDispatcher()
                }
            ) {
                App()
            }
        }
    }
}
