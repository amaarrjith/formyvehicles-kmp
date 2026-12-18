package org.example.project.domain.repository

import org.example.project.data.model.OthersBannersResponseDto
import org.example.project.data.model.OthersEmergencyServicesResponseDto
import org.example.project.data.model.OthersServicesResponseDto
import org.example.project.network.NetworkResult

interface OthersRepository {
    suspend fun getBanners(): NetworkResult<OthersBannersResponseDto>
    suspend fun getEmergencyServices(page: Int = 1, limit: Int = 6): NetworkResult<OthersEmergencyServicesResponseDto>
    suspend fun getServices(page: Int = 1, limit: Int = 10, search: String? = null): NetworkResult<OthersServicesResponseDto>
}
