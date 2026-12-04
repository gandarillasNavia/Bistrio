package com.bistrio.app.payment.data.export

import com.bistrio.app.payment.domain.export.QrExporter
import com.bistrio.app.payment.domain.model.decodeQrImage

private const val QR_FILE_NAME = "bistrio-qr"

expect fun saveImageToGallery(bytes: ByteArray, fileName: String)

expect fun shareImage(bytes: ByteArray, fileName: String)

class PlatformQrExporter : QrExporter {
    override fun save(qrImageBase64: String): Result<Unit> =
        runCatching { saveImageToGallery(decodeQrImage(qrImageBase64), QR_FILE_NAME) }

    override fun share(qrImageBase64: String): Result<Unit> =
        runCatching { shareImage(decodeQrImage(qrImageBase64), QR_FILE_NAME) }
}
