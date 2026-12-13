package ru.mks14.devlook.data.network.dto

import kotlinx.serialization.Serializable
import java.util.Base64

@Serializable
data class BlobDto(
    val sha: String,
    val size: Long,
    val content: String,
    val encoding: String,
)


fun BlobDto.toDomain(): String = when (encoding) {
    "base64" -> String(Base64.getMimeDecoder().decode(content), Charsets.UTF_8)
    "utf-8" -> content
    else -> error("Blob is too large or has unsupported encoding")
}