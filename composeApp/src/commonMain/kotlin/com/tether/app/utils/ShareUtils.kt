package com.tether.app.utils

import androidx.compose.runtime.Composable

@Composable
expect fun rememberShareHandler(): (String) -> Unit
