package org.example.project.viewmodel

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.example.project.BaseViewModel
import org.example.project.data.model.EMERGENCY_MESSAGE_MAX_LENGTH
import org.example.project.data.model.EMERGENCY_PHOTO_MAX_BYTES
import org.example.project.data.model.EmergencyMessageDto
import org.example.project.data.model.EmergencyMessageRole
import org.example.project.data.model.EmergencyQuickPromptDto
import org.example.project.data.model.EmergencyUrgency
import org.example.project.data.model.UserVehicle
import org.example.project.data.model.VehicleImageRequest
import org.example.project.data.settings.AuthPreferences
import org.example.project.domain.repository.EmergencyRepository
import org.example.project.domain.repository.UserRepository
import org.example.project.domain.repository.VehicleRepository
import org.example.project.getLoggedInUserName
import org.example.project.isGuestUser
import org.example.project.network.NetworkResult
import org.example.project.setPersistedString
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

data class EmergencyChatMessage(
    val id: String,
    val text: String,
    val isFromUser: Boolean,
    val photo: ByteArray? = null,
    val photoUrl: String? = null,
    val suggestedReplies: List<String> = emptyList(),
    val urgency: EmergencyUrgency? = null,
    val temporaryActions: List<String> = emptyList(),
    val urgentChecks: List<String> = emptyList()
)

data class EmergencyAssistanceUiState(
    val userName: String = "",
    val vehicles: List<UserVehicle> = emptyList(),
    val selectedVehicle: UserVehicle? = null,
    val isVehiclesLoading: Boolean = false,
    val vehiclesError: String? = null,
    val isVehicleSheetOpen: Boolean = false,
    val quickPrompts: List<EmergencyQuickPromptDto>? = null,
    val isQuickPromptsLoading: Boolean = false,
    val quickPromptsError: String? = null,
    val inputText: String = "",
    val pendingPhoto: ByteArray? = null,
    val messages: List<EmergencyChatMessage> = emptyList(),
    val isConversationLoading: Boolean = false,
    val conversationError: String? = null,
    val isSending: Boolean = false,
    val sendError: String? = null,
    val isClearing: Boolean = false,
    val clearConversationError: String? = null
) {
    val canSwitchVehicle: Boolean
        get() = !isSending && !isClearing

    val canChangeConversation: Boolean
        get() = selectedVehicle != null && !isConversationLoading && conversationError == null && canSwitchVehicle

    val isDraftTooLong: Boolean
        get() = inputText.trim().length > EMERGENCY_MESSAGE_MAX_LENGTH
}

class EmergencyAssistanceViewModel(
    private val userRepository: UserRepository,
    private val authPreferences: AuthPreferences,
    private val emergencyRepository: EmergencyRepository,
    private val vehicleRepository: VehicleRepository
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(EmergencyAssistanceUiState(userName = resolveCachedUserName()))
    val uiState: StateFlow<EmergencyAssistanceUiState> = _uiState.asStateFlow()

    private var retryMessage: PendingEmergencyMessage? = null
    private val vehicleDrafts = mutableMapOf<Int, EmergencyDraft>()
    private var conversationJob: Job? = null
    private var quickPromptsJob: Job? = null

    init {
        setPersistedString("gemini_api_key", null)
        refreshContext()
    }

    private fun resolveCachedUserName(): String {
        if (isGuestUser()) return "Guest"
        return authPreferences.getUserName()?.takeIf { it.isNotBlank() }
            ?: getLoggedInUserName()
    }

    private fun refreshContext() {
        val cached = resolveCachedUserName()
        if (cached.isNotBlank()) {
            _uiState.update { it.copy(userName = cached) }
        }
        loadUserProfile()
        loadUserVehicles()
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            when (val result = userRepository.getUser()) {
                is NetworkResult.Success -> {
                    val user = result.data.user
                    authPreferences.saveUser(user)
                    val name = user.name?.takeIf { it.isNotBlank() }
                    if (name != null) {
                        _uiState.update { it.copy(userName = name) }
                    }
                }
                is NetworkResult.Error -> {
                    val fallback = resolveCachedUserName()
                    if (fallback.isNotBlank()) {
                        _uiState.update { it.copy(userName = fallback) }
                    }
                }
            }
        }
    }

    fun loadUserVehicles() {
        if (_uiState.value.isVehiclesLoading) return

        _uiState.update { it.copy(isVehiclesLoading = true, vehiclesError = null) }
        viewModelScope.launch {
            when (val result = userRepository.getUserVehicles()) {
                is NetworkResult.Success -> {
                    val list = result.data
                    val currentSelectedId = _uiState.value.selectedVehicle?.id
                    val selected = list.firstOrNull { it.id == currentSelectedId } ?: list.firstOrNull()
                    _uiState.update { it.copy(vehicles = list, isVehiclesLoading = false) }
                    updateSelectedVehicle(selected)
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isVehiclesLoading = false, vehiclesError = result.message) }
                }
            }
        }
    }

    fun onInputChange(value: String) {
        _uiState.update { it.copy(inputText = value) }
    }

    fun setPendingPhoto(photo: ByteArray?) {
        if (photo != null && photo.size > EMERGENCY_PHOTO_MAX_BYTES) {
            showPhotoPickerError("Photos must be 5 MB or smaller.")
            return
        }
        _uiState.update { it.copy(pendingPhoto = photo) }
    }

    fun showPhotoPickerError(message: String) {
        showErrorToast(message, "Photo Attachment")
    }

    fun setVehicleSheetOpen(open: Boolean) {
        if (open && !_uiState.value.canSwitchVehicle) return
        if (open && _uiState.value.vehicles.isEmpty() && _uiState.value.vehiclesError == null) {
            loadUserVehicles()
        }
        _uiState.update { it.copy(isVehicleSheetOpen = open) }
    }

    fun selectVehicle(vehicle: UserVehicle) {
        if (!_uiState.value.canSwitchVehicle) return
        _uiState.update { it.copy(isVehicleSheetOpen = false) }
        updateSelectedVehicle(vehicle)
    }

    private fun updateSelectedVehicle(vehicle: UserVehicle?) {
        val state = _uiState.value
        if (state.selectedVehicle?.id == vehicle?.id) {
            _uiState.update { it.copy(selectedVehicle = vehicle) }
            return
        }

        state.selectedVehicle?.id?.let { previousId ->
            if (state.inputText.isNotEmpty() || state.pendingPhoto != null || retryMessage != null) {
                vehicleDrafts[previousId] = EmergencyDraft(state.inputText, state.pendingPhoto, retryMessage, state.sendError)
            }
        }
        val draft = vehicle?.id?.let { vehicleDrafts.remove(it) }
        retryMessage = draft?.retryMessage
        conversationJob?.cancel()
        quickPromptsJob?.cancel()

        _uiState.update {
            it.copy(
                selectedVehicle = vehicle,
                messages = emptyList(),
                isConversationLoading = false,
                conversationError = null,
                quickPrompts = null,
                isQuickPromptsLoading = false,
                quickPromptsError = null,
                inputText = draft?.text.orEmpty(),
                pendingPhoto = draft?.photo,
                sendError = draft?.sendError,
                clearConversationError = null
            )
        }
        if (vehicle != null) loadConversation()
    }

    fun formatVehicleLabel(vehicle: UserVehicle?): String {
        if (vehicle == null) return "Select Vehicle"
        val modelText = listOf(vehicle.brand.name, vehicle.vehicleModel.name)
            .filter { it.isNotBlank() }
            .joinToString(" ")
        return if (modelText.isNotBlank()) {
            "${vehicle.registrationNumber} - $modelText"
        } else {
            vehicle.registrationNumber
        }
    }

    fun loadConversation() {
        val state = _uiState.value
        val vehicleId = state.selectedVehicle?.id ?: return
        if (state.isConversationLoading || state.isSending || state.isClearing) return

        _uiState.update { it.copy(isConversationLoading = true, conversationError = null) }
        conversationJob = viewModelScope.launch {
            val result = emergencyRepository.getConversation(vehicleId)
            ensureActive()
            when (result) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            messages = result.data.messages.map { message -> message.toChatMessage() },
                            isConversationLoading = false
                        )
                    }
                    if (result.data.messages.isEmpty()) loadQuickPrompts()
                }
                is NetworkResult.Error -> _uiState.update {
                    it.copy(isConversationLoading = false, conversationError = result.message)
                }
            }
        }
    }

    fun loadQuickPrompts() {
        val state = _uiState.value
        val vehicleId = state.selectedVehicle?.id ?: return
        if (!state.canChangeConversation || state.messages.isNotEmpty() ||
            state.isQuickPromptsLoading || state.quickPrompts != null
        ) return

        _uiState.update { it.copy(isQuickPromptsLoading = true, quickPromptsError = null) }
        quickPromptsJob = viewModelScope.launch {
            val result = emergencyRepository.getQuickPrompts(vehicleId)
            ensureActive()
            when (result) {
                is NetworkResult.Success -> _uiState.update {
                    it.copy(quickPrompts = result.data.prompts, isQuickPromptsLoading = false)
                }
                is NetworkResult.Error -> _uiState.update {
                    it.copy(isQuickPromptsLoading = false, quickPromptsError = result.message)
                }
            }
        }
    }

    fun clearConversation() {
        val state = _uiState.value
        val vehicleId = state.selectedVehicle?.id ?: return
        if (!state.canChangeConversation || state.messages.isEmpty()) return

        _uiState.update {
            it.copy(isClearing = true, clearConversationError = null)
        }
        viewModelScope.launch {
            when (val result = emergencyRepository.clearConversation(vehicleId)) {
                is NetworkResult.Success -> {
                    if (result.data.cleared) {
                        retryMessage = null
                        _uiState.update { it.copy(messages = emptyList(), isClearing = false, sendError = null) }
                        loadQuickPrompts()
                    } else {
                        _uiState.update {
                            it.copy(isClearing = false, clearConversationError = "The conversation was not cleared.")
                        }
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isClearing = false, clearConversationError = result.message) }
                }
            }
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    fun sendMessage(overrideText: String? = null) {
        val state = _uiState.value
        val vehicleId = state.selectedVehicle?.id ?: return
        if (!state.canChangeConversation) return

        val draftText = if (overrideText == null) state.inputText else null
        val text = (overrideText ?: state.inputText).trim()
        val photo = state.pendingPhoto.takeIf { overrideText == null }
        if (text.isEmpty() && photo == null) return
        if (text.length > EMERGENCY_MESSAGE_MAX_LENGTH) {
            showErrorToast("Messages can be up to 2,000 characters.", "Emergency Assistance")
            return
        }

        val existingRequestId = retryMessage?.takeIf {
            it.text == text && it.photo === photo && it.vehicleId == vehicleId
        }?.requestId
        send(PendingEmergencyMessage(text, photo, vehicleId, existingRequestId ?: Uuid.random().toString(), draftText))
    }

    fun retrySend() {
        val message = retryMessage ?: return
        val state = _uiState.value
        if (state.canChangeConversation && state.selectedVehicle?.id == message.vehicleId) send(message)
    }

    private fun send(message: PendingEmergencyMessage) {
        retryMessage = message
        val optimisticId = "pending-${message.requestId}"
        val optimisticMessage = EmergencyChatMessage(
            id = optimisticId,
            text = message.text,
            isFromUser = true,
            photo = message.photo
        )
        _uiState.update { current ->
            val updatedMessages = if (current.messages.any { it.id == optimisticId }) {
                current.messages
            } else {
                current.messages + optimisticMessage
            }
            current.copy(
                inputText = if (current.inputText == message.draftText) "" else current.inputText,
                pendingPhoto = current.pendingPhoto.takeUnless { it === message.photo },
                messages = updatedMessages,
                isSending = true,
                sendError = null,
                clearConversationError = null
            )
        }

        viewModelScope.launch {
            val result = emergencyRepository.sendMessage(message.text, message.photo, message.vehicleId, message.requestId)
            when (result) {
                is NetworkResult.Success -> {
                    retryMessage = null
                    val turn = result.data
                    _uiState.update { current ->
                        val baseMessages = current.messages.filterNot { it.id == optimisticId }
                        val transcript = if (turn.messages.isEmpty()) {
                            val sent = turn.userMessage.toChatMessage(localPhoto = message.photo)
                            (baseMessages + sent + turn.assistantMessage.toChatMessage()).distinctBy { it.id }
                        } else {
                            val localPhotos = baseMessages.associate { it.id to it.photo }
                            turn.messages.map { savedMessage ->
                                savedMessage.toChatMessage(
                                    localPhoto = if (savedMessage.id == turn.userMessage.id) message.photo
                                    else localPhotos[savedMessage.id]
                                )
                            }
                        }
                        current.copy(
                            messages = transcript,
                            isSending = false
                        )
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isSending = false, sendError = result.message) }
                }
            }
        }
    }

    internal suspend fun getPhoto(url: String): ByteArray? = emergencyRepository.getPhoto(url)

    internal suspend fun getVehiclePhoto(request: VehicleImageRequest) = vehicleRepository.getVehiclePhoto(request)

    private fun EmergencyMessageDto.toChatMessage(localPhoto: ByteArray? = null) = EmergencyChatMessage(
        id = id,
        text = structured?.message?.takeIf { it.isNotBlank() } ?: text.orEmpty(),
        isFromUser = role == EmergencyMessageRole.User,
        photo = localPhoto,
        photoUrl = attachmentUrl,
        suggestedReplies = structured?.quickReplies.orEmpty(),
        urgency = structured?.urgency,
        temporaryActions = structured?.temporaryActions.orEmpty(),
        urgentChecks = structured?.urgentChecks.orEmpty()
    )

    private data class PendingEmergencyMessage(
        val text: String,
        val photo: ByteArray?,
        val vehicleId: Int,
        val requestId: String,
        val draftText: String?
    )

    private data class EmergencyDraft(
        val text: String,
        val photo: ByteArray?,
        val retryMessage: PendingEmergencyMessage?,
        val sendError: String?
    )
}
