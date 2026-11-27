package com.bistrio.app.core.data.connectivity

import kotlinx.coroutines.flow.Flow

internal expect fun platformConnectivityFlow(): Flow<Boolean>
