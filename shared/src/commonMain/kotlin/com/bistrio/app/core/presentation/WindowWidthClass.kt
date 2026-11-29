package com.bistrio.app.core.presentation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class WindowWidthClass { COMPACT, MEDIUM, EXPANDED }

private val MediumMinWidth = 600.dp
private val ExpandedMinWidth = 840.dp

fun windowWidthClassFor(width: Dp): WindowWidthClass = when {
    width < MediumMinWidth -> WindowWidthClass.COMPACT
    width < ExpandedMinWidth -> WindowWidthClass.MEDIUM
    else -> WindowWidthClass.EXPANDED
}

val LocalWindowWidthClass = compositionLocalOf { WindowWidthClass.COMPACT }

@Composable
fun ProvideWindowWidthClass(content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalWindowWidthClass provides windowWidthClassFor(maxWidth)) {
            content()
        }
    }
}
