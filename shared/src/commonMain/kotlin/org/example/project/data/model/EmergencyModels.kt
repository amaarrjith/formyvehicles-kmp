package org.example.project.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class EmergencyMessageRole {
    @SerialName("user") User,
    @SerialName("assistant") Assistant
}

internal const val EMERGENCY_MESSAGE_MAX_LENGTH = 2_000
internal const val EMERGENCY_PHOTO_MAX_BYTES = 5 * 1024 * 1024

@Serializable
enum class EmergencyUrgency {
    @SerialName("low") Low,
    @SerialName("medium") Medium,
    @SerialName("high") High,
    @SerialName("critical") Critical
}

@Serializable
data class EmergencyStructuredReplyDto(
    val message: String? = null,
    @SerialName("quick_replies") val quickReplies: List<String>? = null,
    val urgency: EmergencyUrgency? = null,
    @SerialName("temporary_actions") val temporaryActions: List<String>? = null,
    @SerialName("urgent_checks") val urgentChecks: List<String>? = null
)

@Serializable
data class EmergencyMessageDto(
    val id: String,
    val role: EmergencyMessageRole,
    val text: String? = null,
    @SerialName("attachment_url") val attachmentUrl: String? = null,
    val structured: EmergencyStructuredReplyDto? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class EmergencyConversationDto(
    @SerialName("conversation_id") val conversationId: Int? = null,
    @SerialName("vehicle_id") val vehicleId: Int,
    val title: String? = null,
    @SerialName("message_count") val messageCount: Int,
    val messages: List<EmergencyMessageDto>
)

@Serializable
data class EmergencyTurnDto(
    @SerialName("conversation_id") val conversationId: Int,
    @SerialName("vehicle_id") val vehicleId: Int,
    val title: String? = null,
    @SerialName("message_count") val messageCount: Int,
    @SerialName("user_message") val userMessage: EmergencyMessageDto,
    @SerialName("assistant_message") val assistantMessage: EmergencyMessageDto,
    val messages: List<EmergencyMessageDto> = emptyList()
)

@Serializable
data class EmergencyQuickPromptDto(
    val id: String,
    val title: String,
    val prompt: String,
    val icon: String? = null
)

@Serializable
data class EmergencyQuickPromptsDto(
    @SerialName("vehicle_id") val vehicleId: Int? = null,
    val prompts: List<EmergencyQuickPromptDto>
)

@Serializable
data class ClearEmergencyConversationDto(
    val cleared: Boolean,
    @SerialName("vehicle_id") val vehicleId: Int
)

data class SendEmergencyMessageRequest(
    val message: String,
    val photo: ByteArray?,
    val vehicleId: Int,
    val requestId: String
)
