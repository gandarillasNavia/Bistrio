package com.bistrio.app.payment.domain.export

interface QrExporter {
    fun save(qrImageBase64: String): Result<Unit>

    fun share(qrImageBase64: String): Result<Unit>
}
