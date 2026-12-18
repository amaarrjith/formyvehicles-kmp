package org.example.project.data.remote.api

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import org.example.project.data.model.OthersBannersResponseDto
import org.example.project.data.model.OthersEmergencyServicesResponseDto
import org.example.project.data.model.OthersPaginationRequest
import org.example.project.data.model.OthersServicesRequest
import org.example.project.data.model.OthersServicesResponseDto
import org.example.project.network.ApiEndpoints
import org.example.project.network.NetworkResult
import org.example.project.network.safeApiCall

class OthersApiServiceImpl(
    private val httpClient: HttpClient
) : OthersApiService {

    override suspend fun getBanners(): NetworkResult<OthersBannersResponseDto> = safeApiCall {
        httpClient.get(ApiEndpoints.OTHERS_BANNERS)
    }

    override suspend fun getEmergencyServices(
        page: Int,
        limit: Int
    ): NetworkResult<OthersEmergencyServicesResponseDto> = safeApiCall {
        httpClient.post(ApiEndpoints.OTHERS_EMERGENCY_SERVICES) {
            contentType(ContentType.Application.Json)
            setBody(OthersPaginationRequest(page = page, limit = limit))
        }
    }

    override suspend fun getServices(
        page: Int,
        limit: Int,
        search: String?
    ): NetworkResult<OthersServicesResponseDto> = safeApiCall {
        httpClient.post(ApiEndpoints.OTHERS_SERVICES) {
            contentType(ContentType.Application.Json)
            setBody(OthersServicesRequest(page = page, limit = limit, search = search?.takeIf { it.isNotBlank() }))
        }
    }
}
