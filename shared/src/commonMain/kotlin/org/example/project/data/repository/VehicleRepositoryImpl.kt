package org.example.project.data.repository

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.example.project.UpdateVehicleInfoStatusRequest
import org.example.project.UpdateVehicleInfoStatusResponse
import org.example.project.VehicleStatus
import org.example.project.VehicleStatusRequest
import org.example.project.VehicleStatusResponse
import org.example.project.data.model.AddVehicleInfoRequest
import org.example.project.data.model.AddVehicleInfoResponse
import org.example.project.data.model.VehicleBrand
import org.example.project.data.model.VehicleBrandRequest
import org.example.project.data.model.VehicleImageRequest
import org.example.project.data.model.VehicleInfoTypeModel
import org.example.project.data.model.VehicleInfoTypesResponse
import org.example.project.data.model.VehicleModel
import org.example.project.data.model.VehicleModelRequest
import org.example.project.data.model.VehiclePhoto
import org.example.project.data.model.VehicleType
import org.example.project.data.remote.api.VehicleApiService
import org.example.project.domain.repository.VehicleRepository
import org.example.project.network.NetworkResult
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TimeSource

class VehicleRepositoryImpl(
    private val vehicleApiService: VehicleApiService
): VehicleRepository {
    override suspend fun getVehicleTypes(): NetworkResult<List<VehicleType>> {
        return vehicleApiService.getVehicleTypes()
    }

    override suspend fun getVehicleBrands(vehicleTypeId: Int): NetworkResult<List<VehicleBrand>> {
        return vehicleApiService.getVehicleBrands(
            VehicleBrandRequest(
                vehicleTypeId
            )
        )
    }

    override suspend fun getVehicleModels(
        vehicleTypeId: Int,
        vehicleBrandId: Int
    ): NetworkResult<List<VehicleModel>> {
        return vehicleApiService.getVehicleModels(
            request = VehicleModelRequest(
                vehicleTypeId,
                vehicleBrandId
            )
        )
    }

    override suspend fun getVehiclePhoto(request: VehicleImageRequest): VehiclePhoto? {
        val requestLock = photoRequestLocks[(request.hashCode() and Int.MAX_VALUE) % photoRequestLocks.size]
        return requestLock.withLock {
            val cached = photoCacheLock.withLock { photoCache[request] }
            if (cached != null && cached.cachedAt.elapsedNow() < 10.minutes) {
                return@withLock cached.photo
            }

            val result = vehicleApiService.getVehicleImage(request)
            currentCoroutineContext().ensureActive()
            if (result !is NetworkResult.Success) return@withLock null

            val image = result.data
            val imageUrl = image.imageUrl?.trim()?.takeIf { it.isNotEmpty() }
            val photo = imageUrl?.let {
                val bytes = vehicleApiService.downloadVehicleImage(it)?.takeIf { bytes -> bytes.isNotEmpty() }
                    ?: return@withLock null
                VehiclePhoto(bytes, image)
            }
            if (photo == null || photo.bytes.size <= 512 * 1024) {
                photoCacheLock.withLock {
                    photoCache.remove(request)
                    photoCache[request] = CachedPhoto(photo)
                    if (photoCache.size > 32) photoCache.remove(photoCache.keys.first())
                }
            }
            photo
        }
    }

    override suspend fun addVehicleInfo(
        title: String,
        vehicleId: Int,
        typeId: Int,
        date: String,
        cycle: Int,
        status: Int
    ): NetworkResult<AddVehicleInfoResponse> {
        return vehicleApiService.addVehicleInfo(
            request = AddVehicleInfoRequest(
                title,
                vehicleId,
                typeId,
                date,
                cycle,
                status
            )
        )
    }

    override suspend fun getVehicleInfoTypes(): NetworkResult<List<VehicleInfoTypeModel>> {
        return vehicleApiService.getVehicleInfoTypes()
    }

    override suspend fun getVehicleStatuses(registrationNumber: Int?): NetworkResult<VehicleStatusResponse> {
        return vehicleApiService.getVehicleStatuses(
            VehicleStatusRequest(
                registrationNumber
            )
        )
    }

    override suspend fun getVehicleStatusDetails(id: Int): NetworkResult<VehicleStatus> {
        return vehicleApiService.getVehicleStatusDetails(id)
    }

    override suspend fun updateVehicleInfoStatus(id: Int): NetworkResult<UpdateVehicleInfoStatusResponse> {
        return vehicleApiService.updateVehicleInfoStatus(UpdateVehicleInfoStatusRequest(id))
    }

    private class CachedPhoto(val photo: VehiclePhoto?) {
        val cachedAt = TimeSource.Monotonic.markNow()
    }

    private companion object {
        val photoCache = linkedMapOf<VehicleImageRequest, CachedPhoto>()
        val photoCacheLock = Mutex()
        // Identical lookups share a lock while unrelated thumbnails can load in parallel.
        val photoRequestLocks = List(8) { Mutex() }
    }
}
