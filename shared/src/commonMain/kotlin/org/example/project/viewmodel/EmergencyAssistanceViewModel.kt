package org.example.project.viewmodel

import androidx.lifecycle.viewModelScope
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.example.project.BaseViewModel
import org.example.project.data.model.UserVehicle
import org.example.project.data.settings.AuthPreferences
import org.example.project.domain.repository.UserRepository
import org.example.project.getLoggedInUserName
import org.example.project.getPersistedString
import org.example.project.isGuestUser
import org.example.project.network.NetworkResult
import org.example.project.network.createExternalHttpClient
import org.example.project.setPersistedString

data class EmergencyChatMessage(
    val id: Long,
    val text: String,
    val isFromUser: Boolean,
    val modelUsed: String? = null
)

data class EmergencyAssistanceUiState(
    val userName: String = "",
    val vehicles: List<UserVehicle> = emptyList(),
    val selectedVehicle: UserVehicle? = null,
    val isVehiclesLoading: Boolean = false,
    val isVehicleSheetOpen: Boolean = false,
    val isQuickActionsSheetOpen: Boolean = false,
    val isApiKeySheetOpen: Boolean = false,
    val apiKeyInput: String = "",
    val hasApiKey: Boolean = false,
    val inputText: String = "",
    val messages: List<EmergencyChatMessage> = emptyList(),
    val isSending: Boolean = false
)

@Serializable
private data class GeminiPart(
    val text: String
)

@Serializable
private data class GeminiContent(
    val role: String? = null,
    val parts: List<GeminiPart> = emptyList()
)

@Serializable
private data class GeminiGenerateRequest(
    val systemInstruction: GeminiContent? = null,
    val contents: List<GeminiContent>
)

@Serializable
private data class GeminiCandidate(
    val content: GeminiContent? = null
)

@Serializable
private data class GeminiErrorDetail(
    val code: Int? = null,
    val message: String? = null,
    val status: String? = null
)

@Serializable
private data class GeminiGenerateResponse(
    val candidates: List<GeminiCandidate> = emptyList(),
    val error: GeminiErrorDetail? = null
)

/**
 * ViewModel for the Figma Emergency AI Assistance screen (20:3018).
 * Loads user profile & vehicles, manages vehicle selection, and sends emergency
 * queries to Gemini (gemini-3.5-flash with gemini-3.5-flash-lite fallback)
 * when a Gemini API key is configured in local preferences.
 */
class EmergencyAssistanceViewModel(
    private val userRepository: UserRepository,
    private val authPreferences: AuthPreferences
) : BaseViewModel() {

    private companion object {
        const val KEY_GEMINI_API_KEY = "gemini_api_key"
        const val DEFAULT_GEMINI_API_KEY = ""
        const val PRIMARY_MODEL = "gemini-3.5-flash"
        const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
    }

    private val externalHttpClient: HttpClient by lazy { createExternalHttpClient() }
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }
    private var nextMessageId = 1L

    private fun resolveApiKey(): String {
        return getPersistedString(KEY_GEMINI_API_KEY)?.trim()?.takeIf { it.isNotBlank() }
            ?: DEFAULT_GEMINI_API_KEY
    }

    private val initialApiKey = resolveApiKey()

    private val _uiState = MutableStateFlow(
        EmergencyAssistanceUiState(
            userName = resolveCachedUserName(),
            apiKeyInput = initialApiKey,
            hasApiKey = initialApiKey.isNotBlank()
        )
    )
    val uiState: StateFlow<EmergencyAssistanceUiState> = _uiState.asStateFlow()

    val quickEmergencyPrompts: List<String> = listOf(
        "Yellow Warning Light",
        "Flat Tire Help",
        "Dead Battery / Won't Start",
        "Engine Overheating",
        "Brake / ABS Warning",
        "Roadside Accident Checklist"
    )

    init {
        refreshContext()
    }

    private fun resolveCachedUserName(): String {
        if (isGuestUser()) return "Guest"
        return authPreferences.getUserName()?.takeIf { it.isNotBlank() }
            ?: getLoggedInUserName()
    }

    fun refreshContext() {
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

    private fun loadUserVehicles() {
        viewModelScope.launch {
            _uiState.update { it.copy(isVehiclesLoading = true) }
            when (val result = userRepository.getUserVehicles()) {
                is NetworkResult.Success -> {
                    val list = result.data
                    val currentSelectedId = _uiState.value.selectedVehicle?.id
                    val selected = list.firstOrNull { it.id == currentSelectedId } ?: list.firstOrNull()
                    _uiState.update {
                        it.copy(
                            vehicles = list,
                            selectedVehicle = selected,
                            isVehiclesLoading = false
                        )
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(isVehiclesLoading = false) }
                }
            }
        }
    }

    fun onInputChange(value: String) {
        _uiState.update { it.copy(inputText = value) }
    }

    fun setVehicleSheetOpen(open: Boolean) {
        if (open && _uiState.value.vehicles.isEmpty() && !_uiState.value.isVehiclesLoading) {
            loadUserVehicles()
        }
        _uiState.update { it.copy(isVehicleSheetOpen = open) }
    }

    fun selectVehicle(vehicle: UserVehicle) {
        _uiState.update {
            it.copy(
                selectedVehicle = vehicle,
                isVehicleSheetOpen = false
            )
        }
    }

    fun setQuickActionsSheetOpen(open: Boolean) {
        _uiState.update { it.copy(isQuickActionsSheetOpen = open) }
    }

    fun setApiKeySheetOpen(open: Boolean) {
        val activeKey = resolveApiKey()
        _uiState.update {
            it.copy(
                isApiKeySheetOpen = open,
                isQuickActionsSheetOpen = false,
                apiKeyInput = activeKey,
                hasApiKey = activeKey.isNotBlank()
            )
        }
    }

    fun onApiKeyInputChange(value: String) {
        _uiState.update { it.copy(apiKeyInput = value) }
    }

    fun saveApiKey() {
        val trimmed = _uiState.value.apiKeyInput.trim()
        setPersistedString(KEY_GEMINI_API_KEY, trimmed.ifBlank { null })
        val activeKey = resolveApiKey()
        _uiState.update {
            it.copy(
                apiKeyInput = activeKey,
                hasApiKey = activeKey.isNotBlank(),
                isApiKeySheetOpen = false
            )
        }
        if (trimmed.isNotBlank()) {
            showSuccessToast("Gemini API key updated.", "AI Connected")
        } else {
            showInfoToast("Reverted to default Gemini API key.", "AI Settings")
        }
    }

    fun clearConversation() {
        _uiState.update {
            it.copy(
                messages = emptyList(),
                isQuickActionsSheetOpen = false
            )
        }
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

    fun sendQuickPrompt(prompt: String) {
        _uiState.update { it.copy(isQuickActionsSheetOpen = false) }
        sendMessage(prompt)
    }

    fun triggerVoiceHint() {
        showInfoToast(
            "Type your vehicle emergency or tap + for quick checklists.",
            "Voice Input"
        )
    }

    fun sendMessage(overrideText: String? = null) {
        val currentState = _uiState.value
        if (currentState.isSending) return

        val query = (overrideText ?: currentState.inputText).trim()
        if (query.isBlank()) return

        val userMsg = EmergencyChatMessage(
            id = nextMessageId++,
            text = query,
            isFromUser = true
        )

        val updatedHistory = currentState.messages + userMsg
        _uiState.update {
            it.copy(
                inputText = if (overrideText == null) "" else it.inputText,
                messages = updatedHistory,
                isSending = true
            )
        }

        val apiKey = resolveApiKey()
        if (apiKey.isBlank()) {
            val offlineReply = buildLocalEmergencyGuidance(
                query = query,
                vehicle = currentState.selectedVehicle
            )
            val botMsg = EmergencyChatMessage(
                id = nextMessageId++,
                text = offlineReply,
                isFromUser = false,
                modelUsed = "Safety Guide"
            )
            _uiState.update {
                it.copy(
                    messages = updatedHistory + botMsg,
                    isSending = false
                )
            }
            return
        }

        viewModelScope.launch {
            val result = requestGeminiResponse(
                apiKey = apiKey,
                vehicle = currentState.selectedVehicle,
                history = updatedHistory
            )
            result.fold(
                onSuccess = { (replyText, modelUsed) ->
                    val botMsg = EmergencyChatMessage(
                        id = nextMessageId++,
                        text = replyText,
                        isFromUser = false,
                        modelUsed = modelUsed
                    )
                    _uiState.update {
                        it.copy(
                            messages = it.messages + botMsg,
                            isSending = false
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isSending = false) }
                    showErrorToast(
                        err.message ?: "Unable to reach AI assistant. Check your Gemini API key or connection.",
                        "AI Assistant Error"
                    )
                }
            )
        }
    }

    private suspend fun requestGeminiResponse(
        apiKey: String,
        vehicle: UserVehicle?,
        history: List<EmergencyChatMessage>
    ): Result<Pair<String, String>> {
        val vehicleSummary = if (vehicle != null) {
            "Selected vehicle: ${vehicle.registrationNumber}, ${vehicle.brand.name} ${vehicle.vehicleModel.name} " +
                "(Year ${vehicle.year}, ${vehicle.fuelType}, ${vehicle.gearType})."
        } else {
            "No specific vehicle selected."
        }

        val systemInstruction = GeminiContent(
            parts = listOf(
                GeminiPart(
                    text = "You are ForMyVehicles.AI Emergency Roadside Assistant. $vehicleSummary " +
                        "Provide calm, concise, safety-first step-by-step guidance tailored to this vehicle. " +
                        "Prioritize human safety (pulling over safely, hazard lights, avoiding traffic) before diagnostics, " +
                        "and tell the user clearly when NOT to drive the vehicle."
                )
            )
        )

        val contents = history.takeLast(12).map { msg ->
            GeminiContent(
                role = if (msg.isFromUser) "user" else "model",
                parts = listOf(GeminiPart(msg.text))
            )
        }

        val requestPayload = GeminiGenerateRequest(
            systemInstruction = systemInstruction,
            contents = contents
        )

        val firstAttempt = callGeminiModel(PRIMARY_MODEL, apiKey, requestPayload)
        if (firstAttempt.isSuccess) return firstAttempt

        val shouldRetryFallback = (firstAttempt.exceptionOrNull() as? GeminiHttpException)?.statusCode == 503
        if (shouldRetryFallback) {
            val fallbackAttempt = callGeminiModel(FALLBACK_MODEL, apiKey, requestPayload)
            if (fallbackAttempt.isSuccess) return fallbackAttempt
        }
        return firstAttempt
    }

    private suspend fun callGeminiModel(
        model: String,
        apiKey: String,
        payload: GeminiGenerateRequest
    ): Result<Pair<String, String>> {
        return try {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent"
            val response = externalHttpClient.post(url) {
                contentType(ContentType.Application.Json)
                header("X-goog-api-key", apiKey)
                setBody(payload)
            }
            val rawBody = response.bodyAsText()
            val decoded = runCatching {
                json.decodeFromString<GeminiGenerateResponse>(rawBody)
            }.getOrNull()

            if (!response.status.isSuccess()) {
                val msg = decoded?.error?.message
                    ?: "Gemini request failed with HTTP ${response.status.value}."
                return Result.failure(GeminiHttpException(response.status.value, msg))
            }

            val text = decoded?.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.mapNotNull { it.text.takeIf { part -> part.isNotBlank() } }
                ?.joinToString("\n\n")
                ?.trim()

            if (text.isNullOrBlank()) {
                Result.failure(IllegalStateException("Empty response received from $model."))
            } else {
                Result.success(text to model)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun buildLocalEmergencyGuidance(query: String, vehicle: UserVehicle?): String {
        val lower = query.lowercase()
        val vehicleName = formatVehicleLabel(vehicle)
        val header = if (vehicle != null) "Immediate guidance for $vehicleName:" else "Immediate safety guidance:"
        val tips = when {
            "warning" in lower || "light" in lower || "check engine" in lower ->
                "1. Notice the color & behavior: flashing red/amber means stop safely as soon as possible; solid yellow usually allows cautious driving to a service center.\n" +
                    "2. Check gauges (temperature, oil pressure) and unusual sounds/smells.\n" +
                    "3. If temperature spikes or oil light appears, pull over and shut off the engine immediately."
            "tire" in lower || "tyre" in lower || "puncture" in lower || "flat" in lower ->
                "1. Turn on hazard lights and steer gently onto a flat shoulder away from traffic.\n" +
                    "2. Engage parking brake${if (vehicle?.gearType?.equals("Manual", true) == true) " and leave in 1st/Reverse gear" else " and set shifter to P"}.\n" +
                    "3. Do not change a roadside tire on a narrow highway lane—call roadside assistance."
            "battery" in lower || "start" in lower || "jump" in lower ->
                "1. Turn off headlights, A/C, and accessories before attempting another start.\n" +
                    "2. Listen for rapid clicking (low battery) vs. silence (starter/immobilizer).\n" +
                    "3. When jump-starting, connect Red (+) to dead (+) -> Red (+) to donor (+) -> Black (-) to donor (-) -> Black (-) to unpainted chassis ground."
            "overheat" in lower || "temp" in lower || "smoke" in lower || "steam" in lower ->
                "1. Pull over immediately, shift to Park/Neutral, and turn OFF the engine.\n" +
                    "2. NEVER open a hot radiator or coolant cap while pressurized—wait 30+ minutes.\n" +
                    "3. Call roadside towing if steam, leaking coolant, or burning smells persist."
            "brake" in lower || "abs" in lower ->
                "1. Avoid sudden steering, pump brakes smoothly if pedal feels spongy, and downshift gradually.\n" +
                    "2. Pull over with hazard lights and avoid driving with a red brake warning light."
            else ->
                "1. Switch on hazard lights and move safely off active traffic lanes.\n" +
                    "2. Keep passengers clear of moving traffic (behind a barrier if available).\n" +
                    "3. Contact local emergency services (112) or roadside assistance if unsafe to move."
        }
        return "$header\n\n$tips\n\nTip: Tap the + button below -> \"Set Gemini API Key\" to enable live AI diagnostics with Gemini."
    }

    override fun onCleared() {
        super.onCleared()
        externalHttpClient.close()
    }

    private class GeminiHttpException(
        val statusCode: Int,
        message: String
    ) : Exception(message)
}
