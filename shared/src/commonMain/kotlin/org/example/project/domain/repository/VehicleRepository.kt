package org.example.project.domain.repository

import org.example.project.UpdateVehicleInfoStatusResponse
import org.example.project.VehicleStatus
import org.example.project.VehicleStatusResponse
import org.example.project.data.model.AddVehicleInfoResponse
import org.example.project.data.model.VehicleBrand
import org.example.project.data.model.VehicleImageRequest
import org.example.project.data.model.VehicleInfoTypeModel
import org.example.project.data.model.VehicleInfoTypesResponse
import org.example.project.data.model.VehicleModel
import org.example.project.data.model.VehiclePhoto
import org.example.project.data.model.VehicleType
import org.example.project.network.NetworkResult

interface VehicleRepository {
    suspend fun getVehicleTypes(): NetworkResult<List<VehicleType>>
    suspend fun getVehicleBrands(
        vehicleTypeId: Int
    ): NetworkResult<List<VehicleBrand>>
    suspend fun getVehicleModels(
        vehicleTypeId: Int,
        vehicleBrandId: Int
    ): NetworkResult<List<VehicleModel>>

    suspend fun getVehiclePhoto(request: VehicleImageRequest): VehiclePhoto?

    suspend fun addVehicleInfo(
        title: String,
        vehicleId: Int,
        typeId: Int,
        date: String,
        cycle: Int,
        status: Int
    ) : NetworkResult<AddVehicleInfoResponse>

    suspend fun getVehicleInfoTypes(): NetworkResult<List<VehicleInfoTypeModel>>

    suspend fun getVehicleStatuses(
        registrationNumber: Int? = null
    ): NetworkResult<VehicleStatusResponse>

    suspend fun getVehicleStatusDetails(
        id: Int
    ): NetworkResult<VehicleStatus>

    suspend fun updateVehicleInfoStatus(
        id: Int
    ): NetworkResult<UpdateVehicleInfoStatusResponse>
}
