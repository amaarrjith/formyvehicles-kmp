package org.example.project

import kotlinx.serialization.Serializable
import org.example.project.data.model.VehicleType

import kotlinx.serialization.SerialName

@Serializable
data class VehicleStatus(
    val id: Int,
    val type: VehicleType,
    val title: String,
    val date: String,
    @SerialName("vehicle_model")
    val vehicleModel: String? = null,
    @SerialName("vehicle_name")
    val vehicleName: String? = null,
    @SerialName("reminder_time")
    val reminderTime: String? = null,
    val status: Int? = null,
    val description: VehicleStatusDescription? = null
)

@Serializable
data class VehicleStatusDescription(
    val overview: List<DescriptionOverviewItem> = emptyList(),
    val checklist: DescriptionChecklist? = null,
    @SerialName("estimated_cost")
    val estimatedCost: DescriptionEstimatedCost? = null,
    @SerialName("important_checklist")
    val importantChecklist: DescriptionChecklist? = null
)

@Serializable
data class DescriptionOverviewItem(
    val label: String = "",
    val value: String = ""
)

@Serializable
data class DescriptionChecklist(
    val title: String? = null,
    val items: List<String> = emptyList(),
    val note: String? = null
)

@Serializable
data class DescriptionEstimatedCost(
    val title: String? = null,
    val min: Int? = null,
    val max: Int? = null,
    val currency: String? = null,
    val note: String? = null
)

@Serializable
data class VehicleStatusResponse(
    val status: List<VehicleStatus> = emptyList()
)

@Serializable
data class VehicleStatusRequest(
    val id: Int? = null
)

@Serializable
data class UpdateVehicleInfoStatusRequest(
    val id: Int
)

@Serializable
data class UpdateVehicleInfoStatusResponse(
    val message: String? = null
)



@Serializable
data class ServiceCategory(
    val id: Int,
    val name: String,
    val slug: String,
    val icon: String
)