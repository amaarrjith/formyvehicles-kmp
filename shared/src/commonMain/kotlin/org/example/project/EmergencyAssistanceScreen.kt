package org.example.project

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import formyvehiclesai.shared.generated.resources.Res
import formyvehiclesai.shared.generated.resources.ic_add_purple
import formyvehiclesai.shared.generated.resources.ic_chevron_down_status
import formyvehiclesai.shared.generated.resources.ic_chevron_right_figma
import formyvehiclesai.shared.generated.resources.ic_empty_garage
import formyvehiclesai.shared.generated.resources.ic_more_vert
import formyvehiclesai.shared.generated.resources.ic_send_white
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.example.project.data.model.EmergencyQuickPromptDto
import org.example.project.data.model.EmergencyUrgency
import org.example.project.viewmodel.EmergencyAssistanceViewModel
import org.example.project.viewmodel.EmergencyChatMessage
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject

/**
 * Figma-aligned Emergency AI Assistance screen (node 20:3018).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyAssistanceScreen(
    modifier: Modifier = Modifier,
    viewModel: EmergencyAssistanceViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    val keyboardController = LocalSoftwareKeyboardController.current
    val interFont = getInterFontFamily()
    val scope = rememberCoroutineScope()
    val selectedVehicleId = uiState.selectedVehicle?.id
    var showPhotoSheet by remember(selectedVehicleId) { mutableStateOf(false) }
    var showClearConfirmation by remember(selectedVehicleId) { mutableStateOf(false) }
    var photoVehicleId by remember { mutableStateOf<Int?>(null) }
    val launchPhotoPicker = rememberEmergencyPhotoPicker(
        onPhotoPicked = { photo ->
            if (photoVehicleId != null && photoVehicleId == uiState.selectedVehicle?.id) {
                viewModel.setPendingPhoto(photo)
            }
        },
        onError = viewModel::showPhotoPickerError
    )
    val canSend = uiState.canChangeConversation && !uiState.isDraftTooLong &&
        (uiState.inputText.isNotBlank() || uiState.pendingPhoto != null)

    val sendError = uiState.sendError
    val clearError = uiState.clearConversationError
    val showStatus = uiState.isSending || uiState.isClearing || sendError != null || clearError != null
    val showQuickPrompts = uiState.messages.isEmpty() && uiState.canChangeConversation

    LaunchedEffect(selectedVehicleId, uiState.isConversationLoading, uiState.messages.size, showStatus, showQuickPrompts, sendError, clearError) {
        if (!uiState.isConversationLoading && (uiState.messages.isNotEmpty() || showStatus)) {
            val targetIndex = uiState.messages.size + (if (showQuickPrompts) 1 else 0) + (if (showStatus) 1 else 0)
            listState.animateScrollToItem(targetIndex)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF1F3F9))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top App Bar matching Figma 20:3018
            Surface(
                color = Color.White,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(56.dp)
                        .padding(start = 26.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(enabled = uiState.canSwitchVehicle) { viewModel.setVehicleSheetOpen(true) }
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = "Assistance For",
                            fontFamily = interFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 14.sp,
                            letterSpacing = 0.24.sp,
                            color = Color(0xFF607181)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = viewModel.formatVehicleLabel(uiState.selectedVehicle),
                                fontFamily = interFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 16.sp,
                                letterSpacing = 0.26.sp,
                                color = Color(0xFF1A232C),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Image(
                                painter = painterResource(Res.drawable.ic_chevron_down_status),
                                contentDescription = "Select vehicle",
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }

                    if (uiState.messages.isNotEmpty()) {
                        var showConversationMenu by remember(selectedVehicleId) { mutableStateOf(false) }
                        Box {
                            IconButton(
                                onClick = { showConversationMenu = true },
                                enabled = uiState.canChangeConversation
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_more_vert),
                                    contentDescription = "Conversation options"
                                )
                            }
                            AppDropdownMenu(
                                expanded = showConversationMenu,
                                onDismissRequest = { showConversationMenu = false }
                            ) {
                                AppDropdownMenuOption(
                                    label = "Delete conversation",
                                    onClick = {
                                        showConversationMenu = false
                                        keyboardController?.hide()
                                        showClearConfirmation = true
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val historyError = uiState.conversationError
                val vehiclesError = uiState.vehiclesError
                when {
                    uiState.selectedVehicle == null && uiState.isVehiclesLoading -> EmergencyConversationShimmer()
                    uiState.selectedVehicle == null && vehiclesError != null -> AppErrorScreen(
                        errorMessage = vehiclesError,
                        action = viewModel::loadUserVehicles
                    )
                    !uiState.isVehiclesLoading && uiState.vehicles.isEmpty() -> EmptyStateView(
                        icon = {
                            Image(
                                painter = painterResource(Res.drawable.ic_empty_garage),
                                contentDescription = "No Vehicles Added",
                                modifier = Modifier.size(width = 101.dp, height = 55.dp)
                            )
                        },
                        title = "No Vehicle Added Yet",
                        description = "Please add at least one vehicle in your garage to use Emergency Assistance.",
                        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)
                    )
                    uiState.isConversationLoading -> EmergencyConversationShimmer()
                    historyError != null -> AppErrorScreen(errorMessage = historyError, action = viewModel::loadConversation)
                    else -> LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 26.dp, vertical = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "intro") {
                            EmergencyAssistanceIntro(
                                userName = uiState.userName,
                                showGreeting = uiState.messages.isEmpty() && !uiState.isSending
                            )
                        }
                        if (uiState.selectedVehicle == null) {
                            item(key = "no-vehicles") {
                                Text(
                                    text = "Add a vehicle in My Vehicles to start a conversation.",
                                    fontFamily = interFont,
                                    fontSize = 13.sp,
                                    color = Color(0xFF607181)
                                )
                            }
                        }
                        if (showQuickPrompts) {
                            item(key = "quick-prompts") {
                                EmergencyQuickPrompts(
                                    prompts = uiState.quickPrompts.orEmpty(),
                                    isLoading = uiState.isQuickPromptsLoading,
                                    errorMessage = uiState.quickPromptsError,
                                    onRetry = viewModel::loadQuickPrompts,
                                    onSelect = { viewModel.sendMessage(overrideText = it) }
                                )
                            }
                        }
                        itemsIndexed(uiState.messages, key = { _, message -> "message-${message.id}" }) { index, message ->
                            val nextMessage = uiState.messages.getOrNull(index + 1)
                            EmergencyMessageBubble(
                                message = message,
                                selectedReply = nextMessage?.takeIf { it.isFromUser }?.text,
                                canChooseReply = nextMessage == null && uiState.canChangeConversation,
                                onChooseReply = { viewModel.sendMessage(overrideText = it) },
                                getPhoto = viewModel::getPhoto
                            )
                        }
                        if (showStatus) {
                            item(key = "status") {
                                when {
                                    uiState.isSending -> EmergencyThinkingIndicator()
                                    uiState.isClearing -> Text(
                                        text = "Clearing conversation…",
                                        color = Color(0xFF607181),
                                        fontFamily = interFont,
                                        fontSize = 13.sp
                                    )
                                    clearError != null -> EmergencyChatErrorBanner(
                                        message = "Could not clear conversation. $clearError",
                                        actionLabel = "Retry",
                                        onAction = { showClearConfirmation = true }
                                    )
                                    sendError != null -> EmergencyChatErrorBanner(
                                        message = "Message not sent. $sendError",
                                        actionLabel = "Retry",
                                        onAction = viewModel::retrySend
                                    )
                                }
                            }
                        }
                    }
                }
            }

            uiState.pendingPhoto?.let { photo ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(start = 26.dp, end = 18.dp, top = 12.dp, bottom = 4.dp)
                ) {
                    Box(modifier = Modifier.size(64.dp)) {
                        Image(
                            bitmap = remember(photo) { photo.decodeToImageBitmap() },
                            contentDescription = "Selected photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 6.dp, y = (-6).dp)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1A232C))
                                .border(1.5.dp, Color.White, CircleShape)
                                .clickable(role = Role.Button) {
                                    viewModel.setPendingPhoto(null)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "✕",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 10.sp
                            )
                        }
                    }
                }
            }

            if (uiState.isDraftTooLong) {
                Text(
                    text = "Messages can be up to 2,000 characters.",
                    modifier = Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 26.dp, vertical = 6.dp),
                    fontFamily = interFont,
                    fontSize = 12.sp,
                    color = Color(0xFFC62828)
                )
            }

            // Bottom Composer Bar matching Figma 20:3018
            val isInitialLoading = (uiState.selectedVehicle == null && uiState.isVehiclesLoading) ||
                uiState.isConversationLoading
            val hasVehicles = uiState.vehicles.isNotEmpty()
            if (!isInitialLoading && hasVehicles) {
                Surface(
                color = Color.White,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 26.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val canAddPhoto = selectedVehicleId != null && uiState.pendingPhoto == null
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable(enabled = canAddPhoto, role = Role.Button) {
                                keyboardController?.hide()
                                showPhotoSheet = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.ic_add_purple),
                            contentDescription = "Add a photo",
                            colorFilter = if (canAddPhoto) null else androidx.compose.ui.graphics.ColorFilter.tint(Color(0xFFC5C6CC)),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 42.dp)
                            .background(Color(0xFFF1F3F9), RoundedCornerShape(71.dp))
                            .padding(start = 16.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (uiState.inputText.isEmpty()) {
                                Text(
                                    text = when {
                                        uiState.selectedVehicle == null -> "Select a vehicle to start"
                                        uiState.pendingPhoto != null -> "Add a message"
                                        else -> "Yellow Warning Light"
                                    },
                                    fontFamily = interFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Color(0xFF607181),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = uiState.inputText,
                                onValueChange = { viewModel.onInputChange(it) },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = uiState.selectedVehicle != null,
                                textStyle = TextStyle(
                                    fontFamily = interFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Color(0xFF1A232C)
                                ),
                                cursorBrush = SolidColor(Color(0xFF682BF7)),
                                maxLines = 4,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(
                                    onSend = {
                                        keyboardController?.hide()
                                        viewModel.sendMessage()
                                    }
                                )
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    color = if (canSend) {
                                        Color(0xFF682BF7)
                                    } else {
                                        Color(0xFF682BF7).copy(alpha = 0.6f)
                                    },
                                    shape = CircleShape
                                )
                                .clickable(enabled = canSend, role = Role.Button) {
                                    keyboardController?.hide()
                                    viewModel.sendMessage()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(Res.drawable.ic_send_white),
                                contentDescription = "Send",
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
            }
        }

        if (uiState.isVehicleSheetOpen) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            var draftVehicleId by remember { mutableStateOf<Int?>(null) }
            val selectedVehicle = uiState.vehicles.firstOrNull {
                it.id == (draftVehicleId ?: uiState.selectedVehicle?.id)
            }
            val closeSheet = { viewModel.setVehicleSheetOpen(false) }
            ModalBottomSheet(
                onDismissRequest = closeSheet,
                modifier = Modifier.statusBarsPadding().padding(top = 48.dp),
                sheetState = sheetState,
                dragHandle = { FigmaDragHandle() },
                shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
                containerColor = Color.White,
                contentWindowInsets = { BottomSheetDefaults.standardWindowInsets }
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Switch Vehicle",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        fontFamily = interFont,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1A232C)
                    )
                    val vehiclesError = uiState.vehiclesError
                    when {
                        uiState.isVehiclesLoading -> EmergencyVehiclesShimmer(
                            modifier = Modifier.fillMaxWidth().height(145.dp)
                        )
                        vehiclesError != null -> AppErrorScreen(
                            errorMessage = vehiclesError,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            compact = true,
                            action = viewModel::loadUserVehicles
                        )
                        uiState.vehicles.isEmpty() -> Text(
                            text = "No saved vehicles yet. Add a vehicle on Home to tailor emergency advice.",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            fontFamily = interFont,
                            fontSize = 13.sp,
                            color = Color(0xFF607181)
                        )
                        else -> LazyColumn(
                            modifier = Modifier.weight(1f, fill = false).fillMaxWidth().selectableGroup(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(uiState.vehicles, key = { it.id }) { vehicle ->
                                VehicleSelectionCard(
                                    vehicle = vehicle,
                                    selected = selectedVehicle?.id == vehicle.id,
                                    loadVehiclePhoto = viewModel::getVehiclePhoto,
                                    onClick = { draftVehicleId = vehicle.id }
                                )
                            }
                        }
                    }
                    SheetFooterBar(
                        actionLabel = "Continue",
                        onBack = closeSheet,
                        actionEnabled = selectedVehicle != null && vehiclesError == null &&
                            !uiState.isVehiclesLoading && uiState.canSwitchVehicle,
                        onAction = { selectedVehicle?.let(viewModel::selectVehicle) }
                    )
                }
            }
        }

        // Photo sources
        if (showPhotoSheet) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { showPhotoSheet = false },
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(top = 48.dp),
                sheetState = sheetState,
                dragHandle = { FigmaDragHandle() },
                shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
                containerColor = Color.White,
                contentWindowInsets = { BottomSheetDefaults.standardWindowInsets }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 24.dp)
                ) {
                    Text(
                        text = "Add a photo",
                        fontFamily = interFont,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1A232C)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    EmergencyPhotoSource.entries.forEach { source ->
                        Surface(
                            onClick = {
                                val vehicleId = selectedVehicleId ?: return@Surface
                                scope.launch {
                                    sheetState.hide()
                                    showPhotoSheet = false
                                    photoVehicleId = vehicleId
                                    launchPhotoPicker(source)
                                }
                            },
                            enabled = selectedVehicleId != null,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFF1F3F9)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = when (source) {
                                        EmergencyPhotoSource.Camera -> "Camera"
                                        EmergencyPhotoSource.Gallery -> "Gallery"
                                    },
                                    modifier = Modifier.weight(1f),
                                    fontFamily = interFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF1A232C)
                                )
                                Image(
                                    painter = painterResource(Res.drawable.ic_chevron_right_figma),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }

        if (showClearConfirmation) {
            AlertDialog(
                onDismissRequest = { showClearConfirmation = false },
                title = { Text("Clear conversation?", fontFamily = interFont) },
                text = { Text("This will delete the chat history for this vehicle.", fontFamily = interFont) },
                confirmButton = {
                    TextButton(onClick = {
                        showClearConfirmation = false
                        viewModel.clearConversation()
                    }) {
                        Text("OK", fontFamily = interFont, color = Color(0xFFC62828))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearConfirmation = false }) {
                        Text("Cancel", fontFamily = interFont, color = Color(0xFF607181))
                    }
                },
                containerColor = Color.White
            )
        }

        BaseToastHost(viewModel = viewModel)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmergencyQuickPrompts(
    prompts: List<EmergencyQuickPromptDto>,
    isLoading: Boolean,
    errorMessage: String?,
    onRetry: () -> Unit,
    onSelect: (String) -> Unit
) {
    if (prompts.isEmpty() && !isLoading && errorMessage == null) return

    val interFont = getInterFontFamily()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Quick Emergency Help",
            fontFamily = interFont,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF1A232C)
        )
        when {
            isLoading -> EmergencyQuickPromptsShimmer()
            errorMessage != null -> AppErrorScreen(
                errorMessage = errorMessage,
                modifier = Modifier.fillMaxWidth(),
                compact = true,
                action = onRetry
            )
            else -> FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                prompts.forEach { prompt ->
                    EmergencyReplyChip(
                        label = prompt.title,
                        onClick = { onSelect(prompt.prompt) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmergencyAssistanceIntro(userName: String, showGreeting: Boolean) {
    val interFont = getInterFontFamily()
    Column {
        if (showGreeting) {
            Text(
                text = "Hi, ${userName.ifBlank { "Vehicle Owner" }}",
                fontFamily = interFont,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF607181)
            )
            Spacer(modifier = Modifier.height(18.dp))
        }
        Surface(
            color = Color(0xFF682BF7),
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 16.dp)
        ) {
            Text(
                text = "AI Assistance",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                fontFamily = interFont,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = Color(0xFF607181))) { append("For Your ") }
                withStyle(SpanStyle(color = Color(0xFF1A232C))) { append("Vehicle\nEmergency ") }
                withStyle(SpanStyle(color = Color(0xFF607181))) { append("Situations.") }
            },
            fontFamily = interFont,
            fontSize = 26.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmergencyMessageBubble(
    message: EmergencyChatMessage,
    selectedReply: String?,
    canChooseReply: Boolean,
    onChooseReply: (String) -> Unit,
    getPhoto: suspend (String) -> ByteArray?
) {
    val interFont = getInterFontFamily()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isFromUser) Arrangement.End else Arrangement.Start
    ) {
        Column(
            horizontalAlignment = if (message.isFromUser) Alignment.End else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!message.isFromUser) {
                message.urgency?.let { EmergencyUrgencyBadge(it) }
            }
            if (message.text.isNotBlank()) {
                if (message.isFromUser) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.widthIn(max = 290.dp)
                    ) {
                        Text(
                            text = message.text,
                            fontFamily = interFont,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = Color(0xFF1A232C),
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)
                        )
                    }
                } else {
                    Text(
                        text = message.text,
                        fontFamily = interFont,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = Color(0xFF1A232C),
                        modifier = Modifier.widthIn(max = 320.dp)
                    )
                }
            }
            if (message.photo != null || message.photoUrl != null) {
                EmergencyMessagePhoto(message, getPhoto)
            }
            if (!message.isFromUser) {
                EmergencyInstructions("Temporary actions", message.temporaryActions)
                EmergencyInstructions("Urgent checks", message.urgentChecks)
            }
            if (!message.isFromUser && message.suggestedReplies.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    message.suggestedReplies.forEach { reply ->
                        EmergencyReplyChip(
                            label = reply,
                            selected = reply == selectedReply,
                            enabled = canChooseReply,
                            onClick = { onChooseReply(reply) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmergencyReplyChip(
    label: String,
    selected: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) Color(0xFF1A232C) else Color(0xFFE4E7EE)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            fontFamily = getInterFontFamily(),
            fontSize = 12.sp,
            color = if (selected) Color.White else Color(0xFF1A232C)
        )
    }
}

@Composable
private fun EmergencyUrgencyBadge(urgency: EmergencyUrgency) {
    val (background, foreground) = when (urgency) {
        EmergencyUrgency.Low -> Color(0xFFE6F4ED) to Color(0xFF216645)
        EmergencyUrgency.Medium -> Color(0xFFFFF2DB) to Color(0xFF805100)
        EmergencyUrgency.High, EmergencyUrgency.Critical -> Color(0xFFFFE9E9) to Color(0xFFA32121)
    }
    Surface(color = background, shape = RoundedCornerShape(12.dp)) {
        Text(
            text = "${urgency.name} urgency",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            fontFamily = getInterFontFamily(),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = foreground
        )
    }
}

@Composable
private fun EmergencyInstructions(title: String, instructions: List<String>) {
    if (instructions.isEmpty()) return

    val interFont = getInterFontFamily()
    Column(modifier = Modifier.widthIn(max = 320.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, fontFamily = interFont, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A232C))
        instructions.forEach { instruction ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("•", fontFamily = interFont, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF1A232C))
                Text(instruction, fontFamily = interFont, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF1A232C))
            }
        }
    }
}

@Composable
private fun EmergencyMessagePhoto(message: EmergencyChatMessage, getPhoto: suspend (String) -> ByteArray?) {
    var retryCount by remember(message.id, message.photoUrl) { mutableStateOf(0) }
    var isLoading by remember(message.id, message.photoUrl, retryCount) { mutableStateOf(true) }
    val bitmap by produceState<ImageBitmap?>(null, message.photo, message.photoUrl, retryCount) {
        val bytes = message.photo ?: message.photoUrl?.let { getPhoto(it) }
        value = bytes?.let {
            withContext(Dispatchers.Default) { runCatching { it.decodeToImageBitmap() }.getOrNull() }
        }
        isLoading = false
    }

    val image = bitmap
    when {
        image != null -> Image(
            bitmap = image,
            contentDescription = "Attached photo",
            modifier = Modifier.widthIn(max = 245.dp).heightIn(max = 178.dp).clip(RoundedCornerShape(8.dp))
        )
        isLoading -> Text(
            text = "Loading photo…",
            color = Color(0xFF607181),
            fontFamily = getInterFontFamily(),
            fontSize = 13.sp
        )
        message.photoUrl != null -> EmergencyChatErrorBanner(
            message = "Could not load photo",
            actionLabel = "Retry",
            onAction = { retryCount++ }
        )
        else -> Text(
            text = "Photo unavailable",
            color = Color(0xFF607181),
            fontFamily = getInterFontFamily(),
            fontSize = 13.sp
        )
    }
}

@Composable
private fun EmergencyConversationShimmer() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 26.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Intro greeting placeholder
        Box(
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .height(24.dp)
                .shimmerEffect(RoundedCornerShape(6.dp))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(16.dp)
                .shimmerEffect(RoundedCornerShape(6.dp))
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Alternating chat bubble placeholders
        Box(
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .height(64.dp)
                .shimmerEffect(RoundedCornerShape(14.dp))
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(44.dp)
                    .shimmerEffect(RoundedCornerShape(14.dp))
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .height(84.dp)
                .shimmerEffect(RoundedCornerShape(14.dp))
        )
    }
}

@Composable
private fun EmergencyVehiclesShimmer(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        repeat(2) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shimmerEffect(RoundedCornerShape(12.dp))
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmergencyQuickPromptsShimmer() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val widths = listOf(120.dp, 150.dp, 105.dp, 140.dp, 115.dp)
        widths.forEach { width ->
            Box(
                modifier = Modifier
                    .size(width = width, height = 34.dp)
                    .shimmerEffect(RoundedCornerShape(20.dp))
            )
        }
    }
}

private val emergencyThinkingMessages = listOf(
    "Checking safety steps…",
    "Analyzing your vehicle details…",
    "Scanning diagnostic possibilities…",
    "Reviewing roadside precautions…",
    "Evaluating symptom severity…",
    "Preparing immediate action steps…",
    "Checking common fault patterns…",
    "Cross-referencing vehicle specs…",
    "Organizing emergency checklist…",
    "Formulating clear guidance…"
)

@Composable
private fun EmergencyChatErrorBanner(
    message: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    val interFont = getInterFontFamily()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFEF2F2), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFFECACA), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = message,
            modifier = Modifier.weight(1f),
            color = Color(0xFFB91C1C),
            fontFamily = interFont,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
        Text(
            text = actionLabel,
            color = Color(0xFF682BF7),
            fontFamily = interFont,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .clickable(role = Role.Button, onClick = onAction)
                .padding(horizontal = 6.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun EmergencyThinkingIndicator() {
    val interFont = getInterFontFamily()
    var messageIndex by remember { mutableStateOf((emergencyThinkingMessages.indices).random()) }

    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(2200)
            messageIndex = (messageIndex + 1) % emergencyThinkingMessages.size
        }
    }

    val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "thinkingDots")
    val dot1Alpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(600),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "dot1"
    )
    val dot2Alpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(600, delayMillis = 200),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "dot2"
    )
    val dot3Alpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(600, delayMillis = 400),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "dot3"
    )

    Row(
        modifier = Modifier
            .background(Color(0xFFF5F3FF), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(dot1Alpha, dot2Alpha, dot3Alpha).forEach { alpha ->
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF682BF7).copy(alpha = alpha))
                )
            }
        }

        androidx.compose.animation.AnimatedContent(
            targetState = emergencyThinkingMessages[messageIndex],
            transitionSpec = {
                (androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(300)) +
                    androidx.compose.animation.slideInVertically { it / 3 }) togetherWith
                    (androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(200)) +
                        androidx.compose.animation.slideOutVertically { -it / 3 })
            },
            label = "thinkingMessage"
        ) { text ->
            Text(
                text = text,
                color = Color(0xFF4C1D95),
                fontFamily = interFont,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
