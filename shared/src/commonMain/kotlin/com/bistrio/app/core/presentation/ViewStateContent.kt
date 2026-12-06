package com.bistrio.app.core.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.state_empty_title
import com.bistrio.app.resources.state_error_generic
import com.bistrio.app.resources.state_error_offline
import com.bistrio.app.resources.state_error_title
import com.bistrio.app.resources.state_loading
import com.bistrio.app.resources.state_retry
import com.bistrio.ds.components.EmptyView
import com.bistrio.ds.components.ErrorView
import com.bistrio.ds.components.LoadingView
import org.jetbrains.compose.resources.stringResource

@Composable
fun <T> ViewStateContent(
    state: ViewState<T>,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    isEmpty: (T) -> Boolean = { false },
    empty: @Composable () -> Unit = { EmptyView(title = stringResource(Res.string.state_empty_title)) },
    loading: @Composable () -> Unit = { LoadingView(modifier, stringResource(Res.string.state_loading)) },
    content: @Composable (T) -> Unit
) {
    when (state) {
        ViewState.Loading -> loading()
        is ViewState.Error -> ErrorView(
            title = stringResource(Res.string.state_error_title),
            message = stringResource(
                if (state.error == UiError.OFFLINE) Res.string.state_error_offline else Res.string.state_error_generic
            ),
            retryText = stringResource(Res.string.state_retry),
            onRetry = onRetry,
            modifier = modifier
        )
        is ViewState.Success -> if (isEmpty(state.data)) empty() else content(state.data)
    }
}
