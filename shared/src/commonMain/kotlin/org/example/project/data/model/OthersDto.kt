package org.example.project.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OthersPaginationRequest(
    val page: Int = 1,
    val limit: Int = 10
)

@Serializable
data class OthersServicesRequest(
    val page: Int = 1,
    val limit: Int = 10,
    val search: String? = null
)

@Serializable
data class OthersBannerItemDto(
    val id: Int,
    val url: String
)

@Serializable
data class OthersBannersResponseDto(
    @SerialName("top_banners") val topBanners: List<OthersBannerItemDto> = emptyList(),
    @SerialName("promo_banner") val promoBanner: OthersBannerItemDto? = null
)

@Serializable
data class OthersEmergencyServiceItemDto(
    val id: Int,
    val title: String,
    @SerialName("icon_url") val iconUrl: String
)

@Serializable
data class OthersEmergencyServicesResponseDto(
    val title: String = "Emergency Services",
    @SerialName("current_page") val currentPage: Int = 1,
    @SerialName("total_pages") val totalPages: Int = 1,
    @SerialName("total_count") val totalCount: Int = 0,
    val items: List<OthersEmergencyServiceItemDto> = emptyList()
)

@Serializable
data class OthersServiceItemDto(
    val id: Int,
    val title: String,
    @SerialName("image_url") val imageUrl: String
)

@Serializable
data class OthersServiceSectionDto(
    val id: String,
    val title: String,
    @SerialName("total_count") val totalCount: Int = 0,
    val items: List<OthersServiceItemDto> = emptyList()
)

@Serializable
data class OthersServicesResponseDto(
    @SerialName("current_page") val currentPage: Int = 1,
    @SerialName("total_pages") val totalPages: Int = 1,
    @SerialName("total_count") val totalCount: Int = 0,
    val sections: List<OthersServiceSectionDto> = emptyList()
)
