package com.bistrio.app.core.data.audit

import com.bistrio.app.core.data.dto.Auditable
import kotlin.time.Clock

data class AuditFields(
    val createdAt: Long,
    val createdBy: String,
    val lastModifiedAt: Long,
    val lastModifiedBy: String
)

class AuditStamper(
    private val currentUserId: () -> String?,
    private val now: () -> Long = { Clock.System.now().toEpochMilliseconds() }
) {
    fun forCreate(): AuditFields {
        val user = requireUser()
        val time = now()
        return AuditFields(time, user, time, user)
    }

    fun forUpdate(previous: Auditable): AuditFields =
        AuditFields(previous.createdAt, previous.createdBy, now(), requireUser())

    private fun requireUser() = currentUserId() ?: error("A signed-in user is required to write data")
}
