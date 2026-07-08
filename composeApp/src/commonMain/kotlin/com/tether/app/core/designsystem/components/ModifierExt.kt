 *  *  Copyright (c) 2026 Dhanush Sugganahalli <dhanush41230@gmail.com>
package com.tether.app.core.designsystem.components

import androidx.compose.foundation.clickable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role

/**
 * A centralized clickable modifier that automatically injects a crisp,
 * subtle haptic tick (TextHandleMove) alongside the standard ripple effect.
 * Keeps UI screens decoupled from LocalHapticFeedback boilerplate.
 */
fun Modifier.hapticClickable(
    enabled: Boolean = true,
    role: Role? = null,
    onClick: () -> Unit,
) = composed {
    val haptic = LocalHapticFeedback.current
    this.clickable(
        enabled = enabled,
        role = role,
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
    )
}
