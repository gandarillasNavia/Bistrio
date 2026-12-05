// App.kt
package com.bistrio.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.bistrio.app.config.presentation.screen.AppUpdateGate
import com.bistrio.app.core.presentation.ConnectivityGate
import com.bistrio.app.core.presentation.ProvideImageLoader
import com.bistrio.app.core.presentation.ProvideWindowWidthClass
import com.bistrio.app.navigation.AppNavHost
import com.bistrio.ds.theme.BistrioTheme

@Composable
fun App() {
    ProvideImageLoader()
    BistrioTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            ProvideWindowWidthClass {
                AppUpdateGate { ConnectivityGate { AppNavHost() } }
            }
        }
    }
}
