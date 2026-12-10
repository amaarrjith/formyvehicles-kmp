package org.example.project.data.remote.api

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.http.HttpHeaders
import io.ktor.http.URLProtocol
import io.ktor.http.Url
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import org.example.project.UpdateVehicleInfoStatusRequest
import org.example.project.UpdateVehicleInfoStatusResponse
import org.example.project.VehicleStatus
import org.example.project.VehicleStatusRequest
import org.example.project.VehicleStatusResponse
import org.example.project.data.model.AddVehicleInfoRequest
import org.example.project.data.model.AddVehicleInfoResponse
import org.example.project.data.model.VehicleBrand
import org.example.project.data.model.VehicleBrandRequest
import org.example.project.data.model.VehicleImageDto
import org.example.project.data.model.VehicleImageRequest
import org.example.project.data.model.VehicleInfoTypeModel
import org.example.project.data.model.VehicleInfoTypesResponse
import org.example.project.data.model.VehicleModel
import org.example.project.data.model.VehicleModelRequest
import org.example.project.data.model.VehicleType
import org.example.project.network.ApiEndpoints
import org.example.project.network.NetworkResult
import org.example.project.network.jsonBody
import org.example.project.network.safeApiCall

class VehicleApiServiceImpl(
    private val httpClient: HttpClient,
    private val imageClient: HttpClient
): VehicleApiService {
    override suspend fun getVehicleTypes(): NetworkResult<List<VehicleType>> = safeApiCall{
       httpClient.get(ApiEndpoints.VEHICLE_TYPES)
    }

    override suspend fun getVehicleBrands(request: VehicleBrandRequest): NetworkResult<List<VehicleBrand>> = safeApiCall{
        httpClient.get(ApiEndpoints.VEHICLE_BRANDS) {
            parameter("vehicle_type_id", request.vehicleTypeId)
        }
    }

    override suspend fun getVehicleModels(request: VehicleModelRequest): NetworkResult<List<VehicleModel>> = safeApiCall{
        httpClient.get(ApiEndpoints.VEHICLE_MODELS) {
            parameter("vehicle_type_id", request.vehicleTypeId)
            parameter("brand_id", request.vehicleBrandId)
        }
    }

    override suspend fun getVehicleImage(request: VehicleImageRequest): NetworkResult<VehicleImageDto> = safeApiCall {
        httpClient.get(ApiEndpoints.VEHICLE_IMAGE) {
            parameter("brand", request.brand)
            parameter("model", request.model)
            request.year?.let { parameter("year", it) }
            parameter("width", request.width)
        }
    }

    override suspend fun downloadVehicleImage(url: String): ByteArray? {
        return try {
            val imageUrl = Url(url)
            if (imageUrl.protocol != URLProtocol.HTTPS || imageUrl.host.isBlank() ||
                imageUrl.user != null || imageUrl.password != null
            ) return null

            val response = imageClient.get(imageUrl) {
                header(HttpHeaders.UserAgent, "ForMyVehicles/1.0 (https://github.com/amaarrjith/formyvehicles-kmp)")
            }
            if (response.status.isSuccess()) response.body<ByteArray>() else null
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun addVehicleInfo(request: AddVehicleInfoRequest): NetworkResult<AddVehicleInfoResponse> = safeApiCall {
        httpClient.post(ApiEndpoints.ADD_VEHICLE_INFO) {
            jsonBody(request)
        }
    }

    override suspend fun getVehicleInfoTypes(): NetworkResult<List<VehicleInfoTypeModel>> = safeApiCall {
        httpClient.get(ApiEndpoints.VEHICLE_INFO_TYPES)
    }

    override suspend fun getVehicleStatuses(request: VehicleStatusRequest): NetworkResult<VehicleStatusResponse> = safeApiCall {
        httpClient.get(ApiEndpoints.VEHICLE_INFO_LIST) {
            request.id?.let { parameter("id", it) }
        }
    }

    override suspend fun getVehicleStatusDetails(id: Int): NetworkResult<VehicleStatus> = safeApiCall {
        httpClient.get(ApiEndpoints.VEHICLE_INFO_DETAILS) {
            parameter("id", id)
        }
    }

    override suspend fun updateVehicleInfoStatus(request: UpdateVehicleInfoStatusRequest): NetworkResult<UpdateVehicleInfoStatusResponse> = safeApiCall {
        httpClient.post(ApiEndpoints.UPDATE_VEHICLE_INFO_STATUS) {
            jsonBody(request)
        }
    }
}
