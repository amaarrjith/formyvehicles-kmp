package org.example.project.domain.repository

import org.example.project.data.model.ClearEmergencyConversationDto
import org.example.project.data.model.EmergencyConversationDto
import org.example.project.data.model.EmergencyQuickPromptsDto
import org.example.project.data.model.EmergencyTurnDto
import org.example.project.network.NetworkResult

interface EmergencyRepository {
    suspend fun getConversation(vehicleId: Int): NetworkResult<EmergencyConversationDto>
    suspend fun getQuickPrompts(vehicleId: Int?): NetworkResult<EmergencyQuickPromptsDto>
    suspend fun sendMessage(
        message: String,
        photo: ByteArray?,
        vehicleId: Int,
        requestId: String
    ): NetworkResult<EmergencyTurnDto>
    suspend fun clearConversation(vehicleId: Int): NetworkResult<ClearEmergencyConversationDto>
    suspend fun getPhoto(url: String): ByteArray?
}
