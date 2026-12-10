package org.example.project.data.repository

import org.example.project.data.model.ClearEmergencyConversationDto
import org.example.project.data.model.EmergencyConversationDto
import org.example.project.data.model.EmergencyQuickPromptsDto
import org.example.project.data.model.EmergencyTurnDto
import org.example.project.data.model.SendEmergencyMessageRequest
import org.example.project.data.remote.api.EmergencyApiService
import org.example.project.domain.repository.EmergencyRepository
import org.example.project.network.NetworkResult

class EmergencyRepositoryImpl(
    private val emergencyApiService: EmergencyApiService
) : EmergencyRepository {
    override suspend fun getConversation(vehicleId: Int): NetworkResult<EmergencyConversationDto> {
        return emergencyApiService.getConversation(vehicleId)
    }

    override suspend fun getQuickPrompts(vehicleId: Int?): NetworkResult<EmergencyQuickPromptsDto> {
        return emergencyApiService.getQuickPrompts(vehicleId)
    }

    override suspend fun sendMessage(
        message: String,
        photo: ByteArray?,
        vehicleId: Int,
        requestId: String
    ): NetworkResult<EmergencyTurnDto> {
        return emergencyApiService.sendMessage(
            SendEmergencyMessageRequest(message = message, photo = photo, vehicleId = vehicleId, requestId = requestId)
        )
    }

    override suspend fun clearConversation(vehicleId: Int): NetworkResult<ClearEmergencyConversationDto> {
        return emergencyApiService.clearConversation(vehicleId)
    }

    override suspend fun getPhoto(url: String): ByteArray? {
        return emergencyApiService.getPhoto(url)
    }
}
