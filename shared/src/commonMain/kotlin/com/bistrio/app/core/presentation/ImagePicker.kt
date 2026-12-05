package com.bistrio.app.core.presentation

import androidx.compose.runtime.Composable

@Composable
expect fun rememberImagePicker(onPicked: (ByteArray?) -> Unit): () -> Unit
