package com.bistrio.app.core.presentation

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.state_loading
import com.bistrio.ds.components.BistrioCard
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource

private const val PULSE_MILLIS = 900
private const val PULSE_FROM = 0.35f
private const val PULSE_TO = 0.9f
private const val LAST_LINE_WIDTH = 0.45f
private const val FIRST_LINE_WIDTH = 0.65f
private val StillAlpha = mutableStateOf(0.6f)

private val LocalSkeletonAlpha = compositionLocalOf<State<Float>> { StillAlpha }

@Composable
private fun SkeletonPulse(content: @Composable () -> Unit) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha = transition.animateFloat(
        initialValue = PULSE_FROM,
        targetValue = PULSE_TO,
        animationSpec = infiniteRepeatable(tween(PULSE_MILLIS, easing = LinearEasing), RepeatMode.Reverse),
        label = "skeletonAlpha"
    )
    CompositionLocalProvider(LocalSkeletonAlpha provides alpha, content = content)
}

@Composable
fun SkeletonBlock(modifier: Modifier = Modifier, shape: RoundedCornerShape = RoundedCornerShape(8.dp)) {
    val alpha by LocalSkeletonAlpha.current
    Box(
        modifier
            .alpha(alpha)
            .background(MaterialTheme.colorScheme.surfaceVariant, shape)
    )
}

@Composable
private fun SkeletonCard(lines: Int) {
    BistrioCard(Modifier.fillMaxWidth()) {
        repeat(lines) { index ->
            val width = when (index) {
                0 -> FIRST_LINE_WIDTH
                lines - 1 -> LAST_LINE_WIDTH
                else -> 1f
            }
            SkeletonBlock(Modifier.fillMaxWidth(if (lines == 1) 1f else width).height(if (index == 0) 20.dp else 14.dp))
        }
    }
}

@Composable
fun CardsSkeleton(
    modifier: Modifier = Modifier,
    count: Int = 6,
    lines: Int = 3,
    header: (@Composable () -> Unit)? = null
) {
    val spacing = BistrioTheme.spacing
    val description = stringResource(Res.string.state_loading)
    SkeletonPulse {
        Column(
            modifier.fillMaxSize().semantics(mergeDescendants = true) { contentDescription = description }
        ) {
            header?.invoke()
            LazyVerticalGrid(
                columns = CardGridCells,
                userScrollEnabled = false,
                contentPadding = PaddingValues(spacing.large),
                verticalArrangement = Arrangement.spacedBy(spacing.medium),
                horizontalArrangement = Arrangement.spacedBy(spacing.medium)
            ) {
                items((0 until count).toList()) { SkeletonCard(lines) }
            }
        }
    }
}
