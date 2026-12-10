package org.example.project.data.remote.api

import org.example.project.data.model.ClearEmergencyConversationDto
import org.example.project.data.model.EmergencyConversationDto
import org.example.project.data.model.EmergencyQuickPromptsDto
import org.example.project.data.model.EmergencyTurnDto
import org.example.project.data.model.SendEmergencyMessageRequest
import org.example.project.network.NetworkResult

interface EmergencyApiService {
    suspend fun getConversation(vehicleId: Int): NetworkResult<EmergencyConversationDto>
    suspend fun getQuickPrompts(vehicleId: Int?): NetworkResult<EmergencyQuickPromptsDto>
    suspend fun sendMessage(request: SendEmergencyMessageRequest): NetworkResult<EmergencyTurnDto>
    suspend fun clearConversation(vehicleId: Int): NetworkResult<ClearEmergencyConversationDto>
    suspend fun getPhoto(url: String): ByteArray?
}
