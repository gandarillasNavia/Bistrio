package com.bistrio.app.menu.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class UploadProductImageDto(val productId: String, val thumbnail: String, val medium: String)
