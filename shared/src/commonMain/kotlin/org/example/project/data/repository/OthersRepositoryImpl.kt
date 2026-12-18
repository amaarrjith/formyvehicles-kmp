package org.example.project.data.repository

import org.example.project.data.model.OthersBannersResponseDto
import org.example.project.data.model.OthersEmergencyServicesResponseDto
import org.example.project.data.model.OthersServicesResponseDto
import org.example.project.data.remote.api.OthersApiService
import org.example.project.domain.repository.OthersRepository
import org.example.project.network.NetworkResult

class OthersRepositoryImpl(
    private val othersApiService: OthersApiService
) : OthersRepository {
    override suspend fun getBanners(): NetworkResult<OthersBannersResponseDto> =
        othersApiService.getBanners()

    override suspend fun getEmergencyServices(
        page: Int,
        limit: Int
    ): NetworkResult<OthersEmergencyServicesResponseDto> =
        othersApiService.getEmergencyServices(page = page, limit = limit)

    override suspend fun getServices(
        page: Int,
        limit: Int,
        search: String?
    ): NetworkResult<OthersServicesResponseDto> =
        othersApiService.getServices(page = page, limit = limit, search = search)
}
