package org.example.project.data.remote.api

import org.example.project.UpdateVehicleInfoStatusRequest
import org.example.project.UpdateVehicleInfoStatusResponse
import org.example.project.VehicleStatus
import org.example.project.VehicleStatusRequest
import org.example.project.VehicleStatusResponse
import org.example.project.data.model.AddVehicleInfoRequest
import org.example.project.data.model.AddVehicleInfoResponse
import org.example.project.data.model.GenericContentRequest
import org.example.project.data.model.VehicleBrand
import org.example.project.data.model.VehicleBrandRequest
import org.example.project.data.model.VehicleImageDto
import org.example.project.data.model.VehicleImageRequest
import org.example.project.data.model.VehicleInfoTypeModel
import org.example.project.data.model.VehicleInfoTypesResponse
import org.example.project.data.model.VehicleModel
import org.example.project.data.model.VehicleModelRequest
import org.example.project.data.model.VehicleType
import org.example.project.network.NetworkResult

interface VehicleApiService {
    suspend fun getVehicleTypes(): NetworkResult<List<VehicleType>>
    suspend fun getVehicleBrands(
        request: VehicleBrandRequest
    ): NetworkResult<List<VehicleBrand>>
    suspend fun getVehicleModels(
        request: VehicleModelRequest
    ): NetworkResult<List<VehicleModel>>
    suspend fun getVehicleImage(request: VehicleImageRequest): NetworkResult<VehicleImageDto>
    suspend fun downloadVehicleImage(url: String): ByteArray?
    suspend fun addVehicleInfo(
        request: AddVehicleInfoRequest
    ): NetworkResult<AddVehicleInfoResponse>
    suspend fun getVehicleInfoTypes(): NetworkResult<List<VehicleInfoTypeModel>>
    suspend fun getVehicleStatuses(
        request: VehicleStatusRequest
    ): NetworkResult<VehicleStatusResponse>
    suspend fun getVehicleStatusDetails(
        id: Int
    ): NetworkResult<VehicleStatus>
    suspend fun updateVehicleInfoStatus(
        request: UpdateVehicleInfoStatusRequest
    ): NetworkResult<UpdateVehicleInfoStatusResponse>
}
