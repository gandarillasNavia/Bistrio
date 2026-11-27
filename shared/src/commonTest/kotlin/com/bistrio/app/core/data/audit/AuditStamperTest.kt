package com.bistrio.app.core.data.audit

import com.bistrio.app.core.data.dto.Auditable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class AuditStamperTest {
    private class Doc(
        override val createdAt: Long,
        override val createdBy: String,
        override val lastModifiedAt: Long,
        override val lastModifiedBy: String
    ) : Auditable

    @Test
    fun create_setsAllFields() {
        val fields = AuditStamper({ "u1" }, { 100 }).forCreate()
        assertEquals(AuditFields(100, "u1", 100, "u1"), fields)
    }

    @Test
    fun update_keepsCreationAndChangesModification() {
        val fields = AuditStamper({ "b" }, { 50 }).forUpdate(Doc(10, "a", 10, "a"))
        assertEquals(AuditFields(10, "a", 50, "b"), fields)
    }

    @Test
    fun withoutUser_fails() {
        assertFailsWith<IllegalStateException> { AuditStamper({ null }, { 1 }).forCreate() }
    }
}
