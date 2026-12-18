package org.example.project.viewmodel

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.example.project.BaseViewModel
import org.example.project.data.model.OthersBannersResponseDto
import org.example.project.data.model.OthersEmergencyServicesResponseDto
import org.example.project.data.model.OthersServicesResponseDto
import org.example.project.domain.repository.OthersRepository
import org.example.project.location.LocationManager
import org.example.project.location.UserAddress
import org.example.project.network.NetworkResult

data class OthersUiState(
    val userAddress: UserAddress? = null,
    val isLocationLoading: Boolean = false,
    val isContentLoading: Boolean = false,
    val bannersData: OthersBannersResponseDto? = OthersBannersResponseDto(
        topBanners = listOf(
            org.example.project.data.model.OthersBannerItemDto(id = 1, url = "/storage/banners/banner2.png")
        ),
        promoBanner = org.example.project.data.model.OthersBannerItemDto(id = 2, url = "/storage/banners/banner1.png")
    ),
    val emergencyServicesData: OthersEmergencyServicesResponseDto? = OthersEmergencyServicesResponseDto(
        title = "Emergency Services",
        totalCount = 6,
        items = listOf(
            org.example.project.data.model.OthersEmergencyServiceItemDto(id = 1, title = "Towing", iconUrl = "/storage/emergency/towing.png"),
            org.example.project.data.model.OthersEmergencyServiceItemDto(id = 2, title = "Fuel Delivery", iconUrl = "/storage/emergency/fuel.png"),
            org.example.project.data.model.OthersEmergencyServiceItemDto(id = 3, title = "Flat Tire", iconUrl = "/storage/emergency/tire.png"),
            org.example.project.data.model.OthersEmergencyServiceItemDto(id = 4, title = "Battery Jump", iconUrl = "/storage/emergency/battery.png"),
            org.example.project.data.model.OthersEmergencyServiceItemDto(id = 5, title = "Lockout", iconUrl = "/storage/emergency/lockout.png"),
            org.example.project.data.model.OthersEmergencyServiceItemDto(id = 6, title = "Ambulance", iconUrl = "/storage/emergency/ambulance.png")
        )
    ),
    val servicesData: OthersServicesResponseDto? = OthersServicesResponseDto(
        currentPage = 1,
        totalPages = 1,
        totalCount = 2,
        sections = listOf(
            org.example.project.data.model.OthersServiceSectionDto(
                id = "vehicle_care",
                title = "Vehicle Care Services",
                totalCount = 10,
                items = listOf(
                    org.example.project.data.model.OthersServiceItemDto(id = 101, title = "Washing Service", imageUrl = "/storage/services/hc_1.png"),
                    org.example.project.data.model.OthersServiceItemDto(id = 102, title = "Detailing / Polishing", imageUrl = "/storage/services/hc_2.png"),
                    org.example.project.data.model.OthersServiceItemDto(id = 103, title = "Ceramic Coating", imageUrl = "/storage/services/hc_3.png")
                )
            ),
            org.example.project.data.model.OthersServiceSectionDto(
                id = "repair_maintenance",
                title = "Repair & Maintenance",
                totalCount = 12,
                items = listOf(
                    org.example.project.data.model.OthersServiceItemDto(id = 201, title = "Engine Service", imageUrl = "/storage/services/rm_1.png"),
                    org.example.project.data.model.OthersServiceItemDto(id = 202, title = "Clutch Service", imageUrl = "/storage/services/rm_2.png"),
                    org.example.project.data.model.OthersServiceItemDto(id = 203, title = "Electrical Service", imageUrl = "/storage/services/rm_3.png")
                )
            )
        )
    ),
    val contentError: String? = null
)

class OthersViewModel(
    private val locationManager: LocationManager,
    private val othersRepository: OthersRepository? = null
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(OthersUiState())
    val uiState: StateFlow<OthersUiState> = _uiState.asStateFlow()

    val userAddress: UserAddress?
        get() = _uiState.value.userAddress

    val isLoading: Boolean
        get() = _uiState.value.isLocationLoading

    val isContentLoading: Boolean
        get() = _uiState.value.isContentLoading

    init {
        fetchLocation()
        loadOthersContent()
    }

    fun loadOthersContent(search: String? = null) {
        val repo = othersRepository ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isContentLoading = true, contentError = null) }
            val bannersDeferred = async { repo.getBanners() }
            val emergencyDeferred = async { repo.getEmergencyServices(page = 1, limit = 6) }
            val servicesDeferred = async { repo.getServices(page = 1, limit = 10, search = search) }

            val bannersResult = bannersDeferred.await()
            val emergencyResult = emergencyDeferred.await()
            val servicesResult = servicesDeferred.await()

            println("OthersViewModel.loadOthersContent: banners=$bannersResult")
            println("OthersViewModel.loadOthersContent: emergency=$emergencyResult")
            println("OthersViewModel.loadOthersContent: services=$servicesResult")

            _uiState.update { current ->
                current.copy(
                    isContentLoading = false,
                    bannersData = (bannersResult as? NetworkResult.Success)?.data ?: current.bannersData,
                    emergencyServicesData = (emergencyResult as? NetworkResult.Success)?.data ?: current.emergencyServicesData,
                    servicesData = (servicesResult as? NetworkResult.Success)?.data ?: current.servicesData,
                    contentError = listOfNotNull(
                        (bannersResult as? NetworkResult.Error)?.message,
                        (emergencyResult as? NetworkResult.Error)?.message,
                        (servicesResult as? NetworkResult.Error)?.message
                    ).firstOrNull()
                )
            }
        }
    }

    fun loadServices(search: String? = null) {
        val repo = othersRepository ?: return
        viewModelScope.launch {
            val result = repo.getServices(page = 1, limit = 10, search = search)
            println("OthersViewModel.loadServices(search=$search): $result")
            if (result is NetworkResult.Success) {
                _uiState.update { it.copy(servicesData = result.data) }
            }
        }
    }

    fun fetchLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLocationLoading = true) }
            clearError()
            try {
                val address = locationManager.getCurrentAddress()
                _uiState.update { it.copy(userAddress = address) }
                if (address == null) {
                    showErrorToast("Location unavailable or permissions denied", "Location")
                }
            } catch (e: Exception) {
                showErrorToast(e.message ?: "Failed to get location", "Location")
            } finally {
                _uiState.update { it.copy(isLocationLoading = false) }
            }
        }
    }
}
