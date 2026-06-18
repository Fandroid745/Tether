package com.tether.app

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.tether.app.di.platformModule
import com.tether.app.di.sharedModule
import org.koin.core.context.startKoin

fun main() {
    startKoin {
        modules(sharedModule, platformModule)
    }

    application {
        Window(onCloseRequest = ::exitApplication, title = "Tether") {
            App()
        }
    }
}
