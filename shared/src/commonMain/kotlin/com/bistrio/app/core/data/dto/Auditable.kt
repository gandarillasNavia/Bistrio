package com.bistrio.app.core.data.dto

interface Auditable {
    val createdAt: Long
    val createdBy: String
    val lastModifiedAt: Long
    val lastModifiedBy: String
}
