package com.tether.app.core.util

import androidx.compose.runtime.Composable

@Composable
expect fun rememberShareHandler(): (String) -> Unit
