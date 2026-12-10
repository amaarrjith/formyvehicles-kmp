package org.example.project.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

data class VehicleImageRequest(
    val brand: String,
    val model: String,
    val year: Int?,
    val width: Int = 400
)

@Serializable
data class VehicleImageDto(
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("original_url") val originalUrl: String? = null,
    val attribution: VehicleImageAttribution? = null
)

@Serializable
data class VehicleImageAttribution(
    val author: String? = null,
    val license: String? = null
)

class VehiclePhoto(val bytes: ByteArray, val image: VehicleImageDto)
