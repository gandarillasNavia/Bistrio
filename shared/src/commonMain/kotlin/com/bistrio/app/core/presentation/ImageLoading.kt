package com.bistrio.app.core.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.request.crossfade
import coil3.compose.setSingletonImageLoaderFactory
import coil3.memory.MemoryCache
import coil3.disk.DiskCache
import coil3.network.ktor3.KtorNetworkFetcherFactory
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import okio.FileSystem
val CardImageHeight = 120.dp

private const val MEMORY_CACHE_PERCENT = 0.25
private const val DISK_CACHE_BYTES = 50L * 1024 * 1024
private const val CONNECT_TIMEOUT_MS = 10_000L
private const val REQUEST_TIMEOUT_MS = 20_000L

@Composable
fun ProvideImageLoader() {
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components {
                add(
                    KtorNetworkFetcherFactory(httpClient = {
                        HttpClient {
                            install(HttpTimeout) {
                                connectTimeoutMillis = CONNECT_TIMEOUT_MS
                                requestTimeoutMillis = REQUEST_TIMEOUT_MS
                            }
                        }
                    })
                )
            }
            .memoryCache { MemoryCache.Builder().maxSizePercent(context, MEMORY_CACHE_PERCENT).build() }
            .diskCache {
                DiskCache.Builder()
                    .directory(FileSystem.SYSTEM_TEMPORARY_DIRECTORY.resolve("bistrio_images"))
                    .maxSizeBytes(DISK_CACHE_BYTES)
                    .build()
            }
            .crossfade(true)
            .build()
    }
}

@Composable
fun ProductImage(url: String, contentDescription: String?, modifier: Modifier = Modifier) {
    if (url.isBlank()) return
    val colors = MaterialTheme.colorScheme
    Box(modifier.clip(MaterialTheme.shapes.small).background(colors.surfaceVariant)) {
        AsyncImage(
            model = url,
            contentDescription = contentDescription,
            placeholder = ColorPainter(colors.surfaceVariant),
            error = ColorPainter(colors.errorContainer),
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
    }
}
